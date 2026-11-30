# Puerta de enlace de API

## Inicio

Primero inicia Eureka y los seis microservicios. Después ejecuta desde la raíz Maven:

```powershell
mvn -pl api-gateway spring-boot:run
```

La puerta de enlace escucha en el puerto `9000` por defecto. Se puede cambiar con `SERVER_PORT`.
Para apuntar a otro servidor Eureka, configura `EUREKA_URL` (por defecto `http://localhost:8761/eureka`).

## Rutas

Las rutas de negocio conservan sus paths y reenvían las solicitudes al microservicio registrado en Eureka:

- `/api/usuarios/**`
- `/api/productos/**`
- `/api/eventos/**`
- `/api/solicitudes/**`
- `/api/notificaciones/**`
- `/api/campannas/**` y `/api/colecciones`

El gateway reenvía el encabezado `Authorization`. La validación JWT y los permisos siguen siendo
responsabilidad de cada microservicio.

## Documentación

Swagger UI agregado: `http://localhost:9000/swagger-ui.html`.

La UI obtiene las especificaciones desde `/docs/usuarios`, `/docs/catalogo`, `/docs/eventos`,
`/docs/solicitudes`, `/docs/notificaciones` y `/docs/campannas`. Los microservicios correspondientes
deben estar registrados y disponibles en Eureka.
