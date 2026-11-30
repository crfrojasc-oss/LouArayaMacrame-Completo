@echo off
echo Descargando microservicios Spring Boot...
echo.
echo Descargando eureka.zip...
curl -o eureka.zip "https://start.spring.io/starter.zip?type=maven-project&language=java&bootVersion=4.2.0&baseDir=eureka&groupId=cl.triskeledu&artifactId=cl-triskeledu-eureka&name=louarayamacramebackend-eureka&description=servicio-eureka&packageName=cl.triskeledu.eureka&packaging=jar&javaVersion=21&dependencies=cloud-eureka-server,devtools"
echo.
echo Descargando ms-usuarios.zip...
curl -o ms-usuarios.zip "https://start.spring.io/starter.zip?type=maven-project&language=java&bootVersion=4.2.0&baseDir=ms-usuarios&groupId=cl.triskeledu&artifactId=cl-triskeledu-usuarios&name=louarayamacramebackend-usuarios&description=servicio-usuarios&packageName=cl.triskeledu.usuarios&packaging=jar&javaVersion=21&dependencies=web,data-jpa,lombok,postgresql,cloud-feign"
echo.
echo Descargando ms-catalogo.zip...
curl -o ms-catalogo.zip "https://start.spring.io/starter.zip?type=maven-project&language=java&bootVersion=4.2.0&baseDir=ms-catalogo&groupId=cl.triskeledu&artifactId=cl-triskeledu-catalogo&name=louarayamacramebackend-catalogo&description=servicio-catalogo&packageName=cl.triskeledu.catalogo&packaging=jar&javaVersion=21&dependencies=web,data-jpa,lombok,postgresql,cloud-feign"
echo.
echo Descargando ms-eventos.zip...
curl -o ms-eventos.zip "https://start.spring.io/starter.zip?type=maven-project&language=java&bootVersion=4.2.0&baseDir=ms-eventos&groupId=cl.triskeledu&artifactId=cl-triskeledu-eventos&name=louarayamacramebackend-eventos&description=servicio-eventos&packageName=cl.triskeledu.eventos&packaging=jar&javaVersion=21&dependencies=web,data-jpa,lombok,postgresql,cloud-feign"
echo.
echo Descargando ms-solicitudes.zip...
curl -o ms-solicitudes.zip "https://start.spring.io/starter.zip?type=maven-project&language=java&bootVersion=4.2.0&baseDir=ms-solicitudes&groupId=cl.triskeledu&artifactId=cl-triskeledu-solicitudes&name=louarayamacramebackend-solicitudes&description=servicio-solicitudes&packageName=cl.triskeledu.solicitudes&packaging=jar&javaVersion=21&dependencies=web,data-jpa,lombok,postgresql,cloud-feign"
echo.
echo Descargando ms-campannas.zip...
curl -o ms-campannas.zip "https://start.spring.io/starter.zip?type=maven-project&language=java&bootVersion=4.2.0&baseDir=ms-campannas&groupId=cl.triskeledu&artifactId=cl-triskeledu-campannas&name=louarayamacramebackend-campannas&description=servicio-campannas&packageName=cl.triskeledu.campannas&packaging=jar&javaVersion=21&dependencies=web,data-jpa,lombok,postgresql,cloud-feign"
echo.
echo Descargando ms-notificaciones.zip...
curl -o ms-notificaciones.zip "https://start.spring.io/starter.zip?type=maven-project&language=java&bootVersion=4.2.0&baseDir=ms-notificaciones&groupId=cl.triskeledu&artifactId=cl-triskeledu-notificaciones&name=louarayamacramebackend-notificaciones&description=servicio-notificaciones&packageName=cl.triskeledu.notificaciones&packaging=jar&javaVersion=21&dependencies=web,data-jpa,lombok,postgresql,cloud-feign"
echo.
echo Descarga completada.
pause
