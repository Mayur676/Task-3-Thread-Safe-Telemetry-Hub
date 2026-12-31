// Task 3: Thread-Safe Telemetry Hub
// Steps 3 and 4: six threads share one normal int. This version is WRONG on purpose.
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

public class SixThreadsUnsafe {
    static int total = 0; // shared by all threads, not protected

    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(6);
        CountDownLatch allReady = new CountDownLatch(6);
        List<Future<?>> tasks = new ArrayList<>();

        for (int i = 1; i <= 6; i++) {
            Path file = Path.of("data", "2026-11-21", "gw-" + i + ".csv");
            tasks.add(pool.submit(() -> {
                List<String> lines = Files.readAllLines(file);
                allReady.countDown();
                allReady.await(); // all threads start counting together
                for (String line : lines) {
                    if (line.isBlank() || line.startsWith("cooler_id")) continue;
                    // This is total++ written as its three real steps.
                    int old = total;     // 1. read
                    Thread.yield();      // let another thread run now, so the bug shows up
                    total = old + 1;     // 2. add and 3. write (may overwrite others)
                }
                return null;
            }));
        }

        for (Future<?> task : tasks) task.get(); // wait, and show any error
        pool.shutdown();
        System.out.println("Total readings (six threads, int): " + total);
    }
}
