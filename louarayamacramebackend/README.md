# LouArayaMacrame Backend en Docker

Este Compose levanta PostgreSQL, Eureka, el API Gateway y los seis microservicios Java. No requiere instalar Maven en Windows: las imagenes se compilan en la etapa Maven del `Dockerfile`.

## Requisitos

- Windows con Docker Desktop instalado y en ejecucion.
- Docker Compose v2.

## Inicio

Desde esta carpeta, ejecuta `run-dockers.bat` (doble clic o desde CMD/PowerShell). Tambien puedes ejecutar `C:\Appmoviles\run-dockers.bat`, que delega en este archivo. En el primer inicio copia `.env.example` a `.env`; puedes cambiar alli las credenciales de desarrollo antes de iniciar. El script comprueba Docker, construye las imagenes y espera a que Compose marque los servicios como listos.

No se ejecuta `docker compose down -v` al iniciar. PostgreSQL conserva los datos en el volumen `datos_postgres`; los SQL en `init-multi-db` se aplican solo cuando PostgreSQL inicializa un volumen vacio. La ejecucion posterior reutiliza ese volumen.

## Puertos

| Servicio | URL/puerto local | Emulador Android |
|---|---:|---:|
| API Gateway | `http://localhost:18000` | `http://127.0.0.1:18000` con `adb reverse` |
| Eureka | `http://localhost:8761` | `http://10.0.2.2:8761` |
| Usuarios | `18001` | `10.0.2.2:18001` |
| Catalogo | `18002` | `10.0.2.2:18002` |
| Eventos | `18003` | `10.0.2.2:18003` |
| Solicitudes | `18004` | `10.0.2.2:18004` |
| Campannas | `18005` | `10.0.2.2:18005` |
| Notificaciones | `18006` | `10.0.2.2:18006` |
| PostgreSQL | `localhost:5433` | No exponer a la app |

En este entorno, la conexión directa del emulador a `10.0.2.2:18000` agota el tiempo de espera. La app usa por defecto `http://127.0.0.1:18000/`. Para automatizar el túnel ADB en cada inicio de Windows, ejecuta una vez desde PowerShell:

```powershell
Set-Location C:\Appmoviles\LouArayaMacrame
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\Install-AdbReverseTask.ps1
```

La tarea espera a que el emulador esté conectado y mantiene el túnel `tcp:18000`, incluso si ADB o el emulador se reinician. Verifica el mapeo con `C:\Android\Sdk\platform-tools\adb.exe reverse --list`; los registros están en `%LOCALAPPDATA%\LouArayaMacrame\adb-reverse.log`. Para quitar la automatización, ejecuta `Unregister-ScheduledTask -TaskName 'LouArayaMacrame ADB Reverse' -Confirm:$false`. La tarea no inicia Docker: el backend debe estar activo antes de usar la app. Para un dispositivo físico, desde la carpeta `LouArayaMacrame`, compila con la IP LAN del equipo que ejecuta Docker: `.\gradlew.bat :app:assembleDebug -PapiBaseUrl=http://192.168.1.10:18000/`.

Los puertos internos de Spring siguen siendo 9000–9006. Se publican en 18000–18006 porque Windows puede reservar el rango 8919–9118 e impedir que Docker enlace los puertos originales.

Cada microservicio usa una base independiente dentro del contenedor PostgreSQL: `usuarios_db`, `solicitudes_db`, `notificaciones_db`, `eventos_db`, `catalogo_db` y `campannas_db`.

## Comprobaciones con curl

Las imágenes de productos viven en `ms-catalogo/src/main/resources/static/images/productos/`
y Spring Boot las sirve como recursos públicos. El API Gateway reenvía
`/images/productos/{nombre}.jpg` al microservicio de catálogo; por ejemplo:
`http://localhost:18000/images/productos/arco_nupcial.jpg`. Los nombres base
se mantienen en `product_assets.image_resource_name` y en la respuesta de
`GET /api/productos`, para que la app los use tanto en las vistas de cliente
como en las de administración.

Verifica el estado de los contenedores:

```powershell
docker compose ps
```

Prueba los endpoints publicos, primero directamente contra cada microservicio y luego por el gateway:

```powershell
curl.exe -i http://localhost:18002/api/productos
curl.exe -i http://localhost:18003/api/eventos
curl.exe -i http://localhost:18005/api/campannas
curl.exe -i http://localhost:18000/api/productos
```

Usuarios permite iniciar sesion sin token. Los SQL de ejemplo insertan `admin@louaraya.cl`; sustituye los marcadores por las credenciales de desarrollo disponibles en tu equipo:

```powershell
curl.exe -i -X POST http://localhost:18001/api/usuarios/login `
  -H "Content-Type: application/json" `
  -d '{"emailOrAlias":"<EMAIL_O_ALIAS>","password":"<CONTRASENA>"}'
```

La respuesta incluye `accessToken`. Usalo como Bearer para comprobar los otros servicios protegidos:

```powershell
curl.exe -i http://localhost:18001/api/usuarios/user_01 `
  -H "Authorization: Bearer <TOKEN>"
curl.exe -i http://localhost:18004/api/solicitudes `
  -H "Authorization: Bearer <TOKEN>"
curl.exe -i "http://localhost:18006/api/notificaciones?userIdString=user_01" `
  -H "Authorization: Bearer <TOKEN>"
```

Los endpoints protegidos responden `401` si se consultan sin autenticacion. Los endpoints de lectura de catalogo, eventos y campannas son publicos.

## Reiniciar y detener

- Volver a ejecutar `run-dockers.bat` reconstruye lo necesario y levanta los servicios; los datos de PostgreSQL se conservan.
- `docker compose down --remove-orphans` detiene y elimina los contenedores y la red, pero conserva el volumen con los datos. La opcion tambien elimina el contenedor Kafka si quedo como huerfano de la configuracion anterior.
- Para empezar desde una base vacia, ejecuta `docker compose down --volumes --remove-orphans` y luego `run-dockers.bat`. **Esto elimina permanentemente los datos de PostgreSQL.**
- El volumen Kafka heredado no pertenece al Compose actual y se conserva. Si tambien quieres borrarlo, despues de detener el stack ejecuta `docker volume rm louaraya-macrame_datos_kafka`.

## Notas

- Se conservan Eureka y API Gateway porque ambos modulos existen en este backend. Las URLs de descubrimiento entre contenedores usan `eureka`; las conexiones JDBC usan `postgres`.
- Kafka no se inicia en esta configuracion y se deshabilitan la creacion de topicos y los listeners en los servicios. Las operaciones que publican eventos Kafka no funcionaran hasta incorporar un broker; esto no modifica el codigo ni las dependencias actuales.
- `.env.example` contiene valores de desarrollo, no aptos para produccion. Sustituye `POSTGRES_PASSWORD` y `JWT_SECRET` antes de usar datos reales.
- El script legado se conserva como `C:\Appmoviles\run-dockers-original.bat`; el `C:\Appmoviles\run-dockers.bat` actual delega en el adaptado de esta carpeta.
