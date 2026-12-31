// Task 3: Thread-Safe Telemetry Hub
// Step 5: repaired with AtomicInteger and ConcurrentHashMap.
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class SixThreadsSafe {
    public static void main(String[] args) throws Exception {
        AtomicInteger total = new AtomicInteger();
        ConcurrentHashMap<String, Integer> perCooler = new ConcurrentHashMap<>();

        ExecutorService pool = Executors.newFixedThreadPool(6);
        CountDownLatch allReady = new CountDownLatch(6);
        List<Future<?>> tasks = new ArrayList<>();

        for (int i = 1; i <= 6; i++) {
            Path file = Path.of("data", "2026-11-21", "gw-" + i + ".csv");
            tasks.add(pool.submit(() -> {
                List<String> lines = Files.readAllLines(file);
                allReady.countDown();
                allReady.await();
                for (String line : lines) {
                    if (line.isBlank() || line.startsWith("cooler_id")) continue;
                    total.incrementAndGet();

                    String name = line.split(",", -1)[0].trim();
                    // damaged lines are kept in one group so the totals still match
                    if (!name.matches("BMC-\\d{2}")) name = "DAMAGED";
                    perCooler.merge(name, 1, Integer::sum); // atomic update
                }
                return null;
            }));
        }

        for (Future<?> task : tasks) task.get();
        pool.shutdown();

        new TreeMap<>(perCooler).forEach((name, count) -> System.out.println(name + " : " + count));
        int sum = perCooler.values().stream().mapToInt(Integer::intValue).sum();
        System.out.println("Sum of all coolers: " + sum);
        System.out.println("Total readings (six threads, AtomicInteger): " + total.get());
    }
}
