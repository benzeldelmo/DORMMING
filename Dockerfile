# Builds the Spring Boot API only. The React app is deployed separately (Vercel).
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY backend/pom.xml .
RUN mvn -q dependency:go-offline
COPY backend/src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENV REQUIRE_HTTPS=true
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
