# Showcase Farm

A Spring Boot 4.0.1 application built with Java 21, following hexagonal/clean architecture principles.

## Prerequisites

- Java 21 or higher
- Docker and Docker Compose (for PostgreSQL database)
- Gradle (wrapper included)

## Getting Started

### 1. Start the Database

Start the PostgreSQL database using Docker Compose:

```bash
docker-compose -f .dev/docker-compose.yml up -d
```

Database connection details:
- Host: localhost
- Port: 5435
- Database: showcase-farm
- Username: postgres
- Password: postgres

To stop the database:
```bash
docker-compose -f .dev/docker-compose.yml down
```

### 2. Generate OpenAPI Code

Generate the API code from OpenAPI specifications:

```bash
./gradlew openApiGenerate
```

### 3. Build the Application

Build the entire project:

```bash
./gradlew build
```

### 4. Run the Application

Start the Spring Boot application:

```bash
./gradlew :app:bootRun
```

The application will start on the default Spring Boot port (typically http://localhost:8080).

## Project Structure

The project is organized as a multi-module Gradle project:

- **app**: Main application module with Spring Boot entry point
- **core**: Domain logic and business rules
- **entrypoints**: Input adapters (REST APIs)
  - `rest-api`: REST endpoints
- **output-adapters**: Output adapters (persistence, external services)
  - `jpa-repository-adapter`: Database persistence layer

## Troubleshooting

### Database connection issues
- Ensure Docker is running
- Check if the database container is up: `docker ps | grep showcase-farm-db`
- Verify port 5435 is not in use by another service

### Build failures
- Make sure you're using Java 21: `java -version`
- Try a clean build: `./gradlew clean build`
- Ensure all required dependencies are uncommented in build.gradle files
