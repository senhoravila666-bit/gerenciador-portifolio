# Gerenciador de Portfólio de Projetos

API REST para gerenciamento do ciclo de vida de projetos empresariais, construída com arquitetura de microsserviços.

## Serviços

| Serviço | Responsabilidade | Porta |
|---|---|---|
| `portfolio-service` | Projetos, alocações, relatórios | 8080 |
| `membro-service` | Cadastro e consulta de membros | 8081 |

## Requisitos

- Java 21
- Docker

## Como executar

**1. Banco de dados do membro-service**
```bash
cd membro-service
docker compose up -d
```

**2. Banco de dados do portfolio-service**
```bash
cd portfolio-service
docker compose up -d
```

**3. Subir os serviços** (em terminais separados)
```bash
cd membro-service
./gradlew bootRun
```
```bash
cd portfolio-service
./gradlew bootRun
```

## Acesso

| | URL | Credenciais |
|---|---|---|
| Swagger membro-service | http://localhost:8081/swagger-ui.html | admin / admin123 |
| Swagger portfolio-service | http://localhost:8080/swagger-ui.html | admin / admin123 |

## Stack

Java 21 · Spring Boot 3.4.5 · Spring Data JPA · Spring Security · Spring Cloud OpenFeign · PostgreSQL 16 · Gradle · SpringDoc OpenAPI
