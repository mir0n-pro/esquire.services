FROM eclipse-temurin:25-jre-jammy
WORKDIR /app

# Create a non-root user for security
RUN useradd -ms /bin/bash springuser
USER springuser

# The jar built locally ('mvn package') before 'docker compose build'
COPY target/esquire-blinky-postern.jar app.jar
