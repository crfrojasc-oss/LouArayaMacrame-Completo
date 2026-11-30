package cl.triskeledu.notificaciones.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "user_projection")
@Getter
@Setter
@NoArgsConstructor
public class ProyeccionUsuarioEntidad {
    @Id
    @Column(name = "user_id_string", length = 64)
    private String userIdString;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false, length = 50)
    private String alias;
}
