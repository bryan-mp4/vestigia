FROM docker.io/library/maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM docker.io/library/eclipse-temurin:21-jre
RUN apt-get update \
    && apt-get install -y --no-install-recommends fontconfig fonts-dejavu-core \
    && rm -rf /var/lib/apt/lists/*
RUN useradd --system --create-home --uid 10001 appuser \
    && mkdir -p /tmp/uploads \
    && chown -R appuser:appuser /tmp/uploads
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENV UPLOADS_DIR=/tmp/uploads
USER appuser
EXPOSE 8120
ENTRYPOINT ["java", "-Djava.awt.headless=true", "-XX:MaxRAMPercentage=70", "-XX:+UseSerialGC", "-jar", "app.jar"]
