# 1. Compiler le projet
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B package -DskipTests

# 2. Garder seulement Java et l'application
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/gestion-stages-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]