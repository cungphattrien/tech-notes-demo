# Episode 9: Flyway, managing database migrations in Spring Boot

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 8 (`../08-spring-data-jpa/`, Spring Boot 4.1.2, Java 25). The table structure is now managed by Flyway 12.4.0 instead of the Docker init script. The Mộc shop data is sample data.

## Changes from episode 8

- `pom.xml`: added `spring-boot-starter-flyway` and `flyway-database-postgresql`.
- `src/main/resources/db/migration/V1__create_tables.sql`: the three tables of episode 3 (formerly `db/01-schema.sql`).
- `src/main/resources/db/migration/V2__add_item_description.sql`: adds the column `menu_items.description`; `MenuItem` has a `description` field.
- `src/main/resources/db/sample-data/V1_1__sample_data.sql`: sample data, loaded only in the `dev` profile (and in tests).
- `compose.yaml`: removed the `db/` folder and the init script; delete the `db/` folder.
- Test: `TestcontainersConfiguration` no longer uses an init script; added `FlywayMigrationTest`.

## Run

```bash
docker compose up -d
mvn test                      # 10 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
docker compose exec -T postgres psql -U order_api -d order_api -c 'select version, script, success from flyway_schema_history'
```

If you still have a PostgreSQL volume from episode 8 (tables exist but there is no Flyway history), Flyway reports `Found non-empty schema(s) "public" but no schema history table`. Run once with `--spring.flyway.baseline-on-migrate=true` to treat the existing database as version 1, or on a dev machine run `docker compose down -v` to start again from an empty database.
