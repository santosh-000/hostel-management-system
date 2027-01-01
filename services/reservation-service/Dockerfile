FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY services services
RUN mvn -B -f services/pom.xml -pl reservation-service -am package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/services/reservation-service/target/reservation-service-1.0.0.jar app.jar
ENV SPRING_PROFILES_ACTIVE=eks
USER 10001:10001
EXPOSE 8082
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-XX:+ExitOnOutOfMemoryError", "-jar", "app.jar"]
