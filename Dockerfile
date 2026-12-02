# Stage 1: Build the application
FROM eclipse-temurin:25-jdk AS builder

# Set the working directory
WORKDIR /app

# Copy the application code
COPY . .

# Give execution permissions to Maven Wrapper and build the application
RUN chmod +x mvnw && ./mvnw clean package -DskipTests

# Stage 2: Run the application
FROM eclipse-temurin:25-jre

# Set the working directory
WORKDIR /app

# Define the JAR path argument
ARG JAR_FILE=target/gestion-gastos-0.0.1-SNAPSHOT.jar

# Copy the specific JAR file from the builder stage
COPY --from=builder /app/${JAR_FILE} gestion-gastos.jar

# Expose the port the app will run on
EXPOSE 8080

# Run the application
ENTRYPOINT ["java", "-Xmx350m", "-jar", "gestion-gastos.jar"]