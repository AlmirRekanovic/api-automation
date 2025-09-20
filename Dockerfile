# Maven + JDK 17 image to run tests
FROM maven:3.9.9-eclipse-temurin-17

WORKDIR /app

# Cache dependencies first
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline

# Copy the rest of the project
COPY . .

# Configurable env (override at docker run)
ENV BASE_URL=https://fakerestapi.azurewebsites.net \
    API_TOKEN="" \
    LOG_HTTP=false


# Default command: run the TestNG suite
CMD ["mvn","-q","-DfailIfNoTests=false","clean","test"]
