FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

COPY pom.xml .
COPY config ./config
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

ARG APP_REVISION=local
ENV APP_REVISION=${APP_REVISION}
ENV SPRING_PROFILES_ACTIVE=prod
LABEL org.opencontainers.image.revision=${APP_REVISION}

RUN addgroup -S app && adduser -S app -G app

COPY --from=build --chown=app:app /build/target/*.jar app.jar

USER app

EXPOSE 8090

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
