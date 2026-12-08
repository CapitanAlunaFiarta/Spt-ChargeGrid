# syntax=docker/dockerfile:1
# Un singur Dockerfile pentru toate aplicațiile; argumentul MODULE alege ce se construiește.
# Exemplu: docker build --build-arg MODULE=station-service -t chargegrid/station-service .

# Etapa 1: build Maven (modulul ales + modulul common)
FROM maven:3.9-eclipse-temurin-21 AS build
ARG MODULE
WORKDIR /src
COPY . .
RUN --mount=type=cache,target=/root/.m2 mvn -B -q -pl ${MODULE} -am package -DskipTests

# Etapa 2: doar JRE + fat jar-ul (Make JAR, not WAR)
FROM eclipse-temurin:21-jre
ARG MODULE
WORKDIR /app
RUN useradd --system --no-create-home chargegrid
COPY --from=build /src/${MODULE}/target/${MODULE}-1.0.0.jar app.jar
USER chargegrid
ENTRYPOINT ["java", "-jar", "app.jar"]
