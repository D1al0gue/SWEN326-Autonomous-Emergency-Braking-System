package ecu;

import simulator.sensors.LidarSensorData;
import simulator.sensors.WheelSensorData;
import java.util.List;

public class ECU {
    // Safety parameters (ISO 26262 compliant thresholds)
    private static final int EMERGENCY_BRAKING_TTC_THRESHOLD = 2000; // 2 seconds in milliseconds
    private static final double MAX_DECELERATION = 9.8; // 1g in m/s²
    private static final int WHEEL_RPM_CONSISTENCY_THRESHOLD = 500; // RPM difference threshold

    private boolean emergencyBrakeEngaged = false;

    public void processSensorInputs(List<LidarSensorData> lidarData,
                                    List<WheelSensorData> wheelData) {
        try {
            // 1. Validate sensor consistency
            validateWheelConsistency(wheelData);
            LidarSensorData primaryObstacle = validateLidarConsistency(lidarData);

            // 2. Calculate vehicle dynamics
            double vehicleSpeed = calculateVehicleSpeed(wheelData);
            double ttc = calculateTimeToCollision(primaryObstacle, vehicleSpeed);

            // 3. Collision avoidance logic
            if(ttc < EMERGENCY_BRAKING_TTC_THRESHOLD && !emergencyBrakeEngaged) {
                double requiredDeceleration = calculateRequiredDeceleration(
                        vehicleSpeed,
                        primaryObstacle.distance()
                );

                applyEmergencyBrake(Math.min(requiredDeceleration, MAX_DECELERATION));
            }
        } catch (SensorFailureException e) {
            handleCriticalFailure(e.getMessage());
        }
    }

    private double calculateVehicleSpeed(List<WheelSensorData> wheelData) {
        // Use average of all wheels with consistency check
        double avgRpm = wheelData.stream()
                .mapToInt(WheelSensorData::rpm)
                .average()
                .orElseThrow();

        // Convert RPM to km/h (simplified calculation)
        return avgRpm * 0.105; // Actual formula would use wheel circumference
    }

    private void validateWheelConsistency(List<WheelSensorData> wheelData)
            throws SensorFailureException {
        int[] rpms = wheelData.stream().mapToInt(WheelSensorData::rpm).toArray();

        // Check for sensor disagreement
        int max = rpms[0], min = rpms[0];
        for (int rpm : rpms) {
            max = Math.max(max, rpm);
            min = Math.min(min, rpm);
        }

        if (max - min > WHEEL_RPM_CONSISTENCY_THRESHOLD) {
            throw new SensorFailureException("Wheel sensor disagreement detected");
        }
    }

    private LidarSensorData validateLidarConsistency(List<LidarSensorData> lidarData)
            throws SensorFailureException {
        // Find closest valid obstacle
        LidarSensorData closest = lidarData.stream()
                .filter(d -> d.distance() > 0)
                .min((a, b) -> Integer.compare(a.distance(), b.distance()))
                .orElse(null);

        if (closest == null) return null;

        // Validate lidar readings
        if (closest.distance() > 200 || Math.abs(closest.speed()) > 300) {
            throw new SensorFailureException("Invalid lidar reading detected");
        }

        return closest;
    }

    private double calculateTimeToCollision(LidarSensorData obstacle,
                                            double vehicleSpeed) {
        if (obstacle == null) return Double.POSITIVE_INFINITY;

        double relativeSpeed = vehicleSpeed - obstacle.speed();
        return (relativeSpeed > 0)
                ? (obstacle.distance() / relativeSpeed) * 1000 // Convert to ms
                : Double.POSITIVE_INFINITY;
    }

    private double calculateRequiredDeceleration(double currentSpeed,
                                                 double obstacleDistance) {
        return (currentSpeed * currentSpeed) / (2 * obstacleDistance);
    }

    private void applyEmergencyBrake(double deceleration) {
        emergencyBrakeEngaged = true;
        System.out.printf("[ECU] EMERGENCY BRAKE ENGAGED: %.1f m/s²%n", deceleration);
        // Actual braking implementation would interface with brake-by-wire system
    }

    private void handleCriticalFailure(String message) {
        System.out.println("[ECU] CRITICAL FAILURE: " + message);
        emergencyBrakeEngaged = false;
        // Implement fail-safe strategy here
    }

    private static class SensorFailureException extends Exception {
        public SensorFailureException(String message) {
            super(message);
        }
    }
}
