package edu.rit.swen326.ecu;

import edu.rit.swen326.simulator.sensors.LidarSensorData;
import edu.rit.swen326.simulator.sensors.WheelSensorData;
import edu.rit.swen326.logging.Logging;

import java.util.List;

public class ECU {
    // Safety parameters (ISO 26262 compliant thresholds)

    private static final double MAX_DECEL_DRY = 8.82; // 0.9g in m/s^2
    private static final double MAX_DECEL_WET = 5.5; // 0.56g in m/s^2

    /* Most common car tyre size is 205/55 R16.
    /* R16 refers to a 16-inch rim (406.4 mm).
    /* 205 is the width of the tyre in mm, 55 is the height but specified as the
    /* percentage of the width, i.e. the height is 55% of the width (112.75 mm).
    */
    private static final double WHEEL_DIAM = (406.4 + 112.75) / 1000; // divide by 1000 to get diameter in meters

    private boolean emergencyBrakeEngaged = false;
    private boolean systemEnabled = true; //AEBS is ON by default

    private List<WheelSensorData> wheelSpeed;
    private List<LidarSensorData> lidarData;
    private Boolean isDry = false;

    private double averageRPM;
    private double averageDistance;
    private double averageRelativeSpeed;


    /**
     * Takes in information from the sensors and calculates if a collision is imminent and the deceleration
     * required to avoid the object.
     *
     * If the deceleration required is above the maximum deceleration that the vehicle can perform in the
     * conditions, meaning that the vehicle physically can't stop in time, the AEBS will activate the brakes with the maximum
     * possible deceleration to lessen the impact of the collision
     *
     * @param lidarData the data from the LiDAR sensors, used to calculate the ttc
     * @param wheelData the data from the wheel speed sensors, used to calculate vehicle speed
     * @param isDry the conditions of the road, affects the maximum deceleration of the vehicle. Obviously a massive simplification from the real world
     */
    public void computeAEBS(List<LidarSensorData> lidarData, List<WheelSensorData> wheelData, Boolean isDry) {
        if (!systemEnabled) {
            displayDriverAlert("AEBS is OFF. No automatic braking will occur.");
            return;
        }
        // Calculating average values
        this.averageRPM = calculateAverageRPM(wheelData);
        this.averageDistance = calculateAverageDistance(lidarData);
        this.averageRelativeSpeed = calculateAverageRelativeSpeed(lidarData);

        double vehicleSpeed = calculateVehicleSpeed();
        double objectSpeed = vehicleSpeed + averageRelativeSpeed;
        double ttc = calculateTimeToCollision();

        if (ttc < 0) System.out.println("Error in TTC calculation, TTC < 0. TTC: " + ttc);

        int ttcThreshold = isDry ? 2 : 5; // Changes TTC threshold depending on if it is wet or dry. As wet conditions have a lower maximum braking force, the threshold should be higher to allow to vehicle to stop in tim

        // Collision avoidance logic
        if(ttc < ttcThreshold) { // TTC is less than 2 seconds, collision is imminent
            double requiredDeceleration = calculateRequiredDeceleration(vehicleSpeed, ttc);
            double maxDecel = isDry ? MAX_DECEL_DRY : MAX_DECEL_WET;
            Logging.info(String.format("Collision imminent, TTC: %.2fs, Required deceleration: %.2fm/s^2, Distance: %.2fm, Relative Speed: %.2fkm/h, Vehicle Speed: %.2fkm/h, Object Speed: %.2fkm/h", ttc, requiredDeceleration, averageDistance, averageRelativeSpeed, vehicleSpeed, objectSpeed));
            displayDriverAlert("Collision Imminent! Braking will occur.");
            applyEmergencyBrake(Math.min(requiredDeceleration, maxDecel)); // If the required deceleration is less than the max, use that instead
        } else {
            Logging.info(String.format("No collision imminent, TTC: %.2f, Distance: %.2fm, Relative Speed: %.2fkm/h, Vehicle Speed: %.2fkm/h, Object Speed: %.2fkm/h", ttc, averageDistance, averageRelativeSpeed, vehicleSpeed, objectSpeed));
        }
    }

    private void applyEmergencyBrake(double deceleration) {
        emergencyBrakeEngaged = true;
        // Used for logging
    }

    /**
     * Helper method to calculate average RPM from all wheel-speed sensors
     * @param wheelData the readings from all sensors
     * @return the average RPM
     */
    private double calculateAverageRPM(List<WheelSensorData> wheelData) {
        return wheelData.stream()
                .mapToInt(WheelSensorData::rpm)
                .average()
                .orElse(0.0);
    }

