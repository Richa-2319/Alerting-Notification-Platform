# Alerting & Notification Platform

A comprehensive Spring Boot application that provides a scalable alerting and notification system with admin configurability, user control, and clean OOP design principles.

## 🌟 Features

### MVP Features
- **Admin Alert Management**: Create, update, archive alerts with configurable visibility
- **Multi-Level Targeting**: Organization, Team, and User-level alert targeting
- **Smart Reminders**: Automatic 2-hour reminders until snoozed or expired
- **User Controls**: Read/unread status, daily snooze functionality
- **In-App Notifications**: Primary delivery channel for MVP
- **Analytics Dashboard**: System-wide metrics and alert performance tracking
- **Extensible Architecture**: Future-ready for Email/SMS channels

### Design Patterns Implemented
- **Strategy Pattern**: Pluggable notification channels (In-App, Email, SMS)
- **Observer Pattern**: Real-time alert subscription and delivery
- **State Pattern**: User alert preference management (Read/Unread/Snoozed)

## 🏗️ Architecture

### Core Components
- **Entity Layer**: JPA entities with proper relationships and constraints
- **Repository Layer**: Custom queries for complex operations
- **Service Layer**: Business logic with transaction management
- **Controller Layer**: RESTful APIs with validation and documentation
- **Strategy Layer**: Extensible notification channel implementations
- **Observer Layer**: Event-driven alert processing
- **State Layer**: Stateful user preference management

### Database Schema
- `alerts`: Core alert information with visibility settings
- `users`: User profiles with team associations
- `teams`: Team structure for organizational targeting
- `notification_deliveries`: Delivery tracking and success metrics
- `user_alert_preferences`: Individual user alert states and preferences

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- Git

### Installation & Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd alerting-notification-platform
   ```

2. **Build the application**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application**
    - **API Base URL**: `http://localhost:8080/api`
    - **Swagger UI**: `http://localhost:8080/swagger-ui.html`
    - **H2 Console**: `http://localhost:8080/h2-console`
        - JDBC URL: `jdbc:h2:mem:alerting_db`
        - Username: `sa`
        - Password: (empty)

## 📚 API Documentation

### Admin Endpoints (`/api/admin`)
- `POST /alerts` - Create new alert
- `PUT /alerts/{id}` - Update existing alert
- `GET /alerts` - List all alerts with filters
- `GET /alerts/{id}` - Get specific alert details
- `DELETE /alerts/{id}` - Archive alert
- `POST /reminders/trigger` - Manual reminder trigger (testing)

### User Endpoints (`/api/user`)
- `GET /alerts/active` - Get active alerts for user
- `GET /alerts/preferences` - Get user alert preferences
- `GET /alerts/snoozed` - Get snoozed alerts
- `PUT /alerts/{id}/read` - Mark alert as read
- `PUT /alerts/{id}/unread` - Mark alert as unread
- `PUT /alerts/{id}/snooze` - Snooze alert for the day

### Analytics Endpoints (`/api/analytics`)
- `GET /system` - System-wide metrics
- `GET /alerts/{id}` - Alert-specific metrics

## 🧪 Testing with Seed Data

The application includes comprehensive seed data for testing:

### Test Users
- **admin** (admin@company.com) - System Administrator
- **john.doe** (john.doe@company.com) - Engineering Team
- **jane.smith** (jane.smith@company.com) - Engineering Team
- **alice.johnson** (alice.johnson@company.com) - Marketing Team
- **bob.wilson** (bob.wilson@company.com) - Marketing Team
- **charlie.brown** (charlie.brown@company.com) - Operations Team

### Test Teams
- Engineering, Marketing, Operations, Sales

### Sample API Calls

