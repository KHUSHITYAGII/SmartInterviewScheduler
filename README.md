# Smart Interview Scheduler

A comprehensive interview scheduling system built with Spring Boot and React that automates the process of scheduling, managing, and tracking interviews.

## 🚀 Features

- **User Management**: Support for Admin, HR, Interviewer, and Candidate roles
- **Smart Scheduling**: Automatic conflict detection and resolution
- **Calendar Integration**: Google Calendar synchronization
- **Real-time Notifications**: Email, SMS, and push notifications
- **WebSocket Support**: Real-time updates for interview status
- **RESTful API**: Complete REST API with Swagger documentation
- **Security**: JWT-based authentication and authorization
- **Database Support**: MySQL with H2 for testing

## 🛠️ Tech Stack

- **Backend**: Spring Boot 3.2, Spring Security, Spring Data JPA
- **Database**: MySQL 8.0 (H2 for testing)
- **Authentication**: JWT (JSON Web Tokens)
- **Documentation**: OpenAPI 3.0 (Swagger)
- **Containerization**: Docker & Docker Compose
- **Build Tool**: Maven

## 📋 Prerequisites

- Java 17 or higher
- Docker and Docker Compose
- Maven 3.6+ (if running locally)
- MySQL 8.0+ (if not using Docker)

## 🚀 Quick Start

### Using Docker (Recommended)

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd smart-interview-scheduler
   ```

2. **Set environment variables** (optional)
   ```bash
   export EMAIL_USERNAME=your-email@gmail.com
   export EMAIL_PASSWORD=your-app-password
   ```

3. **Run the startup script**
   ```bash
   chmod +x run.sh
   ./run.sh
   ```

4. **Access the application**
   - API: http://localhost:8080
   - API Documentation: http://localhost:8080/swagger-ui.html

### Manual Setup

1. **Setup MySQL Database**
   ```sql
   CREATE DATABASE interview_scheduler;
   ```

2. **Configure Application**
   - Update `src/main/resources/application.yml`
   - Set database credentials and email configuration

3. **Build and Run**
   ```bash
   mvn clean package
   java -jar target/smart-interview-scheduler-0.0.1-SNAPSHOT.jar
   ```

## 📖 API Documentation

Once the application is running, access the complete API documentation at:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

## 🔐 Default Credentials

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@scheduler.com | admin123 |
| Interviewer | interviewer1@company.com | admin123 |
| Candidate | candidate1@email.com | admin123 |
| HR | hr@company.com | admin123 |

## 📚 API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration

### Interviews
- `GET /api/interviews` - Get all interviews
- `POST /api/interviews` - Schedule new interview
- `PUT /api/interviews/{id}` - Update interview
- `DELETE /api/interviews/{id}` - Cancel interview

### Users
- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID
- `PUT /api/users/{id}` - Update user

## 🏗️ Project Structure

```
src/
├── main/
│   ├── java/com/smartscheduler/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── entity/         # JPA entities
│   │   ├── enums/          # Enumerations
│   │   ├── exception/      # Exception handling
│   │   ├── repository/     # Data repositories
│   │   ├── security/       # Security configuration
│   │   └── service/        # Business logic
│   └── resources/
│       ├── application.yml # Application configuration
│       └── google-credentials.json # Google API credentials
├── test/                   # Unit and integration tests
├── Dockerfile             # Docker container configuration
├── docker-compose.yml     # Multi-container setup
└── pom.xml               # Maven dependencies
```

## 🔧 Configuration

### Email Configuration
Update `application.yml`:
```yaml
spring:
  mail:
    host: smtp.gmail.com
    username: ${EMAIL_USERNAME}
    password: ${EMAIL_PASSWORD}
```

### Google Calendar Integration
1. Create a Google Cloud Project
2. Enable Calendar API
3. Create service account and download credentials
4. Place credentials in `google-credentials.json`

## 🧪 Testing

Run tests with Maven:
```bash
mvn test
```

For integration tests:
```bash
mvn test -Dtest=*IntegrationTest
```

## 📦 Deployment

### Docker Deployment
```bash
docker-compose up -d
```

### Production Deployment
1. Set production profile: `spring.profiles.active=prod`
2. Configure production database
3. Set secure JWT secret
4. Enable HTTPS
5. Configure proper logging

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🐛 Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Check MySQL is running
   - Verify credentials in `application.yml`

2. **Email Notifications Not Working**
   - Verify Gmail app password
   - Check firewall settings

3. **Google Calendar Integration Issues**
   - Ensure service account has proper permissions
   - Verify credentials file path

### Logs
View application logs:
```bash
docker-compose logs -f app
```

## 📞 Support

For support and questions:
- Create an issue on GitHub
- Check the documentation
- Review the FAQ section

---

Made with ❤️ for efficient interview scheduling