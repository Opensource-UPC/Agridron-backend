# ---------------------------------------------------------------------------
# Build stage
# ---------------------------------------------------------------------------
# Usa la imagen oficial de Maven con JDK 27 preinstalado para evitar descargar
# el distribution del Maven wrapper (apache-maven-3.9.9-bin.zip) durante el build.
FROM maven:3.10.2-eclipse-temurin-27 AS build
WORKDIR /app

COPY pom.xml ./
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---------------------------------------------------------------------------
# Runtime stage
# ---------------------------------------------------------------------------
FROM eclipse-temurin:27-jre

RUN groupadd --system agridron \
    && useradd --system --gid agridron --home-dir /app agridron

WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

USER agridron
EXPOSE 8080

ENV JAVA_OPTS="-XX:+UseSerialGC -Xmx320m -XX:MaxMetaspaceSize=128m -Xss512k"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
