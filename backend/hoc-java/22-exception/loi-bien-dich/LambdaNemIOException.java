import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Cố ý không biên dịch được: Files.readAllLines ném IOException (checked), mà Function của map() không khai báo throws.
public class LambdaNemIOException {
    public static void main(String[] args) throws Exception {
        List<Path> cacCa = List.of(Path.of("ca-sang.txt"), Path.of("ca-chieu.txt"));
        List<List<String>> dong = cacCa.stream()
                .map(file -> Files.readAllLines(file))
                .toList();
        System.out.println(dong.size());
    }
}
