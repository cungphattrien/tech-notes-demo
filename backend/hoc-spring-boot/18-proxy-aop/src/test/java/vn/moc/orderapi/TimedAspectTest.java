package vn.moc.orderapi;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import vn.moc.orderapi.measure.Timed;
import vn.moc.orderapi.measure.TimedAspect;

// TimedAspect warns only for a method with @Timed that runs longer than the threshold.
@ExtendWith(OutputCaptureExtension.class)
class TimedAspectTest {

    static class SlowTask {

        @Timed
        public void slow() throws InterruptedException {
            Thread.sleep(80);
        }

        @Timed
        public void fast() {
        }

        public void notAnnotated() throws InterruptedException {
            Thread.sleep(80);
        }
    }

    @Configuration
    @EnableAspectJAutoProxy
    static class Config {

        @Bean
        TimedAspect timedAspect() {
            return new TimedAspect(50);       // a 50 ms threshold keeps the test fast
        }

        @Bean
        SlowTask slowTask() {
            return new SlowTask();
        }
    }

    @Test
    void warnsOnlyForAnnotatedAndSlowMethods(CapturedOutput output) {
        new ApplicationContextRunner().withUserConfiguration(Config.class).run(context -> {
            SlowTask task = context.getBean(SlowTask.class);
            task.slow();
            task.fast();
            task.notAnnotated();
        });

        assertThat(output).contains("SlowTask.slow took");
        assertThat(output).doesNotContain("SlowTask.fast took").doesNotContain("notAnnotated");
    }
}
