// Task 3: Thread-Safe Telemetry Hub
// Step 2: count all readings with one thread.
import java.io.IOException;
import java.nio.file.*;

public class OneThreadCounter {
    public static void main(String[] args) throws IOException {
        int total = 0;
        for (int i = 1; i <= 6; i++) {
            Path file = Path.of("data", "2026-11-21", "gw-" + i + ".csv");
            for (String line : Files.readAllLines(file)) {
                // skip the header line and empty lines
                if (line.isBlank() || line.startsWith("cooler_id")) continue;
                total++;
            }
        }
        System.out.println("Total readings (one thread): " + total);
    }
}
