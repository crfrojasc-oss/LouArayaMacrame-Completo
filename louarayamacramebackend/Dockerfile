FROM maven:3.9.11-eclipse-temurin-21 AS compilacion

WORKDIR /workspace
COPY . .
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre

WORKDIR /app
ARG APP_JAR
ARG APP_PORT=8080
COPY --from=compilacion /workspace/${APP_JAR} /app/aplicacion.jar

EXPOSE ${APP_PORT}
ENTRYPOINT ["java", "-jar", "/app/aplicacion.jar"]
