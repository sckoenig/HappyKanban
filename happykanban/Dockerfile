FROM openjdk:17.0.1-jdk-slim AS builder
WORKDIR /app
COPY . .
RUN chmod +x ./gradlew
RUN ./gradlew clean bootJar

FROM gcr.io/distroless/java17-debian12
COPY --from=builder /app/build/libs /app
WORKDIR /app
EXPOSE 8080
ENTRYPOINT ["java","-jar","happykanban.jar"]