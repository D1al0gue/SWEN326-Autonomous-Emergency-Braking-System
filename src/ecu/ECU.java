package ecu;

import simulator.sensors.LidarSensorData;
import simulator.sensors.WheelSensorData;

public class ECU {
    // Safety parameters (ISO 26262 compliant thresholds)

    private static final double MAX_DECEL_DRY = 8.82; // 0.9g in m/s^2
    private static final double MAX_DECEL_WET = 5.5; // 0.56g in m/s^2

    /* Most common car tyre size is 205/55 R16.
    /* R16 refers to a 16 inch rim (406.4 mm).
    /* 205 is the width of the tyre in mm, 55 is the height but specified as the
    /* percentage of the width, i.e. the height is 55% of the width (112.75 mm).
    */
    private static final double WHEEL_DIAM = 406.4 + 112.75;

    private boolean emergencyBrakeEngaged = false;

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
    public void aebsCompute(LidarSensorData lidarData, WheelSensorData wheelData, Boolean isDry) {

        // Calculating vehicle dynamics
        double vehicleSpeed = calculateVehicleSpeed(wheelData);
        double ttc = calculateTimeToCollision(lidarData);

        // Collision avoidance logic
        if(ttc < 2 && !emergencyBrakeEngaged) { // TTC is less than 2 seconds, collision is imminent
            double requiredDeceleration = calculateRequiredDeceleration(vehicleSpeed, ttc);
            double maxDecel = isDry ? MAX_DECEL_DRY : MAX_DECEL_WET;

            applyEmergencyBrake(Math.min(requiredDeceleration, maxDecel)); // If the required deceleration is less than the max, use that instead
        }
    }

    /**
     * Calculates the speed of the vehicle from the rotational speed
     * of the wheels.
     *
     * The wheel diameter used in the calculations is based off the most
     * common size of car tyre
     *
     * @param wheelData are the readings from the wheel speed sensors
     * @return the vehicle speed in m/s
     */
    private double calculateVehicleSpeed(WheelSensorData wheelData) {

        double rpm = wheelData.rpm();
        double wheelCircumference = Math.PI * WHEEL_DIAM;

        // Calculates the vehicle speed in m/s
        return (rpm * wheelCircumference) / 60;
    }

    /**
     * Calculates the time to collision between the detected object and the vehicle
     *
     * @param obstacle the object that has been detected by the LiDAR system
     * @return the ttc measured in seconds. If the objects aren't going to collide, return positive infinity
     */
    private double calculateTimeToCollision(LidarSensorData obstacle) {

        // Getting the data of the obstacle
        double relativeSpeed = obstacle.speed();
        double distance = obstacle.distance();

        // If relative speed is positive, the objects will never collide
        // If relative speed is negative, time to collision can be calculated
        return relativeSpeed > 0 ? Double.POSITIVE_INFINITY : distance / relativeSpeed;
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


    private void applyEmergencyBrake(double deceleration) {
        emergencyBrakeEngaged = true;

        // Used for logging
    }

}
