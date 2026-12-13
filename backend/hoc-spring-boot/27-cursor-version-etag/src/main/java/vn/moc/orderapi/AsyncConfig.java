package vn.moc.orderapi;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

// Turn on @Async: a method with @Async runs on another thread (the "task-" thread pool that Spring Boot creates),
// the caller does not wait. It works through a proxy, like @Transactional: calling from the same class is not async.
@Configuration
@EnableAsync
public class AsyncConfig {
}
