# =========================
# Build (Maven)
# =========================
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /project


COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn

RUN ./mvnw -q -DskipTests dependency:go-offline

COPY src src
RUN ./mvnw -q -DskipTests package

# =========================
# Run (JRE)
# =========================
FROM eclipse-temurin:17-jre
WORKDIR /work

# Quarkus "fast-jar"
COPY --from=build /project/target/quarkus-app/ /work/quarkus-app/

EXPOSE 8080
CMD ["java","-jar","/work/quarkus-app/quarkus-run.jar"]
