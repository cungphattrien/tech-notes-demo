import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Deliberately does not compile: Files.readAllLines throws IOException (checked), but the Function of map() does not declare throws.
public class LambdaThrowsIOException {
    public static void main(String[] args) throws Exception {
        List<Path> shifts = List.of(Path.of("morning-shift.txt"), Path.of("afternoon-shift.txt"));
        List<List<String>> line = shifts.stream()
                .map(file -> Files.readAllLines(file))
                .toList();
        System.out.println(line.size());
    }
}
