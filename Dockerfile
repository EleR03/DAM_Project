# 1) React build
FROM node:22-alpine AS web
WORKDIR /web
COPY web/package.json web/package-lock.json ./
RUN npm ci
COPY web/ .
RUN npm run build

# 2) Spring Boot jar with the React files as static resources (tests already ran in CI)
FROM maven:3.9-eclipse-temurin-17 AS api
WORKDIR /app
COPY backend/pom.xml .
RUN mvn -B -q dependency:go-offline
COPY backend/src src
COPY --from=web /web/dist src/main/resources/static
RUN mvn -B -q package -DskipTests

# 3) runtime, non-root
FROM eclipse-temurin:17-jre
RUN useradd --system app
USER app
COPY --from=api /app/target/*.jar /app/app.jar
ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080
ENTRYPOINT ["java", "-Duser.timezone=Europe/Bucharest", "-XX:MaxRAMPercentage=70", "-jar", "/app/app.jar"]
