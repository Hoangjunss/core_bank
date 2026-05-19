---
description: 
---


---
name: create-hexagonal-service
description: Scaffold a new microservice with Hexagonal Architecture structure
version: 1.0
---

# Workflow: /create-hexagonal-service <service-name>

## Steps
1. Create Maven module under `services/<service-name>` with appropriate parent pom.
2. Create the folder structure: `domain`, `application`, `adapter`, `infrastructure`.
3. Create `application.yml` with basic config: server.port (auto), spring.application.name, datasource, kafka, redis.
4. Create a sample domain aggregate (use skill `create-domain-aggregate`).
5. Create a sample repository port and persistence adapter (skill `create-persistence-adapter`).
6. Create a sample REST controller (skill `create-rest-adapter`).
7. Create a Dockerfile (multi-stage) for the service.
8. Update root `docker-compose.yml` to include the new service.

## Example Usage
`/create-hexagonal-service fraud-detection`