**Create Organization-wide Alert:**
```bash
curl -X POST http://localhost:8080/api/admin/alerts \
  -H "Content-Type: application/json" \
  -H "User-Id: 1" \
  -d '{
    "title": "System Maintenance",
    "message": "Scheduled maintenance tonight 10 PM - 2 AM",
    "severity": "WARNING",
    "deliveryType": "IN_APP",
    "visibilityType": "ORGANIZATION",
    "expiryTime": "2024-12-31 23:59:59"
  }'
```

**Get Active Alerts for User:**
```bash
curl -X GET http://localhost:8080/api/user/alerts/active \
  -H "User-Id: 2"
```

**Snooze Alert:**
```bash
curl -X PUT http://localhost:8080/api/user/alerts/1/snooze \
  -H "User-Id: 2"
```

**Get System Analytics:**
```bash
curl -X GET http://localhost:8080/api/analytics/system
```

## ⚙️ Configuration

### Reminder Scheduling
- **Frequency**: Every 2 hours (configurable)
- **Snooze Duration**: 24 hours (resets daily)
- **Manual Triggers**: Available for testing via admin endpoints

### Database
- **In-Memory H2**: For development and testing
- **Auto-DDL**: Recreates schema on startup
- **Seed Data**: Automatically loaded for testing

### Security
- **Disabled for MVP**: Focus on functionality
- **Header-Based User ID**: Simulates authentication
- **CORS Enabled**: For frontend integration

## 🔧 Extensibility

### Adding New Notification Channels
1. Implement `NotificationChannel` interface
2. Register as Spring `@Component`
3. The system automatically discovers and uses new channels

```java
@Component
public class SlackNotificationChannel implements NotificationChannel {
    @Override
    public boolean sendNotification(Alert alert, User user) {
        // Implement Slack integration
        return true;
    }
    
    @Override
    public String getChannelType() {
        return "SLACK";
    }
}
```

### Adding New Visibility Types
1. Add enum value to `VisibilityType`
2. Update targeting logic in `NotificationService`
3. Update API validation

### Custom Reminder Frequencies
1. Add field to `Alert` entity
2. Update scheduling logic in `ScheduledReminderService`
3. Extend admin APIs

## 🏃‍♂️ Scheduled Tasks

### Automated Processes
- **Reminder Notifications**: Every 2 hours
- **Expired Snooze Processing**: Every hour
- **Manual Triggers**: Available for testing

### Monitoring
- All scheduled tasks include comprehensive logging
- Failed operations are logged with full stack traces
- Manual triggers available for debugging

## 📊 Analytics & Metrics

### System-Wide Metrics
- Total alerts created
- Delivery success rates
- User engagement rates
- Alerts by severity breakdown
- Read/unread/snoozed distributions

### Alert-Specific Metrics
- Individual alert performance
- User interaction rates
- Engagement analytics

## 🚧 Future Enhancements (Out of MVP Scope)

- **Email/SMS Integration**: Extended notification channels
- **Custom Reminder Frequencies**: Beyond 2-hour intervals
- **Scheduled Alerts**: Cron-based alert scheduling
- **Escalation Policies**: Auto-escalate unacknowledged alerts
- **Role-Based Access Control**: Granular permissions
- **Push Notifications**: Mobile app integration
- **Advanced Analytics**: Machine learning insights
- **Multi-tenancy**: Organization isolation

## 🛠️ Development

### Code Quality
- **Clean Architecture**: Separation of concerns
- **SOLID Principles**: Single responsibility, open/closed, etc.
- **Design Patterns**: Strategy, Observer, State patterns
- **Comprehensive Logging**: Debug and operational visibility
- **Input Validation**: Jakarta validation annotations
- **Error Handling**: Global exception handling

### Testing Strategy
- **Unit Tests**: Service layer logic
- **Integration Tests**: API endpoints
- **Repository Tests**: Data layer
- **Manual Testing**: Comprehensive seed data

## 📝 License

This project is developed as part of a technical assessment and follows standard enterprise development practices.

---

## 🤝 Contributing

This is a demonstration project showcasing clean code practices and enterprise-grade Spring Boot development patterns.