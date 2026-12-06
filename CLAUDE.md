# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Stack

Java 21, Spring Boot 3.4, Gradle (Kotlin DSL) multi-module, JPA + QueryDSL on MySQL, Redis, Kafka. Tests use JUnit 5, AssertJ, Mockito, Instancio and Testcontainers.

## Commands

```shell
# Local infra (MySQL, Redis, Kafka) — needed to run apps with the `local` profile
docker-compose -f ./docker/infra-compose.yml up
# Optional: Prometheus + Grafana (http://localhost:3000, admin/admin)
docker-compose -f ./docker/monitoring-compose.yml up

./gradlew build                                   # build everything
./gradlew :apps:commerce-api:bootRun              # run the API (profile: local)
./gradlew :apps:commerce-api:test                 # tests for one module
./gradlew :apps:commerce-api:test --tests "com.loopers.domain.example.ExampleModelTest"
./gradlew :apps:commerce-api:test --tests "*ExampleServiceIntegrationTest.Get*"
```

- Tests run with `spring.profiles.active=test`, timezone `Asia/Seoul`, and `maxParallelForks = 1`. Integration/E2E tests start MySQL/Redis via Testcontainers, so Docker must be running.
- There is no linter/formatter task configured; follow `.editorconfig`.
- Manual API requests live in `http/` (IntelliJ HTTP client, env in `http/http-client.env.json`). Swagger UI: `/swagger-ui.html`.

## Module layout

- `apps/*` — runnable Spring Boot apps (only these produce a BootJar): `commerce-api`, `commerce-batch`, `commerce-streamer`.
- `modules/*` — reusable, domain-agnostic configuration (`jpa`, `redis`, `kafka`). `jpa`/`redis`/`kafka` expose `testFixtures` (Testcontainers configs, `DatabaseCleanUp`, `RedisCleanUp`) consumed via `testImplementation(testFixtures(project(":modules:jpa")))`.
- `supports/*` — add-ons (`jackson`, `logging`, `monitoring`).
- Shared config (`jpa.yml`, `redis.yml`, `logging.yml`, `monitoring.yml`) lives in the modules and is pulled into apps via `spring.config.import` in each app's `application.yml`.
- A new module must be added to `settings.gradle.kts` and declared as a dependency in the consuming app's `build.gradle.kts`.

## commerce-api architecture

Layered by package under `com.loopers`, with a DTO per layer boundary:

```
interfaces/api/<domain>   Controller + *V1ApiSpec (OpenAPI interface) + Request/Response DTOs
        │  Request.toInput()            ▲ Response.from(Output)
application/<domain>      *Facade (@Transactional boundary; readOnly by default) + Input/Output
        │  Input.toCommand()            ▲ Output.from(Result)
domain/<domain>           Entity, *Service, *Repository (interface), Command/Result
        ▲
infrastructure/<domain>   *RepositoryImpl (implements domain repo) → *JpaRepository (Spring Data)
```

- DTO holders (`UserInput`, `UserCommand`, `UserResult`, …) are classes with a private constructor containing nested records per use case (`UserCommand.Join`, `UserResult.MyInfo`).
- Domain depends on nothing outward: repositories are domain interfaces implemented in `infrastructure`.
- Errors: throw `CoreException(ErrorType, message)` (`support/error`); `ApiControllerAdvice` turns it into `ApiResponse` (`meta.result/errorCode/message` + `data`). Add new error kinds to `ErrorType`.
- Entities validate invariants in their constructor/static factory (`User.of(...)`) and throw `CoreException(BAD_REQUEST, ...)`.
- The `example` packages are template reference code (and the existing tests target them).

### Entity conventions (current commerce domains: user, point, brand, product, like)

These entities do **not** extend `modules/jpa`'s template `BaseEntity` (it owns an `id` field and uses `ZonedDateTime`). Instead each one:
- uses a named `@Id` column like `user_id` / `product_id` with `@GeneratedValue(strategy = IDENTITY)` (MySQL `AUTO_INCREMENT`); static factories (`User.of(...)`) take no id;
- references other entities by id column only (`ref_brand_id`, `ref_order_id`). **No JPA associations at all** (`@ManyToOne`, `@OneToMany`, `@OneToOne`, `@ManyToMany`), even for children inside one aggregate such as `OrderItem` → `Order`: save and load children through their own repository by the parent id, and combine them in the Service/Facade;
- gets timestamps from a `modules/jpa` mapped superclass, filled by `@PrePersist`/`@PreUpdate` (`LocalDateTime`): `BaseTimeEntity` (`createdAt`, `updatedAt`) or `SoftDeleteEntity` (adds `deletedAt`, `isDeleted()`, idempotent `delete()`). `ProductLike` only has `createdAt` and sets it with its own `@PrePersist`;
- uses `@NoArgsConstructor(access = PROTECTED)`, `@Getter`, a private constructor and a static factory.

## Conventions

- Commit messages: `feat(<domain>): ...`, `fix: ...`, `chore: ...`.
- PRs follow `.github/pull_request_template.md` (Korean; Summary / Context & Decision / Design Overview / Mermaid flow).
- CodeRabbit reviews in Korean and focuses on: `@Transactional` boundaries and readOnly, idempotency, N+1 / fetch strategy and lazy loading outside transactions, entity immutability/encapsulation, keeping business rules in domain, not exposing entities from controllers, preserving exception causes, not logging sensitive data, and tests covering boundary/failure cases.
- Test names use `@DisplayName` in Korean with `@Nested` classes per scenario and `// arrange / act / assert` sections; integration tests clean up with `DatabaseCleanUp.truncateAllTables()` in `@AfterEach`.
