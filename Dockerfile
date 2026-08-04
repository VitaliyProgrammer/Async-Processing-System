# --- Build stage: compiles the jar, not kept in the final image ---
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -B package -DskipTests

# --- Runtime stage: just a JRE + the shaded jar ---
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/async-processing-system-1.0-SNAPSHOT.jar app.jar

EXPOSE 8080
VOLUME /app/data

ENTRYPOINT ["java", "-jar", "app.jar"]
