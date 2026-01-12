# ---------- KI-generiert ---------

# ---------- build stage ----------
FROM maven:3.9.8-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml /workspace/pom.xml
COPY quarkus/pom.xml /workspace/quarkus/pom.xml
COPY camel/pom.xml /workspace/camel/pom.xml
RUN mvn -q -e -DskipTests dependency:go-offline

COPY quarkus /workspace/quarkus
COPY camel /workspace/camel

RUN mvn -q -e -DskipTests -pl camel -am package

# ---------- run stage ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /workspace/camel/target/*-all.jar app.jar
CMD ["java","-jar","/app/app.jar"]
