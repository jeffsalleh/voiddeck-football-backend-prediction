# Football Prediction Backend

A comprehensive REST API for a football prediction game built with Spring Boot 3.4.1 and Oracle Java 21 LTS.

## Features

### Core Functionality
- **Player Management**: User registration, authentication, and profiles
- **Game Management**: Football fixtures, results, and status tracking
- **Prediction System**: Submit and manage predictions with deadline enforcement
- **Scoring System**: Automated points calculation based on prediction accuracy
- **Rankings**: Real-time leaderboards for weekly and seasonal competitions
- **Admin Controls**: Administrative game result management with audit trails

### Technical Features
- **JWT Authentication**: Secure token-based authentication
- **Role-based Authorization**: Admin and user access controls
- **Database Migrations**: Flyway-managed schema versioning
- **API Documentation**: OpenAPI 3.0 with Swagger UI
- **Container Ready**: Docker and Kubernetes deployment support
- **Comprehensive Logging**: Structured logging with audit trails

## Tech Stack

- **Java**: Oracle Java 21 LTS ✨ (Long Term Support until 2031)
- **Framework**: Spring Boot 3.4.1
- **Database**: PostgreSQL 17 / H2 (development)
- **Security**: Spring Security 6.x with JWT
- **Documentation**: OpenAPI/Swagger
- **Build**: Maven 3.9.x
- **Container**: Docker with Oracle Java base images

## Quick Start

### Prerequisites
- **Oracle Java 21 LTS+** (recommended) - See [oracle-java-setup.md](oracle-java-setup.md) for installation
- Maven 3.9+
- PostgreSQL 17+ (or use Docker Compose)
- Docker (optional, for containerized deployment)

### Running with Docker Compose (Recommended)

```bash
# Clone the repository
git clone <repository-url>
cd football-prediction

# Start all services
docker-compose up -d

# Check service health
docker-compose ps

# View logs
docker-compose logs -f football-api
```

The API will be available at `http://localhost:8080/api`

### Running Locally

```bash
# Start PostgreSQL (or use H2 for development)
# Update application-dev.yml for H2 configuration

# Run the application
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Or build and run
./mvnw clean package
java -jar target/football-prediction-1.0.0.jar
```

## API Documentation

Once running, access the interactive API documentation:
- **Swagger UI**: http://localhost:8080/swagger-ui/index.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

## Authentication

### Register a new user
```bash
curl -X POST http://localhost:8080/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "email": "john@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "password": "password123"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "password": "password123"
  }'
```

### Use JWT Token
```bash
# Include in all authenticated requests
curl -X GET http://localhost:8080/players/me \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Default Accounts

For development/testing:
- **Admin**: username=`admin`, password=`password123`
- **Test Users**: username=`john_doe`, `jane_smith`, etc., password=`password123`

## API Endpoints

### Public Endpoints
- `GET /public/health` - Health check
- `GET /public/info` - Application info
- `POST /auth/login` - User login
- `POST /auth/signup` - User registration

### Authenticated Endpoints
- `GET /games/**` - Game information
- `GET /players/**` - Player information
- `POST /predictions` - Submit predictions
- `GET /rankings/**` - Leaderboards

### Admin Endpoints
- `POST /admin/games/{id}/result` - Update game results
- `POST /admin/games/{id}/verify` - Verify game results
- `POST /admin/games/calculate-points` - Calculate points
- `GET /admin/dashboard/stats` - Admin statistics

## Database Schema

The application uses Flyway migrations for database schema management:

- **V1**: Initial schema (players, games, predictions, etc.)
- **V2**: Sample data for development
- **V3**: Password support for authentication

## Scoring System

### Points Calculation
- **Exact Score**: 5 points
- **Correct Result**: 3 points (win/lose/draw)
- **Wrong Prediction**: 0 points
- **Bonus Points**: High-scoring games, upset predictions

### Rankings
- **Weekly Rankings**: Based on gameweek performance
- **Season Rankings**: Cumulative points across all weeks
- **Tie Breaking**: Total points → Average points → Exact scores

## Development

### Running Tests
```bash
# Use the provided test script (detects Oracle Java)
./run-tests.sh

# Or run Maven directly
./mvnw test

# Test with Oracle Java optimizations
./mvnw test -Doracle.java.optimizations=true
```

### Code Style
The project follows standard Spring Boot conventions and uses:
- Java 21 LTS language features
- Record classes for DTOs
- Modern Spring Security configuration
- Comprehensive input validation

### Database Development
```bash
# Reset database (drops all data)
./mvnw flyway:clean flyway:migrate

# Check migration status
./mvnw flyway:info
```

## Deployment

### Docker Production Build
```bash
# Build optimized image
docker build -t football-prediction:latest .

# Run with external database
docker run -d \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=production \
  -e DB_USERNAME=your_db_user \
  -e DB_PASSWORD=your_db_password \
  football-prediction:latest
```

### Kubernetes Deployment
See `k8s/` directory for Kubernetes manifests (coming soon).

## Configuration

### Environment Variables
- `DB_USERNAME` - Database username
- `DB_PASSWORD` - Database password
- `JWT_SECRET` - JWT signing secret (32+ characters)
- `JWT_EXPIRATION` - Token expiration time (milliseconds)
- `SPRING_PROFILES_ACTIVE` - Active Spring profile

### Application Profiles
- `dev` - H2 database, debug logging
- `docker` - PostgreSQL, container optimized
- `production` - Production settings

## Monitoring

### Health Checks
- Application: `GET /public/health`
- Database: Automatic via Spring Boot Actuator
- Kubernetes: Readiness and liveness probes configured

### Metrics
- Spring Boot Actuator metrics available at `/actuator/metrics`
- Custom business metrics for games, predictions, and users

## Support

For issues and questions:
1. Check the API documentation at `/swagger-ui/index.html`
2. Review application logs
3. Check database connection and migrations
4. Verify JWT token configuration

## License

This project is licensed under the MIT License.