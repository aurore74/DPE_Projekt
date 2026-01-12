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
RUN mvn -q -e -DskipTests -pl quarkus -am package \
 && echo "==== camel target ====" \
 && ls -la /workspace/camel/target

# ---------- run stage ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /workspace/quarkus/target/quarkus-app/ /app/quarkus-app/

EXPOSE 8088
CMD ["sh", "-c", "java -jar /app/quarkus-app/quarkus-run.jar"]
