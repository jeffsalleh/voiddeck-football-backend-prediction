# Football Prediction System - Testing Guide

## Prerequisites
- **Oracle Java 21 LTS** (recommended) - See [oracle-java-setup.md](oracle-java-setup.md)
- Maven 3.8+
- Docker (for database and containerized testing)
- PostgreSQL (or use Docker Compose)

> **Note**: This project is optimized for Oracle Java 21 LTS. While it works with OpenJDK, you'll get better performance, stability, and long-term support with Oracle JDK LTS.

## 1. Quick Start with Docker

```bash
# Start the database and application
docker-compose up -d

# Wait for startup, then test health endpoint
curl http://localhost:8080/api/health
```

## 2. Manual API Testing

### Authentication Endpoints

#### Register a new user
```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testplayer",
    "email": "test@example.com",
    "firstName": "Test",
    "lastName": "Player",
    "password": "password123"
  }'
```

#### Login
```bash
curl -X POST http://localhost:8080/api/auth/signin \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testplayer",
    "password": "password123"
  }'
```

Save the JWT token from the response for subsequent requests.

#### Check username availability
```bash
curl "http://localhost:8080/api/auth/check-username?username=newuser"
```

### Game Endpoints

#### Get all games
```bash
curl http://localhost:8080/api/games
```

#### Get games for current gameweek
```bash
curl http://localhost:8080/api/games/current-gameweek
```

### Prediction Endpoints (Requires Authentication)

#### Submit a prediction
```bash
curl -X POST http://localhost:8080/api/predictions \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "gameId": 1,
    "predictedHomeScore": 2,
    "predictedAwayScore": 1
  }'
```

#### Get your predictions
```bash
curl -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  http://localhost:8080/api/predictions
```

#### Get prediction for specific game
```bash
curl -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  http://localhost:8080/api/predictions/game/1
```

#### Delete a prediction
```bash
curl -X DELETE \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  http://localhost:8080/api/predictions/1
```

### Admin Endpoints (Requires ADMIN role)

First, create an admin user in the database or modify a user to have ADMIN role.

#### Get pending verification games
```bash
curl -H "Authorization: Bearer ADMIN_JWT_TOKEN" \
  http://localhost:8080/api/admin/games/pending-verification
```

#### Update game result
```bash
curl -X PUT http://localhost:8080/api/admin/games/1/result \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN" \
  -d '{
    "homeScore": 3,
    "awayScore": 1
  }'
```

#### Verify game result
```bash
curl -X POST \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN" \
  http://localhost:8080/api/admin/games/1/verify
```

#### Get audit trail
```bash
curl -H "Authorization: Bearer ADMIN_JWT_TOKEN" \
  http://localhost:8080/api/admin/audit/game-results
```

## 3. Database Testing

### Connect to PostgreSQL
```bash
# If using Docker Compose
docker exec -it prediction-db psql -U prediction_user -d prediction_db

# Check tables
\dt

# View sample data
SELECT * FROM teams;
SELECT * FROM games LIMIT 5;
SELECT * FROM players;
SELECT * FROM predictions;
```

### Sample Queries
```sql
-- Check Singapore Premier League teams
SELECT * FROM teams WHERE league = 'Singapore Premier League';

-- View active season and gameweeks
SELECT * FROM seasons WHERE is_active = true;
SELECT * FROM gameweeks WHERE is_active = true;

-- Check predictions with scores
SELECT p.*, pl.username, g.home_team_id, g.away_team_id 
FROM predictions p 
JOIN players pl ON p.player_id = pl.id 
JOIN games g ON p.game_id = g.id;
```

## 4. Swagger UI Testing

Once the application is running:
1. Open http://localhost:8080/swagger-ui.html
2. Explore all available endpoints
3. Test APIs directly from the UI
4. Use the "Authorize" button to add JWT tokens

## 5. Load Testing

### Simple load test with curl
```bash
# Test health endpoint
for i in {1..100}; do
  curl -s http://localhost:8080/api/health > /dev/null &
done
wait
```

### Using Apache Bench (if installed)
```bash
# 100 requests with 10 concurrent users
ab -n 100 -c 10 http://localhost:8080/api/health

# Test login endpoint
ab -n 50 -c 5 -p login.json -T application/json http://localhost:8080/api/auth/signin
```

## 6. Test Scenarios

### Complete User Journey
1. Register new user
2. Login to get JWT token
3. View available games
4. Submit predictions for upcoming games
5. View your predictions
6. Update a prediction (before deadline)
7. Try to predict after deadline (should fail)

### Admin Journey
1. Login as admin
2. View pending game results
3. Update game results
4. Verify game results
5. View audit trail
6. Check that points are calculated

### Error Testing
1. Try to access protected endpoints without token
2. Use expired/invalid JWT tokens
3. Submit invalid prediction data
4. Try admin operations as regular user
5. Test duplicate predictions
6. Test predictions after deadline

## 7. Performance Monitoring

Monitor application metrics:
```bash
# Check memory usage
curl http://localhost:8080/actuator/metrics/jvm.memory.used

# Check HTTP requests
curl http://localhost:8080/actuator/metrics/http.server.requests
```

## Troubleshooting

### Common Issues
1. **Database connection failed**: Ensure PostgreSQL is running
2. **Tests failing**: Check if Testcontainers can start Docker containers
3. **JWT errors**: Verify token format and expiration
4. **CORS issues**: Check frontend origin configuration

### Logs
```bash
# View application logs
docker logs prediction-app

# View database logs
docker logs prediction-db
```

### Reset Database
```bash
# Stop containers and remove volumes
docker-compose down -v

# Restart with fresh database
docker-compose up -d
```