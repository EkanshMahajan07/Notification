FROM openjdk:17-jdk-alpine
WORKDIR /app
COPY target/notification-microservice-0.0.1-SNAPSHOT.jar /app/notification-microservice-0.0.1-SNAPSHOT.jar
EXPOSE 8086
CMD ["java", "-jar", "notification-microservice-0.0.1-SNAPSHOT.jar"]
