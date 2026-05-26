FROM maven:3.8.8-eclipse-temurin-8 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:8-jre
WORKDIR /app
COPY --from=build /app/target/pet-care-backend-1.0.0.jar app.jar
EXPOSE 49283
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
