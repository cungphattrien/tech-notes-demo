# Episode 6: Spring MVC, how DispatcherServlet handles a request

Series: Learn Spring Boot: build an order API from scratch. Posts: see the Tech Notes blog, series `hoc-spring-boot`.

Continues the `order-api` of episode 5 (`../05-auto-configuration/`, Spring Boot 4.1.2, Java 25). The Mộc shop data is sample data, see `../../DOMAIN.md`.

## Changes from episode 5

- `TimingFilter`: a Servlet filter in front of DispatcherServlet that prints when a request comes in and goes out, with the time.
- `RequestLogInterceptor` and `WebConfig`: a `HandlerInterceptor` inside Spring MVC, registered for `/menu/**` and `/discount`.
- `PathController`: `GET /path` returns the call stack from Tomcat to the controller.
- `src/test/.../MenuControllerTest.java`: MockMvc tests for the statuses 200, 404, 400 and 406.

The filter and interceptor print with `System.out.println` to be easy to see; proper logging is the topic of the next lesson.

## Requirements

JDK 17 or later (tried with Eclipse Temurin 25.0.5), Maven 3.9 or later or `./mvnw` (tried with Maven 3.10.1).

## Run

```bash
mvn test                      # 5 tests: 4 in MenuControllerTest, 1 contextLoads
mvn package
java -Dstdout.encoding=UTF-8 -jar target/order-api-0.0.1-SNAPSHOT.jar --logging.level.org.springframework.web=DEBUG

curl -i localhost:8080/menu/3                              # 200
curl -i localhost:8080/menu/99                             # 404, the controller returns notFound
curl -i localhost:8080/menu/abc                            # 400, "abc" cannot be converted to long
curl -i localhost:8080/does-not-exist                      # 404, no handler at all
curl -i -H "Accept: application/xml" localhost:8080/menu/3 # 406, no converter for XML
curl localhost:8080/path                                   # the call stack
```
