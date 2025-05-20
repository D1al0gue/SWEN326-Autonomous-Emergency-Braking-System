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
            int baseRpm = ThreadLocalRandom.current().nextInt(1200, 1401); // high speed
            List<WheelSensorData> sensors = new ArrayList<>(wheelsPerCar);
            for (int j = 0; j < wheelsPerCar; j++) {
                int rpm = baseRpm + ThreadLocalRandom.current().nextInt(-5, 6); // small variation
                sensors.add(new WheelSensorData(rpm));
            }
            data.add(sensors);
        }
        return data;
    }

    private static List<List<LidarSensorData>> generateLidarData() {
        int lidarSensorsPerCar = 3;
        List<List<LidarSensorData>> data = new ArrayList<>(runs);

        // Physics constants (for plausible stopping distance)
        double minSpeed = 25.0; // m/s (~90 km/h)
        double maxSpeed = 40.0; // m/s (~145 km/h)
        double deceleration = 6.0; // m/s^2

        for (int i = 0; i < runs; i++) {
            // Generate a plausible car speed for this run
            double speedMps = ThreadLocalRandom.current().nextDouble(minSpeed, maxSpeed);
            double stoppingDistance = (speedMps * speedMps) / (2 * deceleration);

            // Generate a lidar distance close to the stopping distance (-10m to +10m)
            double minDist = Math.max(1, stoppingDistance - 10);
            double maxDist = stoppingDistance + 10;
            int distance = (int) ThreadLocalRandom.current().nextDouble(minDist, maxDist);

            // Generate a plausible object speed in km/h (-30 to +30 km/h)
            int objectSpeedKmh = ThreadLocalRandom.current().nextInt(-30, 31);

            List<LidarSensorData> sensors = new ArrayList<>(lidarSensorsPerCar);
            for (int j = 0; j < lidarSensorsPerCar; j++) {
                sensors.add(new LidarSensorData(distance, objectSpeedKmh));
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
                if (sensorName.equals("Radar/Lidar")) System.out.printf("%s run #%d processed in %d ms%n", sensorName, currentCount + 1, duration);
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
