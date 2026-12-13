package vn.moc.orderapi;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.postgresql.PostgreSQLContainer;

// On every test run: start an empty PostgreSQL 17 in Docker; Flyway builds the tables when the test application starts.
// @ServiceConnection hands the container's url, username and password to the application.
@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer("postgres:17");
    }

    // The test needs sample data (item 3 is Trà đào, Mai has order 3...), like the dev profile.
    @Bean
    DynamicPropertyRegistrar flywayHasSampleData() {
        return registry -> registry.add("spring.flyway.locations",
                () -> "classpath:db/migration,classpath:db/sample-data");
    }
}
