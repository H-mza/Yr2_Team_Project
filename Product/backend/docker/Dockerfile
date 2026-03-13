## Stage 1 ##
# Build JAR
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

# Copy pom.xml
COPY pom.xml .
RUN mvn -q -e -B dependency:go-offline

# Copy source code
COPY src ./src

# Build application
RUN mvn -q -e -B package -DskipTests


## Stage 2 ##
# Run JAR
FROM eclipse-temurin:21-jre
WORKDIR /app

# Spring Boot port
EXPOSE 8080

# Copy JAR into /app/target/
COPY --from=build /app/target/*.jar ./target/app.jar

ENTRYPOINT ["java", "-jar", "target/app.jar"]
