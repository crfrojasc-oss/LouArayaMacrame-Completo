package cl.triskeledu.usuarios.service;

import cl.triskeledu.contratos.EventoUsuario;
import cl.triskeledu.seguridad.jwt.ServicioTokenJwt;
import cl.triskeledu.seguridad.jwt.TokenEmitido;
import cl.triskeledu.usuarios.dto.SolicitudInicioSesion;
import cl.triskeledu.usuarios.dto.SolicitudActualizacionPerfil;
import cl.triskeledu.usuarios.dto.SolicitudRegistro;
import cl.triskeledu.usuarios.dto.RespuestaProyeccionUsuario;
import cl.triskeledu.usuarios.dto.RespuestaUsuario;
import cl.triskeledu.usuarios.exception.ExcepcionApi;
import cl.triskeledu.usuarios.model.CredencialesUsuarioEntidad;
import cl.triskeledu.usuarios.model.UsuarioEntidad;
import cl.triskeledu.usuarios.model.PerfilUsuarioEntidad;
import cl.triskeledu.usuarios.repository.RepositorioCredencialesUsuario;
import cl.triskeledu.usuarios.repository.RepositorioPerfilesUsuarios;
import cl.triskeledu.usuarios.repository.RepositorioUsuarios;
import cl.triskeledu.usuarios.mensajeria.PublicadorKafka;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicioUsuarios {
    private final RepositorioUsuarios userRepository;
    private final RepositorioCredencialesUsuario credentialRepository;
    private final RepositorioPerfilesUsuarios profileRepository;
    private final PasswordEncoder passwordEncoder;
    private final PublicadorKafka publicadorKafka;
    private final ServicioTokenJwt servicioTokenJwt;

    public ServicioUsuarios(
            RepositorioUsuarios userRepository,
            RepositorioCredencialesUsuario credentialRepository,
            RepositorioPerfilesUsuarios profileRepository,
            PasswordEncoder passwordEncoder,
            PublicadorKafka publicadorKafka,
            ServicioTokenJwt servicioTokenJwt
    ) {
        this.userRepository = userRepository;
        this.credentialRepository = credentialRepository;
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
        this.publicadorKafka = publicadorKafka;
        this.servicioTokenJwt = servicioTokenJwt;
    }

    @Transactional
    public RespuestaUsuario register(SolicitudRegistro request) {
        if (userRepository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new ExcepcionApi(HttpStatus.CONFLICT, "El correo ya se encuentra registrado.");
        }
        if (userRepository.existsByAliasIgnoreCase(request.alias().trim())) {
            throw new ExcepcionApi(HttpStatus.CONFLICT, "El alias ya está en uso por otro usuario.");
        }

        UsuarioEntidad user = new UsuarioEntidad();
        user.setUserIdString("user_" + UUID.randomUUID());
        user.setName(request.name().trim());
        user.setAlias(request.alias().trim());
        user.setEmail(request.email().trim());
        user = userRepository.saveAndFlush(user);

        CredencialesUsuarioEntidad credentials = new CredencialesUsuarioEntidad();
        credentials.setUser(user);
        credentials.setPasswordHash(passwordEncoder.encode(request.password()));
        credentials.setPhone(request.phone());
        credentials.setRole("CLIENTE");
        credentialRepository.save(credentials);

        PerfilUsuarioEntidad profile = new PerfilUsuarioEntidad();
        profile.setUser(user);
        profile.setAvatarId(request.avatarId());
        profile.setAvatarColorHex(4286262463L);
        profileRepository.save(profile);

        publicarEventoUsuario(user, credentials, "USUARIO_CREADO");
        return toAuthenticatedResponse(user, credentials, profile);
    }

    @Transactional(readOnly = true)
    public RespuestaUsuario login(SolicitudInicioSesion request) {
        String identity = request.emailOrAlias().trim();
        UsuarioEntidad user = userRepository.findByEmailIgnoreCaseOrAliasIgnoreCase(identity, identity)
                .orElseThrow(() -> invalidCredentials());
        CredencialesUsuarioEntidad credentials = credentialRepository.findById(user.getId())
                .orElseThrow(() -> invalidCredentials());
        if (!passwordEncoder.matches(request.password(), credentials.getPasswordHash())) {
            throw invalidCredentials();
        }
        PerfilUsuarioEntidad profile = profileRepository.findById(user.getId())
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "El perfil del usuario está incompleto."));
        return toAuthenticatedResponse(user, credentials, profile);
    }

    @Transactional(readOnly = true)
    public RespuestaUsuario getByStringId(String userIdString) {
        UsuarioEntidad user = findUser(userIdString);
        return toResponse(
                user,
                credentialRepository.findById(user.getId())
                        .orElseThrow(() -> new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "Las credenciales del usuario están incompletas.")),
                profileRepository.findById(user.getId())
                        .orElseThrow(() -> new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "El perfil del usuario está incompleto."))
        );
    }

    @Transactional(readOnly = true)
    public List<String> findUserIdsByRole(String role) {
        return credentialRepository.findAllByRoleIgnoreCase(role.trim()).stream()
                .map(credentials -> credentials.getUser().getUserIdString())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RespuestaProyeccionUsuario> findUserProjectionsByRole(String role) {
        return credentialRepository.findAllByRoleIgnoreCase(role.trim()).stream()
                .map(credentials -> new RespuestaProyeccionUsuario(
                        credentials.getUser().getUserIdString(),
                        credentials.getUser().getEmail(),
                        credentials.getUser().getAlias()
                ))
                .toList();
    }

    @Transactional
    public RespuestaUsuario updateProfile(String userIdString, SolicitudActualizacionPerfil request) {
        UsuarioEntidad user = findUser(userIdString);
        if (userRepository.existsByAliasIgnoreCase(request.alias().trim())
                && !user.getAlias().equalsIgnoreCase(request.alias().trim())) {
            throw new ExcepcionApi(HttpStatus.CONFLICT, "El alias ya está en uso por otro usuario.");
        }
        user.setName(request.name().trim());
        user.setAlias(request.alias().trim());
        user = userRepository.save(user);

        CredencialesUsuarioEntidad credentials = credentialRepository.findById(user.getId())
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "Las credenciales del usuario están incompletas."));
        credentials.setPhone(request.phone());

        PerfilUsuarioEntidad profile = profileRepository.findById(user.getId())
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "El perfil del usuario está incompleto."));
        profile.setAvatarId(request.avatarId());
        credentialRepository.save(credentials);
        profileRepository.save(profile);
        publicarEventoUsuario(user, credentials, "PERFIL_ACTUALIZADO");
        return toResponse(user, credentials, profile);
    }

    private UsuarioEntidad findUser(String userIdString) {
        return userRepository.findByUserIdString(userIdString)
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
    }

    private ExcepcionApi invalidCredentials() {
        return new ExcepcionApi(
                HttpStatus.UNAUTHORIZED,
                "Credenciales incorrectas. Revisa correo/alias y contraseña"
        );
    }

    private void publicarEventoUsuario(UsuarioEntidad user, CredencialesUsuarioEntidad credentials, String eventType) {
        publicadorKafka.publicar(
                "usuarios.eventos",
                user.getUserIdString(),
                new EventoUsuario(
                        UUID.randomUUID().toString(),
                        eventType,
                        user.getUserIdString(),
                        user.getEmail(),
                        user.getAlias(),
                        credentials.getRole().toUpperCase(Locale.ROOT)
                )
        );
    }

    private RespuestaUsuario toResponse(
            UsuarioEntidad user,
            CredencialesUsuarioEntidad credentials,
            PerfilUsuarioEntidad profile
    ) {
        return toResponse(user, credentials, profile, null);
    }

    private RespuestaUsuario toAuthenticatedResponse(
            UsuarioEntidad user,
            CredencialesUsuarioEntidad credentials,
            PerfilUsuarioEntidad profile
    ) {
        TokenEmitido token = servicioTokenJwt.emitir(
                user.getUserIdString(),
                credentials.getRole().toUpperCase(Locale.ROOT)
        );
        return toResponse(user, credentials, profile, token);
    }

    private RespuestaUsuario toResponse(
            UsuarioEntidad user,
            CredencialesUsuarioEntidad credentials,
            PerfilUsuarioEntidad profile,
            TokenEmitido token
    ) {
        return new RespuestaUsuario(
                user.getUserIdString(),
                user.getName(),
                user.getAlias(),
                user.getEmail(),
                credentials.getPhone(),
                credentials.getRole().toUpperCase(Locale.ROOT),
                profile.getAvatarId(),
                profile.getAvatarColorHex(),
                token == null ? null : token.accessToken(),
                token == null ? null : token.tokenType(),
                token == null ? null : token.expiresIn()
        );
    }
}
