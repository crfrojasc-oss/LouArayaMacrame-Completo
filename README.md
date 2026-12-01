[README.md](https://github.com/user-attachments/files/35682496/README.md)
# LouArayaMacrame

Proyecto móvil de Lou Araya Macramé compuesto por una aplicación Android y una arquitectura de microservicios.

## Integrantes

- Cristobal Rojas
- Jeanfrank Guerrero
- Vicente Izaga

## Funcionalidades

- Registro e inicio de sesión de usuarios.
- Mantenimiento de perfil y selección de avatar.
- Navegación por catálogo, categorías, productos y favoritos.
- Consulta de detalle de producto y escaneo de códigos QR.
- Creación y seguimiento de solicitudes personalizadas y presupuestos.
- Mapa de ferias y showrooms con ubicación, filtros y navegación GPS.
- Gestión administrativa de productos, colecciones, campañas y eventos.
- Consulta y lectura de notificaciones.
- Persistencia local de sesión y datos mediante Room.
- Interfaz móvil desarrollada con Jetpack Compose.

## Arquitectura

La aplicación Android consume el backend a través de Retrofit y el API Gateway. El backend usa Spring Boot, Eureka, PostgreSQL y Docker Compose.

| Componente | Puerto interno | Puerto publicado |
|---|---:|---:|
| API Gateway | 9000 | 18000 |
| Eureka | 8761 | 8761 |
| Microservicio Usuarios | 9001 | 18001 |
| Microservicio Catálogo | 9002 | 18002 |
| Microservicio Eventos | 9003 | 18003 |
| Microservicio Solicitudes | 9004 | 18004 |
| Microservicio Campañas | 9005 | 18005 |
| Microservicio Notificaciones | 9006 | 18006 |
| PostgreSQL | 5432 | 5433 |

## Endpoints utilizados

La aplicación se comunica con el API Gateway mediante `http://127.0.0.1:18000/` en el emulador Android y mediante la URL configurada en `apiBaseUrl` para dispositivos físicos.

### API Gateway y microservicios

| Microservicio | Método y ruta | Uso |
|---|---|---|
| Usuarios | `POST /api/usuarios/registro` | Registro |
| Usuarios | `POST /api/usuarios/login` | Inicio de sesión y obtención del token JWT |
| Usuarios | `GET /api/usuarios/{userIdString}` | Consultar perfil |
| Usuarios | `PUT /api/usuarios/{userIdString}/perfil` | Actualizar perfil |
| Catálogo | `GET /api/productos` | Listar productos con filtros |
| Catálogo | `GET /api/productos/{productId}` | Consultar producto |
| Catálogo | `GET /api/productos/qr/{code}` | Buscar producto por QR |
| Catálogo | `POST /api/productos` | Crear producto |
| Catálogo | `PUT /api/productos/{productId}` | Modificar producto |
| Catálogo | `PATCH /api/productos/{productId}/favorito` | Cambiar favorito |
| Catálogo | `DELETE /api/productos/{productId}` | Eliminar producto |
| Eventos | `GET /api/eventos` | Listar eventos y ferias |
| Eventos | `GET /api/eventos/{eventId}` | Consultar evento |
| Eventos | `POST /api/eventos` | Crear evento |
| Eventos | `PUT /api/eventos/{eventId}` | Modificar evento |
| Eventos | `DELETE /api/eventos/{eventId}` | Eliminar evento |
| Solicitudes | `GET /api/solicitudes` | Listar solicitudes |
| Solicitudes | `GET /api/solicitudes/{requestId}` | Consultar solicitud |
| Solicitudes | `POST /api/solicitudes` | Crear solicitud personalizada |
| Solicitudes | `PATCH /api/solicitudes/{requestId}/estado` | Cambiar estado |
| Solicitudes | `PATCH /api/solicitudes/{requestId}/presupuesto` | Registrar presupuesto |
| Solicitudes | `DELETE /api/solicitudes/{requestId}` | Eliminar solicitud |
| Notificaciones | `GET /api/notificaciones?userIdString={id}` | Consultar notificaciones |
| Notificaciones | `POST /api/notificaciones` | Crear notificación |
| Notificaciones | `PATCH /api/notificaciones/{id}/leida` | Marcar una como leída |
| Notificaciones | `PATCH /api/notificaciones/leidas` | Marcar todas como leídas |
| Campañas | `GET /api/campannas` | Listar campañas |
| Campañas | `POST /api/campannas` | Crear campaña |
| Campañas | `PUT /api/campannas/{contentId}` | Modificar campaña |
| Campañas | `DELETE /api/campannas/{contentId}` | Eliminar campaña |
| Catálogo/Campañas | `GET /api/colecciones` | Consultar colecciones |

Los recursos de imágenes se sirven desde `/images/productos/{nombre}.jpg`.

### API externa

- **CARTO Basemaps / OpenStreetMap:** entrega las teselas del mapa en `https://*.basemaps.cartocdn.com/rastertiles/voyager/`.
- **Google Maps:** abre la navegación hacia la ubicación de una feria mediante `https://www.google.com/maps/dir/?api=1&destination={latitud},{longitud}`.

## Requisitos

- Windows 10 u 11.
- Docker Desktop con Docker Compose v2.
- Android Studio o Android SDK.
- JDK 21.
- Emulador Android API 26 o superior.

## Ejecución del backend

Desde PowerShell:

```powershell
cd C:\LouArayaMacrame-Completo-main\louarayamacramebackend
docker compose up --build -d
docker compose ps
```

También se puede ejecutar `run-dockers.bat` con doble clic o desde la terminal.

Comprueba el gateway:

```powershell
curl.exe -i http://localhost:18000/api/productos
```

Swagger: `http://localhost:18000/swagger-ui.html` o `http://localhost:9000/swagger-ui.html`.

Detalles y comandos adicionales están en [louarayamacramebackend/README.md](louarayamacramebackend/README.md).

## Ejecución de la aplicación Android

1. Abre Android Studio, Dockers y VsCode.
2. Selecciona **Open** en Android Studio y abre la carpeta `LouArayaMacrame`.
3. Selecciona **Open** en VsCode y abre la carpeta 'louarayamacramebackend'
4. Lanza el Launch.bat en VsCode y ejecuta la opcion 4 y espera a que se descarguen las dependencias.
5. Vuelve a lanzar Launch.bat y ejecuta la opcion 3 y espera a que se compilen los microservicios.
6. Ejecuta dentro de VsCode con `Run-dockers.bat'`.
7. Abre el emulador de Android Studio o conecta tu dispositivo.
8. Ejecuta el 'Run app' de Android Studio.

Desde la terminal:

```powershell
cd C:\LouArayaMacrame-Completo-main\LouArayaMacrame
.\gradlew.bat :app:assembleDebug
```

Para Android emulado se usa el túnel ADB:

```powershell
C:\Android\Sdk\platform-tools\adb.exe reverse tcp:18000 tcp:18000
```

Para un dispositivo físico, compila con la IP LAN del equipo que ejecuta Docker:

```powershell
cd C:\LouArayaMacrame-Completo-main\LouArayaMacrame
.\gradlew.bat :app:assembleDebug -PapiBaseUrl=http://192.168.1.10:18000/
```

## APK firmado y keystore

Artefactos disponibles:

- APK firmado: `LouArayaMacrame/app/release/app-release.apk`
- Android App Bundle firmado: `LouArayaMacrame/app/release/app-release.aab`
- Keystore: `Apk Firmada/LouArayaMacrameKey`

El nombre `LouArayaMacrameKey` no incluye extensión en el proyecto actual, aunque corresponde al archivo usado para firmar la versión release. El APK es la versión `1.0`, application ID `com.example.louarayamacrame`, version code `1` y requiere Android API 26 o superior.

| Artefacto | Tamaño | SHA-256 |
|---|---:|---|
| `app-release.apk` | 25.738.032 bytes | `077B0CEA04CF88D5121720EC4965165C875787E07140930D3267D5BDE4AF77E0` |
| `LouArayaMacrameKey` | 2.564 bytes | `729CB22A7461CECADD6A42ACFFDEB8CD9AC8CC2B5F3AC7DF00CFD1FDCBDCC39C` |

Captura/instalación del APK:

```powershell
C:\Android\Sdk\platform-tools\adb.exe install -r C:\LouArayaMacrame-Completo-main\LouArayaMacrame\app\release\app-release.apk
```
