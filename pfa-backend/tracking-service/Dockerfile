# Étape 1 : compilation
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -q -B clean package -DskipTests

# Étape 2 : exécution
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
RUN useradd --uid 1001 --no-create-home --shell /usr/sbin/nologin appuser
USER appuser
ENTRYPOINT ["java", "-jar", "app.jar"]