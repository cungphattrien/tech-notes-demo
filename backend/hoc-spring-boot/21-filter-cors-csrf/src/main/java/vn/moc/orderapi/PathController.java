package vn.moc.orderapi;

import java.util.Arrays;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Returns the call stack at the moment the request reached the controller: who called whom, from Tomcat down to here.
@RestController
public class PathController {

    @GetMapping("/path")
    public List<String> path() {
        return Arrays.stream(Thread.currentThread().getStackTrace())
                .map(f -> shortName(f.getClassName()) + "." + f.getMethodName())
                .filter(s -> !s.startsWith("Thread.") && !s.contains("$$"))
                .toList()
                .reversed(); // reverse it: the first call comes out on top
    }

    // "org.apache.catalina.core.StandardWrapperValve" -> "StandardWrapperValve"
    private static String shortName(String fullName) {
        return fullName.substring(fullName.lastIndexOf('.') + 1);
    }
}
