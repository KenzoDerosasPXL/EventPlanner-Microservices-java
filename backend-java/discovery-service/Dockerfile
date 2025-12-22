FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

COPY pom.xml .
COPY config-service ./config-service
COPY event-service ./event-service
COPY feedbackservice ./feedbackservice
COPY registrationservice ./registrationservice
COPY gateway-service ./gateway-service
COPY discovery-service ./discovery-service

RUN mvn -pl discovery-service -am -DskipTests clean package

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar

EXPOSE 8061
ENTRYPOINT ["java","-jar","app.jar"]
