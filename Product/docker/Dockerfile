########################## FRONTEND ##########################

#### Stage 1 ####

# Build pages
FROM node:19 AS frontend-builder
WORKDIR /frontend

# Customer frontend
COPY customer-frontend ./customer
RUN cd customer && npm install && npm run build

# Waiter frontend
COPY waiter-frontend ./waiter
RUN cd waiter && npm install && npm run build

########################## BACKEND ##########################

#### Stage 1 ####

# Build JAR
FROM maven:3.9.6-eclipse-temurin-21 AS backend-builder
WORKDIR /backend

# Copy pom.xml
COPY backend/pom.xml .
RUN mvn -q -e -B dependency:go-offline

# Copy source code
COPY backend/src ./src

# Copy frontend builds into Spring Boot static folder
COPY --from=frontend-builder /frontend/customer/dist ./src/main/resources/static/customer
COPY --from=frontend-builder /frontend/waiter/dist ./src/main/resources/static/waiter

# Build backend JAR
RUN mvn -q -e -B package -DskipTests

#### Stage 2 ####

# Run JAR
FROM eclipse-temurin:21-jre
WORKDIR /app

# Spring Boot port
EXPOSE 8080

# Copy JAR into /backend/target/
COPY --from=backend-builder /backend/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]