---
name: sync-canonical
description: >-
  Synchronize the spring-petclinic-data-jdbc repository with the original canonical
  spring-projects/spring-petclinic repository. Make sure to use this skill whenever the
  user asks to sync or merge changes from the original/canonical/initial Spring Petclinic
  repository, align with upstream Petclinic commits, upgrade Spring Boot by pulling from
  canonical/main, or resolve conflicts between canonical Petclinic and this
  Spring Data JDBC fork.
---

# Synchronize with Canonical Spring Petclinic (`sync-canonical`)

This skill guides you through synchronizing `spring-petclinic-data-jdbc` with the official [spring-projects/spring-petclinic](https://github.com/spring-projects/spring-petclinic) repository (`canonical`) while preserving all Spring Data JDBC domain/persistence choices, Flyway migrations, Testcontainers MySQL setup, Caffeine caching, and Spotless formatting established by the maintainers.

## Context & Goal

`spring-petclinic-data-jdbc` is a fork of the canonical `spring-petclinic` sample application whose domain and persistence layer is built with **Spring Data JDBC** instead of Spring Data JPA. Periodically, we bring in Spring Boot upgrades, dependency/build improvements, Bootstrap/SCSS UI updates, i18n translations, controller enhancements (pagination, flash messages, validations), and web/i18n tests from `canonical/main` without breaking the fork's deliberate technical choices.

---

## Step-by-Step Workflow

### 1. Prepare Remotes and Branch

1. Verify the git remotes and ensure `canonical` points to `spring-projects/spring-petclinic`:
   ```bash
   git remote -v
   ```
   If `canonical` is missing, add it:
   ```bash
   git remote add canonical https://github.com/spring-projects/spring-petclinic.git
   ```
2. Fetch the latest changes from `canonical` and `origin`:
   ```bash
   git fetch --multiple canonical origin
   ```
3. Ensure local `master` is up to date with `origin/master`:
   ```bash
   git checkout master
   git merge --ff-only origin/master
   ```
4. Inspect what changed in `canonical/main`:
   ```bash
   git log canonical/main -n 20 --oneline
   git diff HEAD..canonical/main --stat
   ```
   Look out for:
   - Spring Boot parent upgrades (e.g., `4.2.x`, `4.3.x`) and Maven wrapper / plugin versions (`jacoco`, `libsass`, `webjars-bootstrap`, `webjars-font-awesome`)
   - Controller improvements (pagination, `RedirectAttributes` flash messages, input validation, `WebConfiguration`)
   - UI / SCSS / static asset / Thymeleaf template changes
   - Changes to `src/main/resources/messages/messages*.properties` or newly added translation files
   - New web/unit/i18n test classes in `src/test/java`
5. Create and switch to a dedicated synchronization branch from `master`:
   ```bash
   git checkout -b feature/sync-spring-boot-<version> master
   ```
   *(Or `feature/sync-canonical` if not tied to a specific Spring Boot upgrade).*

---

### 2. Bring In Canonical Changes Selectively

Because `spring-petclinic-data-jdbc` replaces the entire JPA persistence layer and diverged historically from `canonical/main` (different branch history, no Gradle, Flyway + MySQL instead of H2/JPA), prefer inspecting and porting changes selectively from `canonical/main` (e.g., via `git show canonical/main:<path>` or `git checkout canonical/main -- <path>` for pure UI/i18n/static assets) rather than running an unguided `git merge canonical/main`.

---

### 3. Preserve `spring-petclinic-data-jdbc` Invariants

When porting upstream upgrades from `canonical/main`, adopt Spring Boot, UI, i18n, and controller improvements while strictly preserving the following fork invariants:

#### A. Maven Build (`pom.xml`) — Maven-Only
- **Project Coordinates**: Keep `<artifactId>spring-petclinic-data-jdbc</artifactId>` (do not revert to `spring-petclinic`).
- **No Gradle**: Do not copy `build.gradle`, `settings.gradle`, `gradlew`, `gradlew.bat`, or `gradle/` from `canonical/main`.
- **Parent & Web/Tool Versions**: Adopt the new `<parent>` (`spring-boot-starter-parent`) version and updated versions (`webjars-bootstrap.version`, `webjars-font-awesome.version`, `jacoco.version`, `libsass.version`, Maven wrapper) from `canonical/main`.
- **Persistence & Database Dependencies**:
  - Keep `spring-boot-starter-data-jdbc` and `spring-boot-starter-data-jdbc-test` (in `<scope>test</scope>`). Do **not** add `spring-boot-starter-data-jpa`, H2, or PostgreSQL.
  - Keep `com.mysql:mysql-connector-j` (`runtime`), `org.springframework.boot:spring-boot-starter-flyway`, and `org.flywaydb:flyway-mysql`.
  - Keep `spring-boot-testcontainers`, `testcontainers-junit-jupiter`, and `testcontainers-mysql` in `<scope>test</scope>`.
- **Caching**: Keep `com.github.ben-manes.caffeine:caffeine` with simple `@EnableCaching` in `CacheConfiguration.java` (do **not** add `javax.cache:cache-api` / Ehcache / JCache).
- **Formatting with Spotless**: Keep `com.diffplug.spotless:spotless-maven-plugin` using `etc/formatting.xml` and `etc/license.txt` (do **not** replace it with `spring-javaformat-maven-plugin` unless explicitly requested by the maintainers).
- **Surefire Test Profile**: Keep `<argLine>-Dspring.profiles.active=test</argLine>` on `maven-surefire-plugin` so integration tests automatically activate `application-test.properties` (Testcontainers MySQL).
- **CSS Compilation Profile**: Keep the `css` Maven profile (`maven-dependency-plugin` unpack + `libsass-maven-plugin`) to compile `src/main/scss/` into `src/main/resources/static/resources/css/petclinic.css`.

#### B. Domain Model & Spring Data JDBC Repositories
- **Flat Aggregates & Java Records**: Preserve the Spring Data JDBC domain design without JPA annotations or `model/` base classes (`BaseEntity`, `NamedEntity`, `Person`):
  - `owner/Owner.java`, `owner/Pet.java`, `owner/PetType.java` (`record`), `visit/Visit.java`
  - `vet/Vet.java`, `vet/Specialty.java` (`record`), `vet/SpecialtyRef.java` (`@Table("vet_specialty")` `record`), `vet/VetDto.java` (`record`), `vet/Vets.java` (`record`)
  - When `canonical` adds Bean Validation annotations (`@NotBlank`, `@Size`, `@Pattern`, etc.) to `Person`, `Owner`, or `Visit`, apply them directly to `Owner.java` / `Visit.java` (matching the column sizes in `V001__schema.sql`).
- **Separate Repositories**: Preserve `OwnerRepository`, `PetRepository`, `VisitRepository`, `VetRepository`, and `SpecialtyRepository` extending Spring Data `Repository` (not `JpaRepository`). When `canonical` adds pagination or new queries, add corresponding Spring Data JDBC queries/methods without introducing JPA or altering the aggregate boundaries.

#### C. Database Configuration, Flyway & Docker
- **MySQL + Flyway Only**: Preserve `src/main/resources/db/migration/V001__schema.sql` and `V002__data.sql`. Do **not** copy `src/main/resources/db/{h2,mysql,postgres}/` or `application-{mysql,postgres}.properties` from `canonical/main`.
- **Properties**: Preserve `src/main/resources/application.properties` (MySQL datasource, `spring.test.database.replace=none`, `/manage` actuator base path) and `src/main/resources/application-test.properties` (`spring.datasource.url=jdbc:tc:mysql:<version>://hostname/databasename`).
- **`docker-compose.yml`**: Keep the MySQL service definition for local development, aligning the MySQL image tag with `application-test.properties` when upgrading.

#### D. Controllers & Thymeleaf Templates
When porting updates from `canonical/main` to `OwnerController`, `PetController`, `VisitController`, `VetController`, and `src/main/resources/templates/`:
- **`fragments/selectField.html`**: Preserve `th:value="${item.id}" th:text="${item.name}"` (because `Pet.type` stores the `Integer` foreign key ID while `types` is a `Collection<PetType>`).
- **`owners/ownersList.html`**: Adapt `listOwners` iteration to `OwnerController.OwnerDetails(Owner owner, List<Pet> pets)` (`owner.owner.id`, `owner.owner.firstName`, `owner.pets`).
- **`owners/ownerDetails.html`**: Adapt pet iteration to `${pets}` containing `OwnerController.PetDetails(Pet pet, PetType type, List<Visit> visits)` (`pet.pet.name`, `pet.type.name`, `pet.visits`, `pet.pet.id`).
- **`pets/createOrUpdateVisitForm.html`**: Adapt previous visits iteration to `${petVisits}` (and pet type display to `${petType?.name}`).
- **`vets/vetList.html`**: Works directly with `List<VetDto>` exposed as `listVets` (`vet.firstName`, `vet.lastName`, `vet.specialties`, `vet.nrOfSpecialties`, `specialty.name`).
- **`fragments/layout.html` & Static Assets**: Adopt canonical's Bootstrap 5 layout, Font Awesome webjar, `spring-logo.svg`, SCSS sources (`src/main/scss/`), compiled `src/main/resources/static/resources/css/petclinic.css`, and `.gitattributes` (`linguist-generated=true`).

#### E. Internationalization & Tests
- **i18n (`src/main/resources/messages/messages*.properties`)**: Copy all message bundles directly from `canonical/main` and keep `I18nPropertiesSyncTest` passing.
- **Tests**:
  - Keep `ClinicServiceTests` annotated with `@DataJdbcTest` (not `@DataJpaTest`) and `PetclinicIntegrationTests` running against Testcontainers MySQL.
  - Do **not** import canonical's JPA-specific or H2/Postgres-specific tests (`PostgresIntegrationTests`, `MysqlTestApplication`, etc.).
  - Keep web/unit tests (`OwnerControllerTests`, `PetControllerTests`, `VisitControllerTests`, `VetControllerTests`, `PetTypeFormatterTests`, `PetValidatorTests`, `WelcomeControllerTests`, `CrashControllerTests`, `I18nPropertiesSyncTest`) aligned with canonical behavior and Spring Data JDBC mocks.

---

### 4. Format, Verify, and Validate

Always apply Spotless formatting and run the full Maven build (which executes unit tests, Spotless check, and Testcontainers MySQL integration tests — requires Docker):

1. **Apply Spotless Formatting**:
   ```bash
   ./mvnw spotless:apply
   ```
2. **If SCSS files changed, recompile CSS**:
   ```bash
   ./mvnw generate-resources -Pcss
   ```
3. **Run Full Maven Verification (Spotless check + Unit & Integration Tests)**:
   ```bash
   ./mvnw verify
   ```

---

### 5. Commit, Push, and Create the Pull Request

1. **Review Changes**:
   ```bash
   git status
   git diff --stat
   ```
2. **Commit on the Synchronization Branch**:
   ```bash
   git add -A
   git commit -m "Sync with canonical Spring Petclinic (Spring Boot <version>)"
   ```
3. **Push and Open a Pull Request** against `spring-petclinic/spring-petclinic-data-jdbc` (`master` branch), summarizing the canonical changes ported and confirming that Spring Data JDBC / Flyway / Testcontainers / Spotless invariants were preserved.
