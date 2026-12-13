# Episode 18: Spring from the inside, proxies, AOP and the bean lifecycle

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 17 (`../17-transactional/`, Spring Boot 4.1.2, Spring Framework 7.0.10). The Mộc shop data is sample data; the payment gateway is simulated.

## Changes from episode 17

- `pom.xml`: added `spring-boot-starter-aspectj` (Spring Boot 3 called it `spring-boot-starter-aop`).
- `measure/Timed` (annotation) and `measure/TimedAspect` (`@Around`, `@Order(HIGHEST_PRECEDENCE)`: sits outside the transaction, writes WARN when slower than `moc.timed.threshold-ms`, default 500).
- `OrderService.placeOrder`, `replaceLines`, `cancelOrder` have `@Timed`.
- `FakePaymentGateway`: added `moc.payment.delay-ms` to simulate a slow gateway.
- Test: `ProxyTest` (which beans are CGLIB proxies, JDK proxies or not proxies), `BeanLifecycleTest` (order of the constructor, BeanPostProcessor, @PostConstruct, proxy, @PreDestroy; a `final` method runs on the proxy so the field is null), `TimedAspectTest`.

There is no new migration.

## Run

```bash
docker compose up -d
mvn test        # 51 test
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev --moc.payment.delay-ms=700
curl -X POST localhost:8081/orders/2/cancel -H "Content-Type: application/json" --data-binary @cancel-order.json
# log: WARN ... TimedAspect : Slow: OrderService.cancelOrder took ... ms (threshold 500 ms)
```
