package vn.moc.orderapi;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

// Enabled only with the "pretty-json" profile. We declare our own JsonMapper, so Spring Boot's auto-configuration backs off.
@Configuration
@Profile("pretty-json")
public class PrettyJsonConfig {

    @Bean
    public JsonMapper jsonMapper() {
        return JsonMapper.builder()
                .enable(SerializationFeature.INDENT_OUTPUT)
                .build();
    }
}
