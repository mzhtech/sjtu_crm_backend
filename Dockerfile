FROM maven:3.9.9-eclipse-temurin-8 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:8-jre
WORKDIR /app
RUN groupadd -r app && useradd -r -g app app && mkdir -p /app/uploads && chown -R app:app /app
USER app
COPY --from=build /workspace/target/*.jar /app/app.jar
ENV SERVER_PORT=8080 \
    SPRING_PROFILES_ACTIVE=local \
    UPLOAD_STORAGE_DIR=/app/uploads
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
