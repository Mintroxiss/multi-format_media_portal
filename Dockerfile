# syntax=docker/dockerfile:1
FROM eclipse-temurin:25-jdk AS dependencies
WORKDIR /workspace

COPY --chmod=755 gradlew ./
COPY gradle/wrapper/ gradle/wrapper/
RUN ./gradlew --no-daemon --version

COPY settings.gradle.kts build.gradle.kts gradle.properties ./
COPY gradle/libs.versions.toml gradle/
COPY build-logic/ build-logic/
RUN --mount=type=cache,id=media-portal-gradle,target=/root/.gradle/caches,sharing=locked \
    ./gradlew --no-daemon resolveBuildDependencies

FROM dependencies AS build
COPY lombok.config ./
COPY src/main/ src/main/
RUN --mount=type=cache,id=media-portal-gradle,target=/root/.gradle/caches,sharing=locked \
    ./gradlew --no-daemon bootJar

FROM eclipse-temurin:25-jre AS runtime
WORKDIR /app
COPY --from=build /workspace/build/libs/*.jar app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