    /**
     * Helper method to calculate average distance from vehicle to detected object
     * @param lidarData the readings from all LiDAR sensors
     * @return the average distance
     */
    private double calculateAverageDistance(List<LidarSensorData> lidarData) {
        return lidarData.stream()
                .mapToInt(LidarSensorData::distance)
                .average()
                .orElse(0.0);
    }

    /**
     * Helper method to calculate average relative speed between vehicle and detected object
     * @param lidarData the readings from all LiDAR sensors
     * @return the average relative speed
     */
    private double calculateAverageRelativeSpeed(List<LidarSensorData> lidarData) {
        return lidarData.stream()
                .mapToInt(LidarSensorData::speed)
                .average()
                .orElse(0.0);
    }

    /**
     * Calculates the speed of the vehicle from the rotational speed
     * of the wheels.
     *
     * The wheel diameter used in the calculations is based off the most
     * common size of car tyre
     *
     * @return the vehicle speed in km/h
     */
    private double calculateVehicleSpeed() {
        // Calculates the vehicle speed in km/h
        return averageRPM * Math.PI * WHEEL_DIAM * 0.06;
    }

    /**
     * Calculates the time to collision between the detected object and the vehicle
     *
     * @return the ttc measured in seconds. If the objects aren't going to collide, return positive infinity
     */
    private double calculateTimeToCollision() {

        if (averageRelativeSpeed == 0) {
            // No collision will ever occur as cars are moving same speed
            return Double.POSITIVE_INFINITY;
        }

        // If relative speed is positive, the objects will never collide
        // If relative speed is negative, time to collision can be calculated
        return averageRelativeSpeed > 0
                ? Double.POSITIVE_INFINITY
                : -1 * (averageDistance / averageRelativeSpeed);
    }

    /**
     * Calculates the deceleration required to bring the vehicle to a stop before the collision
     *
     * Uses the formula [V_f = V_i + at] where V_f is the final velocity,
     * V_i is the initial velocity, a is acceleration, and t is the time
     *
     * V_f is 0 as we want the vehicle to come to a stop
     *
     * Rearranged to find a, we get [a = (V_f - V_i)/t
     * However, because V_f is 0, we use [a = -V_i / t]
     *
     * @param currentSpeed the current speed of the vehicle, V_i
     * @param ttc the time to collision with the detected obstacle, t
     * @return the deceleration needed to avoid collision, in m/s^2
     */
    private double calculateRequiredDeceleration(double currentSpeed, double ttc) {
        return -currentSpeed / ttc;
    }


    /**
     * Displays a message to the driver, e.g., on dashboard or console.
     */
    public void displayDriverAlert(String message) {
        System.out.println("[Driver Alert] " + message);
        Logging.info(String.format("[Driver Alert] %s", message));
    }

    /**
     * Enables AEBS system.
     */
    public void enableSystem() {
        systemEnabled = true;
        displayDriverAlert("AEBS has been ENABLED.");
    }

    /**
     * Disables AEBS system.
     */
    public void disableSystem() {
        systemEnabled = false;
        displayDriverAlert("AEBS has been DISABLED.");
    }

    /**
     * Returns whether AEBS is currently enabled.
     */
    public boolean isSystemEnabled() {
        return systemEnabled;
    }

    /*
     Getters and setters for fields
     */
    public List<LidarSensorData> getLidarData() {
        return lidarData;
    }

    /**
     * As the LiDAR data is the sensor which updates the least frequently, when it is updated the compute is triggered
     * @param lidarData
     */
    public void setLidarData(List<LidarSensorData> lidarData) {
        this.lidarData = lidarData;
        computeAEBS(lidarData, wheelSpeed, isDry);
    }

    public List<WheelSensorData> getWheelSpeed() {
        return wheelSpeed;
    }

    public void setWheelSpeed(List<WheelSensorData> wheelSpeed) {
        this.wheelSpeed = wheelSpeed;
    }

    public void setIsDry(Boolean isDry) {
        this.isDry = isDry;
    }

    public double getAverageRPM() {
        return averageRPM;
    }

    public double getAverageDistance() {
        return averageDistance;
    }

    public double getAverageRelativeSpeed() {
        return averageRelativeSpeed;
    }

    public boolean isEmergencyBrakeEngaged() {
        return emergencyBrakeEngaged;
    }

}
