# Episode 12: Lombok and MapStruct, less repetitive code when converting an entity to a DTO

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 11 (`../11-dto-validation/`, Spring Boot 4.1.2, Java 25). The Mộc shop data is sample data.

## Changes from episode 11

- `pom.xml`: Lombok 1.18.48 (managed by Spring Boot), MapStruct 1.6.3, and `maven-compiler-plugin` declares `annotationProcessorPaths` (Lombok, `lombok-mapstruct-binding` 0.2.0, `mapstruct-processor`). From JDK 23, without this part Lombok and MapStruct do not run.
- `MenuItem`, `Order`: `@Getter`, `@NoArgsConstructor(access = PROTECTED)` replace the hand-written getters and empty constructor; `Order.lines` has `@Getter(AccessLevel.NONE)` and keeps a `getLines()` that returns a read-only view.
- `dto/DtoMapper.java`: interface MapStruct, `unmappedTargetPolicy = ERROR`; sinh `DtoMapperImpl` trong `target/generated-sources/annotations`.
- `dto/OrderMapper.java`: only the item-name lookup for the whole page remains, field mapping is left to `DtoMapper`.
- `MenuItemResponse`: removed the `from` method.
- `practice/TryLombokData.java`: why `@Data` is not used for an entity.
- Test: `dto/DtoMapperTest` (a plain unit test).

## Run

```bash
docker compose up -d
mvn test        # 18 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
java -Dstdout.encoding=UTF-8 -Dloader.main=vn.moc.orderapi.practice.TryLombokData -cp target/order-api-0.0.1-SNAPSHOT.jar org.springframework.boot.loader.launch.PropertiesLauncher
```
