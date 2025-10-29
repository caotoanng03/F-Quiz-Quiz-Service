# Quiz Service

Business logic layer for the Quiz application system.

## Architecture

This service follows Hexagonal Architecture (Ports & Adapters):
- **Controllers**: REST API endpoints
- **Services**: Business logic
- **Ports**: Interfaces for data access
- **Adaptor Client**: Communicates with Quiz Adaptor (8085) via REST

## Communication Flow

```
BFF (8082) → Quiz Service (8083) → Quiz Adaptor (8085) → Database
```

## Prerequisites

- Java 17+
- Maven 3.6+
- Authorization Server running on port 8081
- Quiz Adaptor running on port 8085

## Configuration

Set environment variables:
```bash
export QUIZ_ADAPTOR_URL=http://localhost:8085
export AUTH_SERVER_URL=http://localhost:8081
```

## Running the Service

```bash
mvn clean install
mvn spring-boot:run
```

Or with specific profile:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## API Endpoints

### Quiz Management (Requires Authentication)
- `POST /api/quizzes` - Create quiz
- `PUT /api/quizzes/{uuid}` - Update quiz
- `DELETE /api/quizzes/{uuid}` - Delete quiz
- `POST /api/quizzes/{uuid}/publish` - Publish quiz

### Quiz Public Access
- `GET /api/quizzes` - List all quizzes
- `GET /api/quizzes/{uuid}` - Get quiz details
- `GET /api/quizzes/status/{status}` - Filter by status
- `GET /api/quizzes/type/{type}` - Filter by type

### Question Management (Requires Authentication)
- `POST /api/quizzes/{quizUuid}/questions` - Add question
- `PUT /api/quizzes/{quizUuid}/questions/{questionUuid}` - Update question
- `DELETE /api/quizzes/{quizUuid}/questions/{questionUuid}` - Delete question

### Quiz Attempts (Public)
- `POST /api/attempts/start` - Start quiz attempt
- `POST /api/attempts/complete` - Complete and submit
- `GET /api/attempts/{attemptUuid}/result` - Get results

## Testing

```bash
mvn test
```

## Health Check

```
http://localhost:8083/health
```

## Security

- JWT-based authentication from Authorization Server
- Stateless session management
- Public endpoints for quiz browsing and taking
- Protected endpoints for quiz management
