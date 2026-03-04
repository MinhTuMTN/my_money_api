# Stage 1: Build JAR
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY common common
COPY proto-module proto-module
RUN mvn -f common/pom.xml install -DskipTests
RUN mvn -f proto-module/pom.xml install -DskipTests

COPY profile-service profile-service
RUN mvn -f profile-service/pom.xml clean package -DskipTests

# Stage 2: Extract Layers
FROM eclipse-temurin:17-jre-alpine AS builder
WORKDIR /builder
COPY --from=build /app/profile-service/target/*.jar application.jar
RUN java -Djarmode=layertools -jar application.jar extract

# Stage 3: Run
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /builder/dependencies/ ./
COPY --from=builder /builder/spring-boot-loader/ ./
COPY --from=builder /builder/snapshot-dependencies/ ./
COPY --from=builder /builder/application/ ./

EXPOSE 8082
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
