package vn.moc.orderapi;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;

// The parent class of EVERY integration test. Spring reuses a built context only when the test configuration is exactly the same
// (same configuration class, same properties, same @AutoConfigureMockMvc, same @MockitoBean...). Every small difference
// is a new context, with a new PostgreSQL container. Gather the configuration here: the whole suite builds only once.
// Do not add your own properties, @MockitoBean or @Import in a subclass: that splits off yet another context.
@SpringBootTest(properties = {
        // Count SQL statements (SqlCountTest, FindOrdersTest, PersistenceContextTest). Turned on for every test so contexts are not split.
        "spring.jpa.properties.hibernate.generate_statistics=true",
        // ...but turn off the Hibernate statistics log line printed after every session, or the test log would be several times longer.
        "logging.level.org.hibernate.engine.internal.StatisticalLoggingSessionEventListener=OFF"})
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, ExperimentBean.class})
public abstract class IntegrationTestBase {
}
