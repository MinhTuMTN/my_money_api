# Stage 1: Build JAR
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy and install dependencies
COPY common common
COPY proto-module proto-module
RUN mvn -f common/pom.xml install -DskipTests
RUN mvn -f proto-module/pom.xml install -DskipTests

# Build service
COPY authentication-service authentication-service
RUN mvn -f authentication-service/pom.xml clean package -DskipTests

# Stage 2: Extract Layers
FROM eclipse-temurin:17-jre-alpine AS builder
WORKDIR /builder
# Copy the built jar
COPY --from=build /app/authentication-service/target/*.jar application.jar
# Extract layers
RUN java -Djarmode=layertools -jar application.jar extract

# Stage 3: Run (Layered)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
# Copy layers in order of frequency of change (least frequent first)
COPY --from=builder /builder/dependencies/ ./
COPY --from=builder /builder/spring-boot-loader/ ./
COPY --from=builder /builder/snapshot-dependencies/ ./
COPY --from=builder /builder/application/ ./

EXPOSE 8081
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
