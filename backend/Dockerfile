FROM gradle:8.12-jdk21 AS builder
WORKDIR /home/gradle/project

COPY --chown=gradle:gradle gradle/ gradle/
COPY --chown=gradle:gradle gradlew settings.gradle.kts build.gradle.kts ./
COPY --chown=gradle:gradle src/ src/

RUN gradle bootJar --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /opt/birdybuddy

COPY --from=builder /home/gradle/project/build/libs/*.jar /opt/birdybuddy/app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/opt/birdybuddy/app.jar"]
