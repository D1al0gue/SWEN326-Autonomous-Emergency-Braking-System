package simulator;

import logging.Logging;
import simulator.sensors.LidarSensorData;
import simulator.sensors.WheelSensorData;
import sensor_validator.SensorValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Simulates an Autonomous Emergency Braking System (AEBS) by generating
 * synthetic wheel and lidar sensor data, and validating them in scheduled tasks.
 */
public class AEBSSimulator {
    // Number of simulation runs to perform
    private static final int TOTAL_RUNS = 3;
    // Number of wheel sensors per car
    private static final int WHEELS_PER_CAR = 4;
    // Number of lidar sensors per car
    private static final int LIDAR_SENSORS_PER_CAR = 3;
    // Validator instance to check sensor data
    private static final SensorValidator validator = new SensorValidator();

    /**
     * Main entry point for the AEBS simulator.
     * Generates sensor data, prints it, and schedules tasks to validate data.
     */
    public static void main(String[] args) {
        // Generate synthetic wheel and lidar sensor data for all runs
        List<Pair<List<WheelSensorData>, Boolean>> wheelData = generateWheelSpeedData();
        List<List<LidarSensorData>> lidarData = generateLidarData();

        // Print generated sensor data to logs
        printWheelData(wheelData);
        printLidarData(lidarData);

        // Scheduler for periodic sensor validation tasks
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
        // Latch to wait for all runs to finish
        CountDownLatch latch = new CountDownLatch(TOTAL_RUNS);
        // Tracks the current simulation run
        AtomicInteger currentRun = new AtomicInteger(0);

        // Schedule wheel speed validation every 10ms
        scheduler.scheduleAtFixedRate(() -> {
            int run = currentRun.get();
            if (run < TOTAL_RUNS) {
                Pair<List<WheelSensorData>, Boolean> pair = wheelData.get(run);
                validator.setWet(pair.getRight()); // Set wet/dry road flag
                validator.validateWheel(pair.getLeft()); // Validate wheel data
            }
        }, 0, 10, TimeUnit.MILLISECONDS);

        // Schedule lidar validation every 100ms and increment run counter
        scheduler.scheduleAtFixedRate(() -> {
            int run = currentRun.getAndIncrement();
            if (run < TOTAL_RUNS) {
                validator.validateLidar(lidarData.get(run)); // Validate lidar data
                latch.countDown(); // Mark this run as finished

                // If last run, shut down the scheduler
                if (run + 1 >= TOTAL_RUNS) {
                    scheduler.shutdown();
                }
            }
        }, 0, 100, TimeUnit.MILLISECONDS);

        // Wait for all scheduled runs to complete
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Prints the generated wheel sensor data to logs.
     *
     * @param wheelData List of pairs containing wheel sensor data and wet/dry flag
     */
    private static void printWheelData(List<Pair<List<WheelSensorData>, Boolean>> wheelData) {
        Logging.info("Wheel Speed Sensor Data:");
        for (int i = 0; i < wheelData.size(); i++) {
            Logging.info("Run #" + (i + 1));
            List<WheelSensorData> sensors = wheelData.get(i).getLeft();
            for (int j = 0; j < sensors.size(); j++) {
                Logging.info("  Wheel Sensor #" + (j + 1) + ": " + sensors.get(j) + " (Dry: " + wheelData.get(i).getRight() + ")");
            }
        }
    }

    /**
     * Prints the generated lidar sensor data to logs.
     *
     * @param lidarData List of lists containing lidar sensor data for each run
     */
    private static void printLidarData(List<List<LidarSensorData>> lidarData) {
        Logging.info("Lidar Sensor Data:");
        for (int i = 0; i < lidarData.size(); i++) {
            Logging.info("Run #" + (i + 1));
            List<LidarSensorData> sensors = lidarData.get(i);
            for (int j = 0; j < sensors.size(); j++) {
                Logging.info("  Lidar Sensor #" + (j + 1) + ": " + sensors.get(j));
            }
        }
    }

    /**
     * Generates random wheel speed sensor data for each simulation run.
     * Each run has a base RPM, with small random variations per wheel.
     * Also randomly assigns a wet/dry road flag.
     *
     * @return List of pairs: (list of wheel sensor data, wet/dry flag)
     */
    private static List<Pair<List<WheelSensorData>, Boolean>> generateWheelSpeedData() {
        List<Pair<List<WheelSensorData>, Boolean>> data = new ArrayList<>(TOTAL_RUNS);
        for (int i = 0; i < TOTAL_RUNS; i++) {
            int baseRpm = ThreadLocalRandom.current().nextInt(1200, 1401);
            List<WheelSensorData> sensors = new ArrayList<>(WHEELS_PER_CAR);
            for (int j = 0; j < WHEELS_PER_CAR; j++) {
                int rpm = baseRpm + ThreadLocalRandom.current().nextInt(-5, 6);
                sensors.add(new WheelSensorData(rpm));
            }
            boolean randomFlag = ThreadLocalRandom.current().nextBoolean(); // 50% chance wet/dry
            data.add(Pair.of(sensors, randomFlag));
        }
        return data;
    }

    /**
     * Generates random lidar sensor data for each simulation run.
     * Calculates a plausible stopping distance based on random speed and deceleration.
     *
     * @return List of lists: each inner list contains lidar sensor data for one run
     */
    private static List<List<LidarSensorData>> generateLidarData() {
        List<List<LidarSensorData>> data = new ArrayList<>(TOTAL_RUNS);

        // Physics constants for stopping distance calculation
        double minSpeed = 25.0; // m/s (~90 km/h)
        double maxSpeed = 40.0; // m/s (~145 km/h)
        double deceleration = 6.0; // m/s^2

        for (int i = 0; i < TOTAL_RUNS; i++) {
            double speedMps = ThreadLocalRandom.current().nextDouble(minSpeed, maxSpeed);
            double stoppingDistance = (speedMps * speedMps) / (2 * deceleration);

            double minDist = Math.max(1, stoppingDistance - 10);
            double maxDist = stoppingDistance + 10;
            int distance = (int) ThreadLocalRandom.current().nextDouble(minDist, maxDist);

            int objectSpeedKmh = ThreadLocalRandom.current().nextInt(-30, 31);

            List<LidarSensorData> sensors = new ArrayList<>(LIDAR_SENSORS_PER_CAR);
            for (int j = 0; j < LIDAR_SENSORS_PER_CAR; j++) {
                sensors.add(new LidarSensorData(distance, objectSpeedKmh));
            }
            data.add(sensors);
        }
        return data;
    }

    /**
     * Simple generic Pair class for holding two related objects.
     */
    static class Pair<Left, Right> {
        private final Left left;
        private final Right right;

        public static <Left, Right> Pair<Left, Right> of(Left left, Right right) {
            return new Pair<>(left, right);
        }

        private Pair(Left left, Right right) {
            this.left = left;
            this.right = right;
        }

        public Left getLeft() {
            return this.left;
        }

        public Right getRight() {
            return this.right;
        }
    }
}