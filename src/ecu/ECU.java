package ecu;

import simulator.sensors.LidarSensorData;
import simulator.sensors.WheelSensorData;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ECU {
    // Safety parameters
    private static final int EMERGENCY_BRAKING_TTC_THRESHOLD = 2000; // 2 seconds
    private static final double MAX_DECELERATION = 9.8; // 1g in m/s²
    private static final int WHEEL_RPM_CONSISTENCY_THRESHOLD = 500;

    private final AtomicInteger processingCount = new AtomicInteger(0);
    private boolean emergencyBrakeEngaged = false;

    public void processSensorInputs(List<LidarSensorData> lidarData,
                                    List<WheelSensorData> wheelData) {
        int currentRun = processingCount.getAndIncrement();

        try {
            System.out.printf("[ECU] Processing run #%d%n", currentRun + 1);

            // 1. Validate sensor consistency
            validateWheelConsistency(wheelData);
            LidarSensorData primaryObstacle = validateLidarConsistency(lidarData);

            // 2. Calculate vehicle dynamics
            double vehicleSpeed = calculateVehicleSpeed(wheelData);

            if (primaryObstacle != null) {
                double ttc = calculateTimeToCollision(primaryObstacle, vehicleSpeed);
                System.out.printf("[ECU] Run #%d: TTC %.1f ms%n", currentRun + 1, ttc);

                // 3. Collision avoidance logic
                if(ttc < EMERGENCY_BRAKING_TTC_THRESHOLD && !emergencyBrakeEngaged) {
                    double requiredDeceleration = calculateRequiredDeceleration(
                            vehicleSpeed,
                            primaryObstacle.distance()
                    );

                    applyEmergencyBrake(Math.min(requiredDeceleration, MAX_DECELERATION));
                }
            }
        } catch (SensorFailureException e) {
            handleCriticalFailure(e.getMessage());
        }
    }

    private double calculateVehicleSpeed(List<WheelSensorData> wheelData) {
        double avgRpm = wheelData.stream()
                .mapToInt(WheelSensorData::rpm)
                .average()
                .orElseThrow();

        return avgRpm * 0.105;
    }

    private void validateWheelConsistency(List<WheelSensorData> wheelData)
            throws SensorFailureException {
        int max = Integer.MIN_VALUE, min = Integer.MAX_VALUE;
        for (WheelSensorData data : wheelData) {
            max = Math.max(max, data.rpm());
            min = Math.min(min, data.rpm());
        }

        if (max - min > WHEEL_RPM_CONSISTENCY_THRESHOLD) {
            throw new SensorFailureException("Wheel sensor disagreement detected");
        }
    }

    private LidarSensorData validateLidarConsistency(List<LidarSensorData> lidarData)
            throws SensorFailureException {
        LidarSensorData closest = null;
        int minDistance = Integer.MAX_VALUE;

        for (LidarSensorData data : lidarData) {
            if (data.distance() > 0 && data.distance() < minDistance) {
                minDistance = data.distance();
                closest = data;
            }

            if (data.distance() > 200 || Math.abs(data.speed()) > 300) {
                throw new SensorFailureException("Invalid lidar reading");
            }
        }

        return closest;
    }

    private double calculateTimeToCollision(LidarSensorData obstacle,
                                            double vehicleSpeed) {
        double relativeSpeed = vehicleSpeed - obstacle.speed();
        return (relativeSpeed > 0)
                ? (obstacle.distance() / relativeSpeed) * 1000
                : Double.POSITIVE_INFINITY;
    }

    private double calculateRequiredDeceleration(double currentSpeed,
                                                 double obstacleDistance) {
        return (currentSpeed * currentSpeed) / (2 * obstacleDistance);
    }

    private void applyEmergencyBrake(double deceleration) {
        emergencyBrakeEngaged = true;
        System.out.printf("[ECU] EMERGENCY BRAKE ENGAGED: %.1f m/s²%n", deceleration);
    }

    private void handleCriticalFailure(String message) {
        System.out.println("[ECU] CRITICAL FAILURE: " + message);
        emergencyBrakeEngaged = false;
    }

    private static class SensorFailureException extends Exception {
        public SensorFailureException(String message) {
            super(message);
        }
    }
}