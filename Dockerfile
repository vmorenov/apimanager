# ====== Etapa de build ======
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace/app

# Cache de dependencias
COPY pom.xml ./
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests dependency:go-offline

# Código y build
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests package

# ====== Etapa de runtime ======
FROM eclipse-temurin:21-jre
WORKDIR /app

# Usuario no root
RUN useradd -ms /bin/bash appuser
USER appuser

# Copia el jar
COPY --from=build /workspace/app/target/*-SNAPSHOT.jar /app/app.jar


EXPOSE 9090

# Variables útiles (opcionales)
ENV JAVA_OPTS="-XX:+UseZGC -XX:MaxRAMPercentage=75"
ENV SPRING_PROFILES_ACTIVE=prod

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]