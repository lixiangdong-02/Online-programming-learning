
FROM eclipse-temurin


WORKDIR /app


COPY target/app.jar /app/app.jar


RUN useradd -m runner && chown -R runner:runner /app
USER runner


CMD ["tail", "-f", "/dev/null"]