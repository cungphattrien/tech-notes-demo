# Episode 14: Entity relationships in JPA, @OneToMany, lazy and eager

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 13 (`../13-error-handling/`, Spring Boot 4.1.2, Hibernate 7.4.13). The Mộc shop data is sample data.

## Changes from episode 13

- `V3__order_lines_have_id.sql`: `order_lines` gets an `id` column as its primary key and keeps `UNIQUE (order_id, menu_item_id)`.
- `OrderLine` goes from an `@Embeddable record` to an `@Entity` with `@ManyToOne(fetch = LAZY)` to `Order` and `MenuItem`.
- `Order.lines`: `@OneToMany(mappedBy = "order", cascade = ALL, orphanRemoval = true)`; added `addItem`, `changeQuantity`, `deleteLine`.
- `OrderService`: converts the entity to a DTO inside `@Transactional(readOnly = true)`; the controller only receives DTOs.
- `PATCH /orders/{orderId}/lines/{lineId}` and `DELETE /orders/{orderId}/lines/{lineId}`.
- `DtoMapper` gets the item name through `menuItem.name`; removed `OrderMapper`.
- `application.yml`: `spring.jpa.open-in-view: false`.
- Test: `OrderLineTest`, updated `DtoMapperTest`, `FlywayMigrationTest`.

## Run

```bash
docker compose up -d
mvn test        # 29 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```

If the PostgreSQL volume is left from the previous episode, Flyway also runs V3. To start again from the beginning: `docker compose down -v`.
