# Notification Microservice

A Spring Boot microservice for sending notifications and alerts using Apache Kafka and MySQL for event-driven communication.

## Features

- **Email Notifications**: Send email notifications to users
- **Alert System**: Send urgent alerts to users
- **Kafka Integration**: Asynchronous processing using Kafka topics
- **Database Persistence**: Store notification history in MySQL
- **RESTful API**: Easy-to-use REST endpoints for managing notifications
- **Eureka Service Discovery**: Integrated with Eureka for service registration
- **Zipkin Tracing**: Distributed tracing support

## Technology Stack

- **Spring Boot**: 3.1.10
- **Java**: 17
- **Apache Kafka**: 7.5.0
- **MySQL**: 8.0+
- **Spring Cloud**: 2022.0.5
- **Eureka Client**: Service discovery
- **Spring Mail**: Email sending capability

## Architecture

The notification microservice uses Kafka for asynchronous communication:

- **Kafka Topics**:
  - `notification-topic`: For standard notifications
  - `alert-topic`: For urgent alerts

- **Kafka Consumer Groups**:
  - `notification-group`: Processes notifications
  - `alert-group`: Processes alerts

## Project Structure

```
notification-ms/
├── src/main/java/com/hirehub/notification/
│   ├── NotificationMicroserviceApplication.java
│   ├── controller/
│   │   └── NotificationController.java
│   ├── service/
│   │   └── NotificationService.java
│   ├── kafka/
│   │   ├── NotificationProducer.java
│   │   └── NotificationConsumer.java
│   ├── entity/
│   │   └── Notification.java
│   ├── dto/
│   │   ├── NotificationRequest.java
│   │   └── NotificationResponse.java
│   ├── repository/
│   │   └── NotificationRepository.java
│   └── config/
│       └── KafkaConfig.java
├── src/main/resources/
│   ├── application.properties
│   └── application-docker.properties
├── Dockerfile
├── pom.xml
└── mvnw

```

## API Endpoints

### Send Notification
```http
POST /api/notifications/send
Content-Type: application/json

{
  "recipientId": 1,
  "recipientEmail": "user@example.com",
  "notificationType": "JOB_APPLICATION",
  "subject": "Application Received",
  "message": "Your job application has been received"
}
```

### Send Alert
```http
POST /api/notifications/alert
Content-Type: application/json

{
  "recipientId": 1,
  "recipientEmail": "user@example.com",
  "notificationType": "URGENT",
  "subject": "Important Alert",
  "message": "This is an urgent alert"
}
```

### Get Notification by ID
```http
GET /api/notifications/{notificationId}
```

### Get User Notifications
```http
GET /api/notifications/user/{recipientId}
```

### Get Unread Notifications
```http
GET /api/notifications/user/{recipientId}/unread
```

### Mark Notification as Read
```http
PUT /api/notifications/{notificationId}/read
```

### Mark All Notifications as Read
```http
PUT /api/notifications/user/{recipientId}/read-all
```

### Delete Notification
```http
DELETE /api/notifications/{notificationId}
```

### Health Check
```http
GET /api/notifications/health
```

## Configuration

### Local Development (application.properties)

```properties
server.port=8086
spring.application.name=notification-service

# MySQL Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/notificationdb
spring.datasource.username=root
spring.datasource.password=root

# Kafka Configuration
kafka.bootstrapAddress=localhost:9092

# Eureka Configuration
eureka.client.serviceUrl.defaultZone=http://localhost:8761/eureka/
```

### Docker Environment (application-docker.properties)

```properties
server.port=8086
spring.application.name=notification-service

# MySQL Configuration (Docker)
spring.datasource.url=jdbc:mysql://mysqlcontainer:3306/notificationdb
spring.datasource.username=root
spring.datasource.password=1703HareKrishna#

# Kafka Configuration (Docker)
kafka.bootstrapAddress=kafka:29092

# Eureka Configuration (Docker)
eureka.client.serviceUrl.defaultZone=http://servicereg:8761/eureka/
```

## Running Locally

1. **Start MySQL**: Ensure MySQL is running on `localhost:3306`

2. **Start Zookeeper**:
   ```bash
   docker run -d --name zookeeper -p 2181:2181 confluentinc/cp-zookeeper:7.5.0 \
     -e ZOOKEEPER_CLIENT_PORT=2181 \
     -e ZOOKEEPER_TICK_TIME=2000
   ```

