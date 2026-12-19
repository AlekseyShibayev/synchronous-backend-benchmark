# syntax=docker/dockerfile:1

FROM gradle:9.9.1-jdk21 AS build
WORKDIR /home/gradle/project
COPY --chown=gradle:gradle settings.gradle build.gradle ./
COPY --chown=gradle:gradle common/build.gradle common/build.gradle
COPY --chown=gradle:gradle backend2/build.gradle backend2/build.gradle
COPY --chown=gradle:gradle common/src common/src
COPY --chown=gradle:gradle backend2/src backend2/src
RUN mkdir -p backend1
RUN --mount=type=cache,id=gradle,uid=1000,gid=1000,target=/home/gradle/.gradle,sharing=locked \
    gradle :backend2:bootJar --no-daemon -x test

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /home/gradle/project/backend2/build/libs/synchronous-backend-benchmark-backend2-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8081 9090
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
