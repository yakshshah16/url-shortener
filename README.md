# URL Shortener

A scalable URL shortening service built using Java, Spring Boot, PostgreSQL, Redis, Docker, and Maven.

## Features

- Generate short URLs from long URLs
- Custom URL aliases
- URL redirection
- Click tracking and analytics
- URL expiration support
- PostgreSQL persistence
- Redis caching
- Dockerized deployment
- RESTful API architecture

## Technology Stack

### Backend

- Java 17
- Spring Boot
- Spring Data JPA
- Hibernate

### Database

- PostgreSQL

### Caching

- Redis

### DevOps

- Docker
- Docker Compose
- Maven
- GitHub

## Architecture

Client → Spring Boot API → Redis Cache → PostgreSQL

### Main Components

- URL Management Service
- Analytics Service
- PostgreSQL Storage Layer
- Redis Cache Layer
- REST API Layer

## Running Locally

### Prerequisites

- Java 17+
- Maven
- Docker Desktop

### Start Infrastructure

```bash
docker compose up -d
```

### Run Application

```bash
./mvnw spring-boot:run
```

Application URL:

```text
http://localhost:8080
```

## Docker Deployment

Build:

```bash
docker compose build
```

Run:

```bash
docker compose up
```

Stop:

```bash
docker compose down
```

## Example API

### Create Short URL

POST

```http
/api/urls
```

Request:

```json
{
  "originalUrl": "https://www.google.com"
}
```

Response:

```json
{
  "shortCode": "abc123",
  "shortUrl": "http://localhost:8080/abc123"
}
```

## Future Enhancements

- Rate limiting
- User authentication
- QR code generation
- Dashboard analytics
- Distributed ID generation
- Kubernetes deployment
- CI/CD pipeline using GitHub Actions

## Developer

Yaksh Shah

GitHub: https://github.com/yakshshah16
