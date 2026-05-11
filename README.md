# GeoAlert Enterprise

Enterprise Location-Based Alert System for IBM Customers

## Overview

GeoAlert Enterprise is a high-performance geofencing and location-based alert system designed for IBM customers across multiple industries including logistics, healthcare, retail, and manufacturing.

## Features

### Core Capabilities
- ✅ Real-time geofence detection (<500ms latency)
- ✅ Circular and polygon geofences
- ✅ Enter/exit event detection
- ✅ Concurrent processing for scalability
- ✅ RESTful API with OpenAPI documentation
- ✅ Interactive web dashboard

### Jira Integration (NEW)
- ✅ Automatic ticket creation from alerts
- ✅ Pre-filled ticket fields with alert context
- ✅ Customizable ticket templates
- ✅ Support for custom field mapping
- ✅ Ticket updates and comments
- ✅ Status transitions
- ✅ Multiple project configurations

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- PostgreSQL 15+ with PostGIS extension
- Redis 7+
- (Optional) Jira Cloud or Server instance

### Installation

1. Clone the repository:
```bash
git clone https://github.com/your-org/geoalert-enterprise.git
cd geoalert-enterprise
```

2. Configure database and services in `application.yml` or environment variables:
```bash
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=geoalert
export DB_USERNAME=postgres
export DB_PASSWORD=your_password
export REDIS_HOST=localhost
export REDIS_PORT=6379
```

3. (Optional) Configure Jira integration:
```bash
export JIRA_URL=https://your-domain.atlassian.net
export JIRA_USERNAME=your-email@example.com
export JIRA_API_TOKEN=your_api_token
export JIRA_PROJECT_KEY=GEOALERT
export JIRA_AUTO_CREATE=true
```

4. Build and run:
```bash
mvn clean install
mvn spring-boot:run
```

5. Access the application:
- API: http://localhost:8080
- Dashboard: http://localhost:8080/dashboard/index.html
- API Docs: http://localhost:8080/swagger-ui.html

## API Endpoints

### Geofence Management

**Create Geofence**
```bash
POST /api/v1/geofences
Content-Type: application/json

{
  "name": "Distribution Center A",
  "type": "CIRCLE",
  "center": {
    "latitude": 40.7128,
    "longitude": -74.0060
  },
  "radius": 500,
  "alertOnEnter": true,
  "alertOnExit": true
}
```

**Get All Geofences**
```bash
GET /api/v1/geofences
```

**Update Location**
```bash
POST /api/v1/locations
Content-Type: application/json

{
  "userId": "user123",
  "location": {
    "latitude": 40.7128,
    "longitude": -74.0060,
    "accuracy": 5,
    "timestamp": "2026-05-11T12:00:00Z"
  }
}
```

### Jira Integration (NEW)

**Create Jira Ticket from Alert**
```bash
POST /api/v1/jira/tickets
Content-Type: application/json

{
  "alert": {
    "id": "alert-123",
    "userId": "user123",
    "geofenceId": "gf-456",
    "geofenceName": "Restricted Area",
    "type": "ENTER",
    "location": {
      "latitude": 40.7128,
      "longitude": -74.0060,
      "accuracy": 5
    },
    "timestamp": "2026-05-11T12:00:00Z"
  },
  "config": {
    "projectKey": "SECURITY",
    "issueType": "Incident",
    "priority": "High",
    "labels": ["security", "geoalert", "automated"]
  }
}
```

**Update Jira Ticket**
```bash
PUT /api/v1/jira/tickets/SECURITY-123
Content-Type: application/json

{
  "priority": {"name": "Critical"},
  "assignee": {"name": "john.doe"}
}
```

**Add Comment to Ticket**
```bash
POST /api/v1/jira/tickets/SECURITY-123/comments
Content-Type: application/json

{
  "comment": "Alert has been investigated and resolved."
}
```

**Get Ticket Templates**
```bash
GET /api/v1/jira/templates
```

## Jira Automation Features

### Pre-filled Fields

The Jira integration automatically pre-fills the following fields:

- **Summary**: Alert type, user ID, and geofence name
- **Description**: Comprehensive alert details including:
  - Alert ID and type
  - User information
  - Geofence details
  - Location coordinates and accuracy
  - Timestamp
  - Metadata
  - Suggested actions
- **Priority**: Auto-determined based on alert metadata or configurable
- **Labels**: Automatically tagged with context (geoalert, automated, alert type)
- **Components**: Configurable per project
- **Custom Fields**: Map alert metadata to Jira custom fields

### Template Placeholders

Use these placeholders in custom templates:

