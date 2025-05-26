package simulator;

import simulator.sensors.LidarSensorData;
import simulator.sensors.WheelSensorData;
import sensor_validator.SensorValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class AEBSSimulator {
    private static final int TOTAL_RUNS = 3;
    private static final int WHEELS_PER_CAR = 4;
    private static final int LIDAR_SENSORS_PER_CAR = 3;

    private static final SensorValidator validator = new SensorValidator();

    public static void main(String[] args) {
        // Generate sensor data
        List<Pair<List<WheelSensorData>, Boolean>> wheelData = generateWheelSpeedData();
        List<List<LidarSensorData>> lidarData = generateLidarData();

        // Print sensor data
        printWheelData(wheelData);
        printLidarData(lidarData);

        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
        CountDownLatch latch = new CountDownLatch(TOTAL_RUNS);
        AtomicInteger currentRun = new AtomicInteger(0);

        // Wheel speed task: every 10 ms
        scheduler.scheduleAtFixedRate(() -> {
            int run = currentRun.get();
            if (run < TOTAL_RUNS) {
                Pair<List<WheelSensorData>, Boolean> pair = wheelData.get(run);
                validator.setWet(pair.getRight());
                validator.validateWheel(pair.getLeft());
            }
        }, 0, 10, TimeUnit.MILLISECONDS);

        // Lidar task: every 100 ms, increments run counter
        scheduler.scheduleAtFixedRate(() -> {
            int run = currentRun.getAndIncrement();
            if (run < TOTAL_RUNS) {
                validator.validateLidar(lidarData.get(run));
                latch.countDown();
            }
            if (run + 1 >= TOTAL_RUNS) {
                scheduler.shutdown();
            }
        }, 0, 100, TimeUnit.MILLISECONDS);

        // Wait for all runs to finish
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void printWheelData(List<Pair<List<WheelSensorData>, Boolean>> wheelData) {
        System.out.println("Wheel Speed Sensor Data:");
        for (int i = 0; i < wheelData.size(); i++) {
            System.out.printf("Run #%d:%n", i + 1);
            List<WheelSensorData> sensors = wheelData.get(i).getLeft();
            for (int j = 0; j < sensors.size(); j++) {
                System.out.printf("  Wheel Sensor #%d: %s%n", j + 1, sensors.get(j) + " (Dry: " + wheelData.get(i).getRight() + ")");
            }
        }
    }

    private static void printLidarData(List<List<LidarSensorData>> lidarData) {
        System.out.println("Lidar Sensor Data:");
        for (int i = 0; i < lidarData.size(); i++) {
            System.out.printf("Run #%d:%n", i + 1);
            List<LidarSensorData> sensors = lidarData.get(i);
            for (int j = 0; j < sensors.size(); j++) {
                System.out.printf("  Lidar Sensor #%d: %s%n", j + 1, sensors.get(j));
            }
        }
    }

    // Generate wheel speed data
    private static List<Pair<List<WheelSensorData>, Boolean>> generateWheelSpeedData() {
        List<Pair<List<WheelSensorData>, Boolean>> data = new ArrayList<>(TOTAL_RUNS);
        for (int i = 0; i < TOTAL_RUNS; i++) {
            int baseRpm = ThreadLocalRandom.current().nextInt(1200, 1401);
            List<WheelSensorData> sensors = new ArrayList<>(WHEELS_PER_CAR);
            for (int j = 0; j < WHEELS_PER_CAR; j++) {
                int rpm = baseRpm + ThreadLocalRandom.current().nextInt(-5, 6);
                sensors.add(new WheelSensorData(rpm));
            }
            boolean randomFlag = ThreadLocalRandom.current().nextBoolean(); // 50% chance
            data.add(Pair.of(sensors, randomFlag));
        }
        return data;
    }

    // Generate lidar sensor data
    private static List<List<LidarSensorData>> generateLidarData() {
        List<List<LidarSensorData>> data = new ArrayList<>(TOTAL_RUNS);

        // Physics constants (for stopping distance)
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
}

class Pair<Left, Right> {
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
