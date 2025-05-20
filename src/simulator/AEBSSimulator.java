package simulator;

import simulator.sensors.LidarSensorData;
import simulator.sensors.WheelSensorData;
import sensor_validator.SensorValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class AEBSSimulator {
    private static final int runs = 3;


    private static final SensorValidator validator = new SensorValidator();

    public static void main(String[] args) throws InterruptedException {
        final CountDownLatch latch = new CountDownLatch(3 * runs);

        // Generate Wheel & Lidar Data within params
        List<List<WheelSensorData>> wheelData = generateWheelSpeedData();
        List<List<LidarSensorData>> lidarData = generateLidarData();

        // Print Wheel Speed Data
        System.out.println("Wheel Speed Sensor Data:");
        for (int i = 0; i < wheelData.size(); i++) {
            System.out.printf("Run #%d:%n", i + 1);
            List<WheelSensorData> sensors = wheelData.get(i);
            for (int j = 0; j < sensors.size(); j++) {
                System.out.printf("  Wheel Sensor #%d: %s%n", j + 1, sensors.get(j));
            }
        }

        // Print Lidar Data
        System.out.println("Lidar Sensor Data:");
        for (int i = 0; i < lidarData.size(); i++) {
            System.out.printf("Run #%d:%n", i + 1);
            List<LidarSensorData> sensors = lidarData.get(i);
            for (int j = 0; j < sensors.size(); j++) {
                System.out.printf("  Lidar Sensor #%d: %s%n", j + 1, sensors.get(j));
            }
        }

        // Separate schedulers for each sensor type
        ScheduledExecutorService radarScheduler = Executors.newScheduledThreadPool(1);
        ScheduledExecutorService cameraScheduler = Executors.newScheduledThreadPool(1);
        ScheduledExecutorService wheelScheduler = Executors.newScheduledThreadPool(1);

        ExecutorService processorPool = Executors.newFixedThreadPool(3);

        // Radar & Lidar (100ms)
        scheduleSensorTask(
                radarScheduler,
                processorPool,
                "Radar/Lidar",
                100,
                latch,
                lidarData,
                validator::validateLidar
        );

        //TODO: Camera Systems (50ms)
        // METHOD CALL: scheduleSensorTask(cameraScheduler, processorPool, "Camera", 50, latch, cameraData, validator::validateCamera);

        // Wheel Speed (10ms)
        scheduleSensorTask(
                wheelScheduler,
                processorPool,
                "Wheel Speed",
                10,
                latch,
                wheelData,
                validator::validateWheel
        );

        latch.await();

        // Shutdown
        shutdownExecutor(radarScheduler, "Radar Scheduler");
        shutdownExecutor(cameraScheduler, "Camera Scheduler");
        shutdownExecutor(wheelScheduler, "Wheel Scheduler");
        processorPool.shutdown();

        System.out.println("All sensor simulations complete.");
    }

    // Generate wheel speed data
    private static List<List<WheelSensorData>> generateWheelSpeedData() {
        int wheelsPerCar = 4;
        List<List<WheelSensorData>> data = new ArrayList<>(runs);
        for (int i = 0; i < runs; i++) {
            List<WheelSensorData> sensors = new ArrayList<>(wheelsPerCar);
            for (int j = 0; j < wheelsPerCar; j++) {
                int rpm = ThreadLocalRandom.current().nextInt(1000, 3001);
                sensors.add(new WheelSensorData(rpm));
            }
            data.add(sensors);
        }
        return data;
    }

    // Generate lidar data
    private static List<List<LidarSensorData>> generateLidarData() {
        List<List<LidarSensorData>> data = new ArrayList<>(runs);
        for (int i = 0; i < runs; i++) {
            List<LidarSensorData> sensors = new ArrayList<>(3);
            for (int j = 0; j < 3; j++) {
                int distance = ThreadLocalRandom.current().nextInt(100, 2001);
                int speed = ThreadLocalRandom.current().nextInt(-30, 31);
                sensors.add(new LidarSensorData(distance, speed));
            }
            data.add(sensors);
        }
        return data;
    }

    /**
     * Schedules periodic sensor data processing and validation tasks.
     * <p>
     * Method sets up a scheduled task that, at a fixed rate, retrieves sensor data for the current run,
     * validates it using the provided validator, and submits the processing to a thread pool.
     * Method is generic and can be used for any type of sensor data.
     * </p>
     *
     * @param scheduler    the {@link ScheduledExecutorService} used to schedule the periodic task
     * @param processorPool the {@link ExecutorService} used to process validation in parallel
     * @param sensorName   a {@link String} representing the name of the sensor type (for logging)
     * @param periodMs     the period in milliseconds between consecutive executions
     * @param latch        a {@link CountDownLatch} to signal completion of each run
     * @param sensorData   a {@link List} of {@link List}s, where each inner list contains sensor data for a run
     * @param validator    a {@link Consumer} that accepts a list of sensor data and performs validation
     * @param <T>          the type of sensor data being processed (e.g., WheelSensorData, LidarSensorData)
     */
    private static <T> void scheduleSensorTask(ScheduledExecutorService scheduler, ExecutorService processorPool, String sensorName, int periodMs, CountDownLatch latch, List<List<T>> sensorData, Consumer<List<T>> validator) {
        AtomicInteger counter = new AtomicInteger(0);

        scheduler.scheduleAtFixedRate(() -> {
            int currentCount = counter.getAndIncrement();
            if (currentCount >= runs) return;

            long startTime = System.nanoTime();
            processorPool.execute(() -> {
                // Grab data for this run
                List<T> currentData = sensorData.get(currentCount);

                // Validate the data
                validator.accept(currentData);

                long duration = (System.nanoTime() - startTime) / 1_000_000;
                System.out.printf("%s run #%d processed in %d ms%n", sensorName, currentCount + 1, duration);
                latch.countDown();
            });
        }, 0, periodMs, TimeUnit.MILLISECONDS);
    }

    private static void shutdownExecutor(ExecutorService executor, String name) {
        try {
            executor.shutdown();
            if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                executor.shutdownNow();
                System.out.println("Shutting down sensor " + name + ".");
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
