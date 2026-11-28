# Stage 1: Build the Angular frontend
FROM node:22-alpine AS frontend-build
WORKDIR /app/frontend

COPY Frontend/package*.json ./
RUN npm install
COPY Frontend/ ./
RUN npm run build -- --configuration=production

# Stage 2: Build the Spring Boot backend
FROM maven:3.9-eclipse-temurin-25 AS backend-build
WORKDIR /app/backend
COPY pom.xml .
COPY src ./src
COPY --from=frontend-build /app/frontend/dist/EduQuiz/browser ./src/main/resources/static/
RUN mvn clean package -DskipTests

# Stage 3: Run the combined application
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=backend-build /app/backend/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
