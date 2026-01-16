# Autor: Lorenz Schreyer (los5649)

FROM maven:3.9.6-eclipse-temurin-17 AS build

# Stage 1: Build
WORKDIR /build
COPY pom.xml ./
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:17-jre
WORKDIR /app

# Kopiere
COPY --from=build /build/target/quarkus-app/lib/ /work/lib/
COPY --from=build /build/target/quarkus-app/*.jar /work/
COPY --from=build /build/target/quarkus-app/app/ /work/app/
COPY --from=build /build/target/quarkus-app/quarkus/ /work/quarkus/

EXPOSE 8080
CMD ["java", "-jar", "/work/quarkus-run.jar"]