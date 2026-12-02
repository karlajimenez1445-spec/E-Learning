FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .

RUN mvn -B dependency:go-offline

COPY src ./src

RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

ENV PORT=8080
ENV TZ=America/Mexico_City
ENV JJM_STORAGE_PATH=/app/almacenamiento

RUN groupadd --system jjm && \
    useradd --system --gid jjm jjm && \
    mkdir -p /app/almacenamiento/videos \
             /app/almacenamiento/documentos \
             /app/almacenamiento/grabaciones \
             /app/almacenamiento/temporales && \
    chown -R jjm:jjm /app

COPY --from=build --chown=jjm:jjm \
    /app/target/jjm-elearning-0.0.1-SNAPSHOT.jar \
    /app/app.jar

USER jjm

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]