# Email Notification Service

This notification service now supports automated email notifications for user registration and job application events.

## 📧 Email Features

### 1. User Registration Email
- **Trigger**: When a user registers an account
- **Kafka Topic**: `user-registration`
- **Template**: Beautiful HTML template with user details
- **Content**: Welcome message, account details, next steps

### 2. Job Application Email
- **Trigger**: When a user applies for a job
- **Kafka Topics**: `job-application`, `job-application-status`
- **Template**: Professional HTML template with application details
- **Content**: Application confirmation, job details, what's next

## ⚙️ Email Configuration

Update your `application.properties`:

```properties
# Email Configuration (Gmail example)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# Custom Email Settings
app.email.from=noreply@jobportal.com
app.email.support=support@jobportal.com
```

### Gmail Setup
1. Enable 2-Factor Authentication
2. Generate an App Password
3. Use the app password in `spring.mail.password`

## 🚀 Testing Endpoints

### Test User Registration Email
```bash
POST http://localhost:8086/api/test/notifications/sample-user-registration?email=test@example.com
```

### Test Job Application Email
```bash
POST http://localhost:8086/api/test/notifications/sample-job-application?email=test@example.com
```

### Custom User Registration Email
```bash
POST http://localhost:8086/api/test/notifications/user-registration
Content-Type: application/json

{
  "userId": 123,
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phoneNumber": "+1-234-567-8900",
  "address": "123 Main St",
  "city": "New York",
  "state": "NY",
  "country": "USA",
  "jobTitle": "Software Developer",
  "experience": "3 years"
}
```

### Custom Job Application Email
```bash
POST http://localhost:8086/api/test/notifications/job-application
Content-Type: application/json

{
  "applicationId": 12345,
  "userId": 123,
  "jobId": 567,
  "userEmail": "john.doe@example.com",
  "userName": "John Doe",
  "jobTitle": "Senior Developer",
  "companyName": "Tech Corp",
  "jobLocation": "San Francisco, CA",
  "jobType": "Full-time",
  "salary": 120000.0,
  "applicationStatus": "APPLIED",
  "jobDescription": "We are looking for...",
  "requiredSkills": "Java, Spring, React",
  "experienceRequired": "3-5 years"
}
```

## 🔄 Kafka Integration

### Publishing Events from Other Services

#### User Service (User Registration)
```java
// When user registers
UserRegistrationEvent event = new UserRegistrationEvent();
// ... set event properties
kafkaTemplate.send("user-registration", event);
```

#### Job Application Service (Job Application)
```java
// When user applies for job
JobApplicationEvent event = new JobApplicationEvent();
// ... set event properties
kafkaTemplate.send("job-application", event);

// When application status changes
event.setApplicationStatus("UNDER_REVIEW");
kafkaTemplate.send("job-application-status", event);
```

## 📁 File Structure

```
notification-ms/
├── src/main/java/com/notification/
│   ├── dto/
│   │   ├── UserRegistrationEvent.java
│   │   └── JobApplicationEvent.java
│   ├── service/
│   │   └── EmailService.java
│   ├── kafka/
│   │   └── EventConsumer.java
│   ├── config/
│   │   └── EmailConfig.java
│   └── controller/
│       └── TestNotificationController.java
├── src/main/resources/
│   ├── templates/
│   │   ├── user-registration.html
│   │   └── job-application.html
│   └── application.properties
└── README.md
```

## 🎯 Next Steps

1. **Configure Email Settings**: Update SMTP configuration
2. **Test Email Delivery**: Use test endpoints
3. **Integration**: Connect with User and Job services via Kafka
4. **Customization**: Modify email templates as needed
5. **Monitoring**: Check logs for email delivery status

## 📊 Monitoring

Check application logs for:
- `✅ Registration email sent successfully`
- `✅ Job application email sent successfully`
- `❌ Failed to send email` (with error details)

## 🔐 Security Notes

- Never commit email credentials to version control
- Use environment variables or secure configuration
- Consider using cloud email services for production
- Implement rate limiting for email sending