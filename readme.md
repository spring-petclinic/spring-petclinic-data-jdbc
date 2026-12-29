# Spring PetClinic Sample Application built with Spring Data JDBC
![Build Maven](https://github.com/spring-petclinic/spring-petclinic-data-jdbc/workflows/Build%20Maven/badge.svg)

This is a branch of the official [Spring PetClinic](https://github.com/spring-projects/spring-petclinic) application with domain & persistence layer built with [Spring Data JDBC](https://spring.io/projects/spring-data-jdbc) instead of [Spring Data JPA](https://spring.io/projects/spring-data-jpa).

Additionally:

- uses [Flyway](https://flywaydb.org/) for database schema and sample data migrations (`src/main/resources/db/migration/`)
- uses [Testcontainers](https://testcontainers.com/) to spin up MySQL during integration tests
- uses [Caffeine](https://github.com/ben-manes/caffeine) for caching
- uses [Spotless](https://github.com/diffplug/spotless) for code formatting (`./mvnw spotless:apply`)

Check the original project [README](https://github.com/spring-projects/spring-petclinic/blob/main/README.md) for an introduction to the project and how to contribute.

## Running PetClinic locally

Start MySQL with Docker Compose, then launch the Spring Boot application:

```bash
docker compose up -d
./mvnw spring-boot:run
```

You can then access PetClinic at http://localhost:8080/.

## Building & Testing

Integration tests rely on Testcontainers and require a running Docker daemon:

```bash
./mvnw spotless:apply
./mvnw package
```

To recompile the SCSS stylesheets into `src/main/resources/static/resources/css/petclinic.css`:

```bash
./mvnw generate-resources -Pcss
```

## Understanding the Spring Petclinic application with a few diagrams

[See the presentation here](https://fr.slideshare.net/AntoineRey/spring-framework-petclinic-sample-application)

## Interesting Spring Petclinic forks

The Spring Petclinic `main` branch in the [spring-projects](https://github.com/spring-projects/spring-petclinic)
GitHub org is the "canonical" implementation, currently based on Spring Boot and Thymeleaf.

This [spring-petclinic-data-jdbc](https://github.com/spring-petclinic/spring-petclinic-data-jdbc) project is one of the [several forks](https://spring-petclinic.github.io/docs/forks.html)
hosted in a special GitHub org: [spring-petclinic](https://github.com/spring-petclinic).
If you have a special interest in a different technology stack
that could be used to implement the Pet Clinic then please join the community there.
