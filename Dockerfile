# Build stage
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY .mvn .mvn
COPY mvnw mvnw
COPY mvnw.cmd mvnw.cmd
COPY src src
COPY python_modules python_modules

RUN mvn -q -DskipTests package

# Runtime stage
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN apt-get update \
    && apt-get install -y --no-install-recommends python3 python3-pip fonts-dejavu-core \
    && rm -rf /var/lib/apt/lists/*

COPY python_modules/carnet_generator/requirements.txt /tmp/requirements.txt
RUN python3 -m pip install --break-system-packages --no-cache-dir -r /tmp/requirements.txt

COPY --from=build /app/target/biometricaccess-0.0.1-SNAPSHOT.jar /app/biometricaccess.jar
COPY --from=build /app/python_modules /app/python_modules
COPY --from=build /app/src/main/resources/static/img /app/src/main/resources/static/img
COPY --from=build /app/src/main/resources/application.properties /app/src/main/resources/application.properties

ENV APP_PYTHON_COMMAND=python3
ENV APP_CARNET_ENABLED=true

EXPOSE 8080
CMD ["sh", "-c", "java -jar /app/biometricaccess.jar"]
