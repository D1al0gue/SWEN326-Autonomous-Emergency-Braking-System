package Simulator;

import Simulator.sensors.LidarSensorData;
import Simulator.sensors.WheelSensorData;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class AEBSSimulator {
    private static final int runs = 3;
    public static void main(String[] args) throws InterruptedException {
        final CountDownLatch latch = new CountDownLatch(3 * runs);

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

        // Create separate schedulers for each sensor type
        ScheduledExecutorService radarScheduler = Executors.newScheduledThreadPool(1);
        ScheduledExecutorService cameraScheduler = Executors.newScheduledThreadPool(1);
        ScheduledExecutorService wheelScheduler = Executors.newScheduledThreadPool(1);

        ExecutorService processorPool = Executors.newFixedThreadPool(3);

        // Radar & Lidar (100ms)
        scheduleSensorTask(radarScheduler, processorPool, "Radar/Lidar", 100, latch);

        // Camera Systems (50ms)
        scheduleSensorTask(cameraScheduler, processorPool, "Camera", 50, latch);

        // Wheel Speed (10ms)
        scheduleSensorTask(wheelScheduler, processorPool, "Wheel Speed", 10, latch);

        latch.await();

        // Graceful shutdown
        shutdownExecutor(radarScheduler, "Radar Scheduler");
        shutdownExecutor(cameraScheduler, "Camera Scheduler");
        shutdownExecutor(wheelScheduler, "Wheel Scheduler");
        processorPool.shutdown();

        System.out.println("All sensor simulations complete.");
    }

    // Generate wheel speed data
    private static List<List<WheelSensorData>> generateWheelSpeedData() {
        int wheelsPerCar = 4; // or any number of wheel sensors you want per run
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

    private static void scheduleSensorTask(ScheduledExecutorService scheduler, ExecutorService processorPool, String sensorName, int periodMs, CountDownLatch latch) {
        AtomicInteger counter = new AtomicInteger(0);

        scheduler.scheduleAtFixedRate(() -> {
            int currentCount = counter.incrementAndGet();
            if(currentCount > runs) return;

            long startTime = System.nanoTime();
            processorPool.execute(() -> {
                // Simulate processing
                long duration = (System.nanoTime() - startTime)/1_000_000;
                System.out.printf("%s run #%d processed in %d ms%n",
                                sensorName, currentCount, duration);
                latch.countDown();
            });
        }, 0, periodMs, TimeUnit.MILLISECONDS);
    }

    private static void shutdownExecutor(ExecutorService executor, String name) {
        try {
            executor.shutdown();
            if(!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                executor.shutdownNow();
                System.out.println("Shutting down sensor " + name + ".");
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