3. **Start Kafka**:
   ```bash
   docker run -d --name kafka -p 9092:9092 -p 29092:29092 \
     --link zookeeper:zookeeper \
     -e KAFKA_ZOOKEEPER_CONNECT=zookeeper:2181 \
     -e KAFKA_ADVERTISED_LISTENERS=PLAINTEXT://kafka:29092,PLAINTEXT_HOST://localhost:9092 \
     -e KAFKA_LISTENER_SECURITY_PROTOCOL_MAP=PLAINTEXT:PLAINTEXT,PLAINTEXT_HOST:PLAINTEXT \
     -e KAFKA_INTER_BROKER_LISTENER_NAME=PLAINTEXT \
     -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 \
     confluentinc/cp-kafka:7.5.0
   ```

4. **Build the project**:
   ```bash
   ./mvnw clean package
   ```

5. **Run the application**:
   ```bash
   ./mvnw spring-boot:run
   ```

## Running with Docker Compose

From the job-portal directory:

```bash
docker-compose up -d
```

This will start all services including:
- MySQL
- Zookeeper
- Kafka
- Notification Microservice
- All other microservices

## Building Docker Image

1. Build the project:
   ```bash
   ./mvnw clean package -DskipTests
   ```

2. Build the Docker image:
   ```bash
   docker build -t notification-service:latest .
   ```

3. Push to Docker registry (optional):
   ```bash
   docker tag notification-service:latest <registry>/notification-service:latest
   docker push <registry>/notification-service:latest
   ```

## Email Configuration

To enable actual email sending, configure SMTP settings in `application.properties` or `application-docker.properties`:

```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.from=noreply@hirehub.com
```

For Gmail, use an [App Password](https://support.google.com/accounts/answer/185833) instead of your actual password.

## Kafka Topics

The service automatically creates the following Kafka topics (if auto-creation is enabled):

- `notification-topic`: For general notifications
  - Consumer Group: `notification-group`
  - Partitions: 1
  - Replication Factor: 1

- `alert-topic`: For urgent alerts
  - Consumer Group: `alert-group`
  - Partitions: 1
  - Replication Factor: 1

## Database Schema

The service uses JPA Hibernate to auto-create the `notifications` table:

```sql
CREATE TABLE notifications (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  recipient_id BIGINT NOT NULL,
  recipient_email VARCHAR(255) NOT NULL,
  notification_type VARCHAR(50) NOT NULL,
  subject VARCHAR(255) NOT NULL,
  message TEXT,
  is_read BOOLEAN DEFAULT FALSE,
  is_sent BOOLEAN DEFAULT FALSE,
  sent_at TIMESTAMP NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

## Service Integration

To integrate this microservice with other services, use one of these approaches:

### 1. Send Notification via REST API
```java
RestTemplate restTemplate = new RestTemplate();
NotificationRequest request = new NotificationRequest(
    userId,
    userEmail,
    "JOB_POSTED",
    "New Job Posted",
    "A new job has been posted in your field of interest"
);
restTemplate.postForObject(
    "http://localhost:8086/api/notifications/send",
    request,
    String.class
);
```

### 2. Publish to Kafka (Direct)
Other microservices can also publish to the Kafka topics directly:

```java
@Autowired
private KafkaTemplate<String, NotificationRequest> kafkaTemplate;

public void notifyUser(NotificationRequest request) {
    kafkaTemplate.send("notification-topic", request);
}
```

## Monitoring and Troubleshooting

### Check Service Health
```bash
curl http://localhost:8086/api/notifications/health
```

### View Logs
```bash
docker logs notificationms
```

### Kafka Topic Monitoring
```bash
# List all topics
docker exec kafka kafka-topics --list --bootstrap-server kafka:9092

# Check topic messages
docker exec kafka kafka-console-consumer --bootstrap-server kafka:9092 \
  --topic notification-topic --from-beginning
```

## Future Enhancements

- SMS notifications support
- Push notifications for mobile apps
- Notification templates
- Scheduled notifications
- Notification preferences per user
- Rate limiting for notifications
- Advanced filtering and search
- Notification analytics

## License

This project is part of the HireHub Job Portal Application.

## Support

For issues or questions, contact the development team.
