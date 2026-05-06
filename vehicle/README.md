# Vehicle Management API

A Spring Boot REST API for managing vehicle schedules and depot information. This application fetches data from external APIs and provides endpoints to retrieve organized schedules.

## Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Build
```bash
mvn clean install
```

### Configure
Edit `src/main/resources/application.properties`:
```properties
api.url=https://your-api-endpoint.com
api.token=your-api-token-here
```

### Run
```bash
mvn spring-boot:run
```
The app starts on `http://localhost:8080`

## API Endpoint

**GET /schedule** - Retrieves vehicle schedules organized by depot ID

Example response:
```json
{
  "1": [
    {
      "vehicle_id": "V001",
      "depot_id": 1,
      "status": "active"
    }
  ]
}
```

## Project Structure

- `VehicleApplication.java` - Main Spring Boot entry point
- `ScheduleController.java` - REST API endpoints
- `application.properties` - Configuration settings
- `pom.xml` - Maven dependencies

## Technology Stack

- Spring Boot 4.0.6
- Spring Web MVC
- Lombok
- Java 17

## Build & Test

```bash
mvn test                              # Run tests
mvn clean install -DskipTests         # Skip tests
```

## Troubleshooting

**Port in use?** Change in `application.properties`:
```properties
server.port=8081
```

**API connection failed?** Verify `api.url` and `api.token` are correct.

**Build errors?** Run `mvn clean` then rebuild.

## Resources

- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [Maven Docs](https://maven.apache.org/guides/)

---

Version: 0.0.1-SNAPSHOT | Last Updated: May 2026
