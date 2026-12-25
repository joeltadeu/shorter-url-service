FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build
COPY pom.xml .
COPY src src
# Tests run in the normal Maven build, not on every image build
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp package -DskipTests

FROM gcr.io/distroless/java25-debian13:nonroot

COPY --from=build /build/target/shorter-url-service.jar /app.jar

EXPOSE 8081

ENV SPRING_PROFILES_ACTIVE=docker

ENTRYPOINT ["java", "-jar", "/app.jar"]
