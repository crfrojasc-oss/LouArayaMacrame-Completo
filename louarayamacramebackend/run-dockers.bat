@echo off
setlocal
cd /d "%~dp0"

echo ====================================================
echo   LouArayaMacrame - INICIO DEL BACKEND CON DOCKER
echo ====================================================
echo.

where docker >nul 2>nul
if errorlevel 1 (
    echo [ERROR] No se encontro Docker. Instala Docker Desktop y vuelve a intentarlo.
    goto :error
)

docker compose version >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Docker Compose no esta disponible.
    goto :error
)

docker info >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Docker no esta en ejecucion. Inicia Docker Desktop y vuelve a intentarlo.
    goto :error
)

if not exist ".env" (
    echo [INFO] Creando .env local desde .env.example...
    copy /Y ".env.example" ".env" >nul
    if errorlevel 1 (
        echo [ERROR] No se pudo crear .env desde .env.example.
        goto :error
    )
)

echo [1/3] Construyendo las imagenes Maven dentro de Docker...
docker compose build
if errorlevel 1 (
    echo [ERROR] Fallo la construccion de una o mas imagenes.
    goto :compose-error
)
echo [OK] Imagenes construidas.
echo.

echo [2/3] Iniciando PostgreSQL, Eureka, los seis microservicios y el gateway...
echo       Compose espera a que PostgreSQL este saludable antes de iniciar los microservicios.
docker compose up -d --wait --wait-timeout 180
if errorlevel 1 (
    echo [ERROR] Uno o mas contenedores no quedaron listos en 180 segundos.
    goto :compose-error
)
echo [OK] Los servicios estan en ejecucion.
echo.

echo [3/3] Estado de los contenedores:
docker compose ps
echo.
echo Gateway:       http://localhost:18000
echo Eureka:        http://localhost:8761
echo PostgreSQL:    localhost:5433
echo Microservicios: puertos 18001 a 18006
echo Emulador Android: usa 10.0.2.2:18000 para el gateway.
echo.
echo Para detener sin borrar datos: docker compose down --remove-orphans
echo Para reiniciar conservando datos: vuelve a ejecutar este archivo.
echo ====================================================
pause
exit /b 0

:compose-error
echo.
echo --- Ultimos registros para diagnostico ---
docker compose logs --tail=80

:error
echo.
pause
exit /b 1
