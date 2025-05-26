import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class AEBSSimulator {
    public static void main(String[] args) throws InterruptedException {
        int runs = 10; // Number of input data points to feed
        int periodMs = 100; // Interval between inputs in milliseconds

        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        ExecutorService processorPool = Executors.newFixedThreadPool(2); // For processing input calculations
        CountDownLatch latch = new CountDownLatch(runs);
        AtomicInteger inputCounter = new AtomicInteger(0);

        Runnable inputFeeder = () -> {
            int inputId = inputCounter.incrementAndGet();
            if (inputId > runs) return;

            // Start time
            long startTime = System.nanoTime();

            processorPool.submit(() -> {
                // TODO: Add main checking / AEBS testing logic from other classes here

                long endTime = System.nanoTime();
                long durationMs = (endTime - startTime) / 1_000_000;
                System.out.println("Input #" + inputId + " processed in " + durationMs + " ms");
                latch.countDown();
            });
        };

        // Schedule periodic input feeding
        scheduler.scheduleAtFixedRate(inputFeeder, 0, periodMs, TimeUnit.MILLISECONDS);

        // Wait for all inputs to be processed
        latch.await();

        // Shutdown executors
        scheduler.shutdown();
        processorPool.shutdown();
        System.out.println("Simulation complete.");
    }
}
