package vn.moc.orderapi;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

// On every test run: start a fresh PostgreSQL 17 in Docker, load the two files in db/ as compose.yaml does,
// and @ServiceConnection hands the container's url, username and password to the application.
@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer("postgres:17")
                .withCopyFileToContainer(MountableFile.forHostPath("db/"), "/docker-entrypoint-initdb.d/");
    }
}
