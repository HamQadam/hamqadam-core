# ---------- BUILD STAGE ----------
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

# Copy only the POM file to download dependencies
COPY pom.xml .

# Download dependencies (will be cached unless pom.xml changes)
RUN mvn dependency:go-offline -B

# Now copy the rest of the source files
COPY src ./src

# Package the application (no tests)
RUN mvn clean package -DskipTests

# ---------- RUNTIME STAGE ----------
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy the built JAR from the builder stage
COPY --from=builder /app/target/*.jar app.jar

# Set runtime profile via build-time ARG or override with ENV
ARG SPRING_PROFILE=prod
ENV SPRING_PROFILE=${SPRING_PROFILE}

# Optional: Optimize JVM inside containers
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# Start the Spring Boot app with the selected profile
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar --spring.profiles.active=$SPRING_PROFILE --spring.config.location=$SPRING_CONFIG_LOCATION"]
