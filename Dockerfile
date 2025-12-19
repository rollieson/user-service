# --- Stage 1: Build the application using Maven ---
FROM maven:3.8-openjdk-17 AS build
WORKDIR /app

# Copy only the pom.xml to leverage Docker's layer caching
COPY pom.xml .

# Download all dependencies. This is done as a separate step to leverage Docker's layer caching.
RUN mvn dependency:go-offline

# Copy the rest of the source code
COPY src ./src

# Package the application
RUN mvn package -DskipTests

# --- Stage 2: Create the final, lightweight production image ---
FROM eclipse-temurin:17-jre-focal
WORKDIR /app

# Copy the JAR file from the build stage using a wildcard
COPY --from=build /app/target/user-service-0.0.1-SNAPSHOT.jar .

# Expose the correct port
EXPOSE 8091

# Run the application
ENTRYPOINT ["java", "-jar", "user-service-0.0.1-SNAPSHOT.jar"]
