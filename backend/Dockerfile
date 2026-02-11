# Stage 1: Build the application
FROM maven:3.9.6-eclipse-temurin-21 AS build

WORKDIR /app

# Copy pom.xml and download dependencies
COPY pom.xml .

# Download dependencies with aggressive retry and timeout settings
# Use single thread (-T 1) to avoid overwhelming the connection
# Set longer connection timeout (120 seconds)
RUN mvn -T 1 -Dmaven.wagon.http.connectionTimeout=120000 \
        -Dmaven.wagon.http.readTimeout=120000 \
        dependency:resolve dependency:resolve-plugins -B || \
    (sleep 5 && mvn -T 1 -Dmaven.wagon.http.connectionTimeout=120000 \
        -Dmaven.wagon.http.readTimeout=120000 \
        dependency:resolve dependency:resolve-plugins -B) || \
    (sleep 10 && mvn -T 1 dependency:resolve -B)

# Copy source code and build
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run the application
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copy the JAR from build stage
COPY --from=build /app/target/*.jar app.jar

# Expose port
EXPOSE 8080

# Set the active profile to docker
ENV SPRING_PROFILES_ACTIVE=docker

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
