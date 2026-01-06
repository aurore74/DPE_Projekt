# Autor: Lorenz Schreyer (los5649)

FROM maven:3.9.6-eclipse-temurin-17 AS build

# Stage 1: Build
WORKDIR /build
COPY pom.xml ./
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:17-jre
WORKDIR /app

# Kopiere
COPY --from=build /build/target/camel-1.0.0-SNAPSHOT.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
