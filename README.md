# AI Fitness Microservices

A Spring Boot microservices application where users log workouts and receive AI-generated recommendations from Google Gemini. All traffic enters through a Spring Cloud Gateway that validates Keycloak-issued JWTs.

## Architecture

```
Client
  |
  v
API Gateway (8080)  -- validates JWT (Keycloak, port 8180)
  |   routes via Eureka (8761)
  +--> User Service (8081)      -- registration, profiles (PostgreSQL)
  +--> Activity Service (8082)  -- stores activities (MongoDB)
  |         |
  |         | publishes event
  |         v
  |      RabbitMQ (activity.queue)
  |         |
  |         v
  +--> AI Service (8083)        -- consumes events, calls Gemini, stores recommendations (MongoDB)
```

## Tech stack

| Area | Technology |
|---|---|
| Language and build | Java 21, Maven |
| Framework | Spring Boot 4, Spring Web MVC, Spring Data JPA, Spring Data MongoDB, Bean Validation |
| Gateway | Spring Cloud Gateway (WebFlux) |
| Service discovery | Netflix Eureka |
| Authentication | Keycloak (OAuth2 / JWT), Spring Security OAuth2 Resource Server |
| Messaging | RabbitMQ (Spring AMQP) |
| Databases | PostgreSQL (user service), MongoDB (activity and AI services) |
| AI | Google Gemini API |
| Security | BCrypt password hashing (spring-security-crypto) |
| Tooling | Lombok, Postman |

## Services

| Service | Port | Responsibility |
|---|---|---|
| Eureka | 8761 | Service discovery |
| Keycloak | 8180 | Authentication, issues JWTs (realm `fitness-realm`) |
| Gateway | 8080 | Single entry point, JWT validation, routing |
| User service | 8081 | Register users, fetch profiles |
| Activity service | 8082 | Track and list activities, publish events |
| AI service | 8083 | Generate recommendations with Gemini |

## Run order

1. Start Eureka, Keycloak, RabbitMQ, PostgreSQL and MongoDB
2. Start the user, activity and AI services
3. Start the gateway last

Each service: `./mvnw spring-boot:run`

## Configuration

Secrets are not stored in the repo. Set them as environment variables:

```
GEMINI_API_KEY   # Google Gemini API key (AI service)
DB_PASSWORD      # PostgreSQL password (user service, defaults to a local value)
```

## API through the gateway

All routes need `Authorization: Bearer <token>`. Without a token the gateway returns `401`.

| Method | Path | Description |
|---|---|---|
| POST | /api/users/register | Register a user |
| GET | /api/users/{userId} | Get a user |
| POST | /api/activities | Log an activity |
| GET | /api/activities | List activities (header `X-User-ID`) |
| GET | /api/recommendations/user/{userId} | Recommendations for a user |
| GET | /api/recommendations/activity/{activityId} | Recommendation for an activity |

## Get a token (local)

```
curl -X POST http://localhost:8180/realms/fitness-realm/protocol/openid-connect/token \
  -d grant_type=password -d client_id=fitness-client \
  -d client_secret=<secret> -d username=<user> -d password=<password>
```

## Flow

1. Client gets a JWT from Keycloak.
2. Gateway validates the JWT and routes the request through Eureka.
3. Activity service validates the user, saves the activity and publishes it to RabbitMQ.
4. AI service consumes the message, calls Gemini (with timeouts and retries) and saves the recommendation.
5. Client fetches the recommendation through the gateway.