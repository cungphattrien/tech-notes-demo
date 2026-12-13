package vn.moc.orderapi.schedule;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

// Turn on scheduled jobs (@Scheduled). Can be turned off with moc.schedule.enabled=false: integration tests turn it off so no
// background job runs by itself midway and changes the data the test is checking (a test calls the job's method directly when needed).
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "moc.schedule.enabled", havingValue = "true", matchIfMissing = true)
public class ScheduleConfig {
}
