@echo off
setlocal

:MENU
cls
echo.
echo ============================================
echo   Louarayamacramebackend - MENU PRINCIPAL
echo ============================================
echo.
echo   [1] Iniciar todos los servicios (dev)
echo   [2] Iniciar todos los servicios (test)
echo   [3] Compilar microservicios
echo   [4] Reinstalar dependencias Maven
echo.
echo   --- Servicios individuales ---
echo   [5] Iniciar Eureka
echo   [6] Iniciar ms-usuarios
echo   [7] Iniciar ms-catalogo
echo   [8] Iniciar ms-eventos
echo   [9] Iniciar ms-solicitudes
echo   [10] Iniciar ms-campannas
echo   [11] Iniciar ms-notificaciones
echo.
echo   [0] Salir
echo.
echo ============================================
set /p opcion="  Selecciona una opcion: "

if "%opcion%"=="1" goto RUN_ALL
if "%opcion%"=="2" goto RUN_TEST
if "%opcion%"=="3" goto COMPILE
if "%opcion%"=="4" goto INSTALL
if "%opcion%"=="5" goto RUN_EUREKA
if "%opcion%"=="6" goto RUN_USUARIOS
if "%opcion%"=="7" goto RUN_CATALOGO
if "%opcion%"=="8" goto RUN_EVENTOS
if "%opcion%"=="9" goto RUN_SOLICITUDES
if "%opcion%"=="10" goto RUN_CAMPANNAS
if "%opcion%"=="11" goto RUN_NOTIFICACIONES
if "%opcion%"=="0" goto SALIR

echo.
echo   Opcion invalida. Intenta de nuevo.
timeout /t 2 /nobreak > nul
goto MENU

REM ============================================

:RUN_ALL
cls
echo.
echo ===== Iniciando Eureka Server =====
start "EUREKA" mvn -f eureka spring-boot:run
timeout /t 5 /nobreak > nul
echo ===== Iniciando Microservicios =====
start "MS-USUARIOS" mvn -f ms-usuarios spring-boot:run
start "MS-CATALOGO" mvn -f ms-catalogo spring-boot:run
start "MS-EVENTOS" mvn -f ms-eventos spring-boot:run
start "MS-SOLICITUDES" mvn -f ms-solicitudes spring-boot:run
start "MS-CAMPANNAS" mvn -f ms-campannas spring-boot:run
start "MS-NOTIFICACIONES" mvn -f ms-notificaciones spring-boot:run
echo Todos los servicios han sido lanzados.
pause
goto MENU

:RUN_TEST
cls
echo.
echo ===== Iniciando Eureka Server (test) =====
start "EUREKA" java -jar eureka\target\cl-triskeledu-eureka-1.0-SNAPSHOT.jar --spring.profiles.active=test
timeout /t 5 /nobreak > nul
echo ===== Iniciando Microservicios (test) =====
start "MS-USUARIOS" java -jar ms-usuarios\\target\\cl-triskeledu-usuarios-0.0.1-SNAPSHOT.jar --spring.profiles.active=test
start "MS-CATALOGO" java -jar ms-catalogo\\target\\cl-triskeledu-catalogo-0.0.1-SNAPSHOT.jar --spring.profiles.active=test
start "MS-EVENTOS" java -jar ms-eventos\\target\\cl-triskeledu-eventos-0.0.1-SNAPSHOT.jar --spring.profiles.active=test
start "MS-SOLICITUDES" java -jar ms-solicitudes\\target\\cl-triskeledu-solicitudes-0.0.1-SNAPSHOT.jar --spring.profiles.active=test
start "MS-CAMPANNAS" java -jar ms-campannas\\target\\cl-triskeledu-campannas-0.0.1-SNAPSHOT.jar --spring.profiles.active=test
start "MS-NOTIFICACIONES" java -jar ms-notificaciones\\target\\cl-triskeledu-notificaciones-0.0.1-SNAPSHOT.jar --spring.profiles.active=test
echo Todos los servicios han sido lanzados en modo test.
pause
goto MENU

:COMPILE
cls
echo.
echo ===== Compilando microservicios =====
cd /d C:\louarayamacramebackend\ms-usuarios
call mvn clean install -U
cd /d C:\louarayamacramebackend\ms-catalogo
call mvn clean install -U
cd /d C:\louarayamacramebackend\ms-eventos
call mvn clean install -U
cd /d C:\louarayamacramebackend\ms-solicitudes
call mvn clean install -U
cd /d C:\louarayamacramebackend\ms-campannas
call mvn clean install -U
cd /d C:\louarayamacramebackend\ms-notificaciones
call mvn clean install -U
echo Compilacion completada.
pause
goto MENU

:INSTALL
cls
echo.
echo === REINSTALACION DE DEPENDENCIAS MAVEN ===
echo.
echo Eliminando carpeta .m2 ...
rmdir /s /q %USERPROFILE%\.m2
echo Eliminando carpetas target ...
rmdir /s /q C:\louarayamacramebackend\eureka\target
rmdir /s /q C:\louarayamacramebackend\ms-usuarios\target
rmdir /s /q C:\louarayamacramebackend\ms-catalogo\target
rmdir /s /q C:\louarayamacramebackend\ms-eventos\target
rmdir /s /q C:\louarayamacramebackend\ms-solicitudes\target
rmdir /s /q C:\louarayamacramebackend\ms-campannas\target
rmdir /s /q C:\louarayamacramebackend\ms-notificaciones\target
echo Descargando dependencias nuevamente con Maven ...
mvn clean install -U -DskipTests
echo.
echo === PROCESO COMPLETADO ===
pause
goto MENU

:RUN_EUREKA
cls
echo.
echo ===== Iniciando Eureka =====
start "EUREKA" mvn -f eureka spring-boot:run
echo Eureka iniciado.
pause
goto MENU

:RUN_USUARIOS
cls
echo.
echo ===== Iniciando ms-usuarios =====
start "MS-USUARIOS" mvn -f ms-usuarios spring-boot:run
echo ms-usuarios iniciado.
pause
goto MENU

:RUN_CATALOGO
cls
echo.
echo ===== Iniciando ms-catalogo =====
start "MS-CATALOGO" mvn -f ms-catalogo spring-boot:run
echo ms-catalogo iniciado.
pause
goto MENU

:RUN_EVENTOS
cls
echo.
echo ===== Iniciando ms-eventos =====
start "MS-EVENTOS" mvn -f ms-eventos spring-boot:run
echo ms-eventos iniciado.
pause
goto MENU

:RUN_SOLICITUDES
cls
echo.
echo ===== Iniciando ms-solicitudes =====
start "MS-SOLICITUDES" mvn -f ms-solicitudes spring-boot:run
echo ms-solicitudes iniciado.
pause
goto MENU

:RUN_CAMPANNAS
cls
echo.
echo ===== Iniciando ms-campannas =====
start "MS-CAMPANNAS" mvn -f ms-campannas spring-boot:run
echo ms-campannas iniciado.
pause
goto MENU

:RUN_NOTIFICACIONES
cls
echo.
echo ===== Iniciando ms-notificaciones =====
start "MS-NOTIFICACIONES" mvn -f ms-notificaciones spring-boot:run
echo ms-notificaciones iniciado.
pause
goto MENU

:SALIR
cls
echo.
echo   Hasta luego.
echo.
endlocal
exit /b
