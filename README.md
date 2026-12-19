\# AI Fitness Microservices



A Spring Boot microservices application where users log workouts and receive AI-generated recommendations from Google Gemini. All traffic enters through a Spring Cloud Gateway that validates Keycloak-issued JWTs.



\## Architecture



```

Client

&#x20; |

&#x20; v

API Gateway (8080)  -- validates JWT (Keycloak, port 8180)

&#x20; |   routes via Eureka (8761)

&#x20; +--> User Service (8081)      -- registration, profiles

&#x20; +--> Activity Service (8082)  -- stores activities (MongoDB)

&#x20; |         |

&#x20; |         | publishes event

&#x20; |         v

&#x20; |      RabbitMQ (activity.queue)

&#x20; |         |

&#x20; |         v

&#x20; +--> AI Service (8083)        -- consumes events, calls Gemini, stores recommendations

```



\## Tech stack



Java 21, Spring Boot 4, Spring Cloud Gateway (WebFlux), Eureka, Keycloak (OAuth2 / JWT), RabbitMQ, MongoDB, Google Gemini API, Maven.



\## Services



| Service | Port | Responsibility |

|---|---|---|

| Eureka | 8761 | Service discovery |

| Keycloak | 8180 | Authentication, issues JWTs (realm `fitness-realm`) |

| Gateway | 8080 | Single entry point, JWT validation, routing |

| User service | 8081 | Register users, fetch profiles |

| Activity service | 8082 | Track and list activities, publish events |

| AI service | 8083 | Generate recommendations with Gemini |



\## Run order



1\. Start Eureka, Keycloak and RabbitMQ

2\. Start the user, activity and AI services

3\. Start the gateway last



Each service: `./mvnw spring-boot:run`



\## Configuration



Secrets are not stored in the repo. Set them as environment variables:



```

GEMINI\_API\_KEY   # Google Gemini API key (AI service)

DB\_PASSWORD      # database password (user service, defaults to a local value)

```



\## API through the gateway



All routes need `Authorization: Bearer <token>`. Without a token the gateway returns `401`.



| Method | Path | Description |

|---|---|---|

| POST | /api/users/register | Register a user |

| GET | /api/users/{userId} | Get a user |

| POST | /api/activities | Log an activity |

| GET | /api/activities | List activities (header `X-User-ID`) |

| GET | /api/recommendations/user/{userId} | Recommendations for a user |

| GET | /api/recommendations/activity/{activityId} | Recommendation for an activity |



\## Get a token (local)



```

curl -X POST http://localhost:8180/realms/fitness-realm/protocol/openid-connect/token \\

&#x20; -d grant\_type=password -d client\_id=fitness-client \\

&#x20; -d client\_secret=<secret> -d username=<user> -d password=<password>

```



\## Flow



1\. Client gets a JWT from Keycloak.

2\. Gateway validates the JWT and routes the request through Eureka.

3\. Activity service saves the activity and publishes it to RabbitMQ.

4\. AI service consumes the message, calls Gemini and saves the recommendation.

5\. Client fetches the recommendation through the gateway.