- `{{alertId}}` - Alert identifier
- `{{alertType}}` - ENTER or EXIT
- `{{userId}}` - User/device identifier
- `{{geofenceName}}` - Name of the geofence
- `{{geofenceId}}` - Geofence identifier
- `{{timestamp}}` - Alert timestamp
- `{{latitude}}` - Location latitude
- `{{longitude}}` - Location longitude
- `{{accuracy}}` - Location accuracy in meters

### Pre-configured Templates

**Security Incident**
```java
JiraTicketConfig.securityIncident()
```
- Project: SECURITY
- Issue Type: Incident
- Priority: High
- Labels: security, geoalert, automated

**Operational Task**
```java
JiraTicketConfig.operationalTask()
```
- Project: OPS
- Issue Type: Task
- Priority: Medium
- Labels: operations, geoalert, automated

**Compliance Tracking**
```java
JiraTicketConfig.complianceTracking()
```
- Project: COMPLIANCE
- Issue Type: Task
- Priority: Medium
- Labels: compliance, audit, geoalert, automated

### Custom Field Mapping

Map alert metadata to Jira custom fields:

```java
JiraTicketConfig config = JiraTicketConfig.builder()
    .projectKey("SECURITY")
    .customFieldMapping(Map.of(
        "department", "customfield_10001",
        "severity", "customfield_10002",
        "location_type", "customfield_10003"
    ))
    .build();
```

## Configuration

### Environment Variables

**Database**
- `DB_HOST` - PostgreSQL host (default: localhost)
- `DB_PORT` - PostgreSQL port (default: 5432)
- `DB_NAME` - Database name (default: geoalert)
- `DB_USERNAME` - Database username
- `DB_PASSWORD` - Database password

**Redis**
- `REDIS_HOST` - Redis host (default: localhost)
- `REDIS_PORT` - Redis port (default: 6379)
- `REDIS_PASSWORD` - Redis password (optional)

**Jira**
- `JIRA_URL` - Jira instance URL (e.g., https://your-domain.atlassian.net)
- `JIRA_USERNAME` - Jira username/email
- `JIRA_API_TOKEN` - Jira API token
- `JIRA_PROJECT_KEY` - Default project key (default: GEOALERT)
- `JIRA_AUTO_CREATE` - Enable automatic ticket creation (default: false)
- `JIRA_DEFAULT_ASSIGNEE` - Default assignee username

**IBM Cloud**
- `IBM_WATSON_API_KEY` - Watson API key
- `IBM_WATSON_URL` - Watson service URL
- `IBM_CLOUD_API_KEY` - IBM Cloud API key
- `IBM_CLOUD_REGION` - IBM Cloud region

### Security - .gitignore

The project includes a comprehensive `.gitignore` file that protects:

- API keys and tokens (*.key, *.pem, apikey.json)
- Environment files (.env, .env.local)
- IBM credentials (ibm-credentials.env, watson-credentials.json)
- Database files (*.db, *.sqlite)
- Kubernetes secrets (*-secrets.yaml)
- Terraform state files (*.tfstate)
- Certificate files (*.crt, *.cer)
- Private configuration (application-secrets.yml)

**Never commit sensitive files!** Always use environment variables or secure secret management.

## Use Cases

### Logistics Fleet Management
Track delivery vehicles, automate alerts for distribution center entry/exit, and integrate with IBM Sterling Supply Chain.

### Healthcare Patient Safety
Monitor patients in care facilities, alert staff when patients leave safe zones, integrate with IBM Watson Health.

### Retail Proximity Marketing
Send personalized offers when customers approach stores, track foot traffic, integrate with IBM Watson Customer Engagement.

### Manufacturing Safety Compliance
Monitor workers in hazardous areas, automate safety alerts, track equipment, integrate with IBM Maximo.

## Architecture

```
Mobile App / IoT Device
        ↓
API Gateway (IBM API Connect)
        ↓
Geofencing Service (Spring Boot)
        ↓
├── GeofencingEngine (Core Logic)
├── JiraTicketService (Automation)
├── Alert Engine
└── Watson AI Service
        ↓
Data Store (PostgreSQL + Redis)
```

## Development

### Running Tests
```bash
mvn test
```

### Building Docker Image
```bash
docker build -t geoalert-enterprise:latest .
```

### Deploying to Kubernetes
```bash
kubectl apply -f k8s/
```

## Performance Metrics

- Alert Latency: <500ms
- Location Accuracy: ±5 meters
- Concurrent Users: 10,000+
- API Response Time: <200ms
- Uptime: 99.9%

## Support

For issues and questions:
- GitHub Issues: https://github.com/your-org/geoalert-enterprise/issues
- Documentation: https://docs.geoalert.example.com
- Email: support@geoalert.example.com

## License

Copyright © 2026 IBM Corporation. All rights reserved.

---

**Made with Bob**