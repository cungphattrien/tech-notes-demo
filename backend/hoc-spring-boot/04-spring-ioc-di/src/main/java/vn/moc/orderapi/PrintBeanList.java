package vn.moc.orderapi;

import java.util.Arrays;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

// For learning only: once started, print the beans in the vn.moc package that Spring is holding.
@Component
public class PrintBeanList implements ApplicationRunner {

    private final ApplicationContext context;

    public PrintBeanList(ApplicationContext context) {
        this.context = context;
    }

    @Override
    public void run(ApplicationArguments args) {
        System.out.println("=== vn.moc beans that Spring is holding ===");
        Arrays.stream(context.getBeanDefinitionNames())
                .filter(name -> context.getType(name) != null
                        && context.getType(name).getName().startsWith("vn.moc"))
                .sorted()
                .forEach(name -> System.out.println(name + " -> " + context.getType(name).getSimpleName()));
    }
}
