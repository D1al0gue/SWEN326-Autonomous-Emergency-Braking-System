package edu.rit.swen326.sensor_validator;
import edu.rit.swen326.ecu.ECU;
import edu.rit.swen326.simulator.sensors.LidarSensorData;
import edu.rit.swen326.simulator.sensors.WheelSensorData;
import edu.rit.swen326.logging.Logging;

import java.util.ArrayList;
import java.util.List;


/** Class that calls the ecu and validates sensor data
 *
 */
public class SensorValidator {
    ECU ecu;
    boolean isWet;
    List<LidarSensorData> processedLidar;
    List<WheelSensorData> processedWheel;
    int valueOne;
    int valueTwo;
    int valueThree;
    int valueFour;
    boolean lidarSimilarValuesFound = false;
    boolean wheelSimilarValuesFound = false;
    @Deprecated
    boolean similarValuesFound = false;
    int LIDARSPEEDMAXDIFF = 20;
    int LIDARDISTANCEMAXDIFF = 20;
    final int WHEELMAXDIFF = 50;

    /** Constructor for sensor validator
     *
     */
    public SensorValidator(){
        isWet = false;
        processedLidar = new ArrayList<>(3);
        processedWheel = new ArrayList<>(4);
        ecu = new ECU();
        Logging.info("Sensor validator created");
    }

    /** Function that validates that Lidar speed and distance are within a certain margin of each other
     * And calls the ecu with the data that is valid
     *
     * @param data List consisting of data from each sensor to be validated
     * */
    public void validateLidar(List<LidarSensorData> data){
        processedLidar.clear();
        assert(data.size() <=3);
        for (int i = 0; i < data.size(); i++) {
            assert(data.get(i) != null);
        }
        lidarSimilarValuesFound = false;
        similarValuesFound = false;
        for (int i = 0; i < data.size(); i++) {
            for (int j = 0; j < data.size(); j++) {
                if (data.get(i) != data.get(j)
                        && (data.get(i).distance() + LIDARDISTANCEMAXDIFF > data.get(j).distance()
                        && data.get(i).distance() - LIDARDISTANCEMAXDIFF < data.get(j).distance()
                        && (data.get(i).speed() + LIDARSPEEDMAXDIFF > data.get(j).speed()
                        && data.get(i).speed() - LIDARSPEEDMAXDIFF < data.get(j).speed() ))){
                    valueOne = data.get(i).distance();
                    valueTwo = data.get(j).distance();
                    valueThree = data.get(i).speed();
                    valueFour = data.get(j).speed();
                    lidarSimilarValuesFound = true;
                    break;
                }
            }
            if (lidarSimilarValuesFound) {
                break;
            }
        }
        if (lidarSimilarValuesFound) {
            for (int i = 0; i < data.size(); i++) {
                if (data.get(i).distance() < (valueOne + valueTwo) / 2 + LIDARDISTANCEMAXDIFF
                        && data.get(i).distance() > (valueOne + valueTwo) / 2 - LIDARDISTANCEMAXDIFF
                        && data.get(i).speed() < (valueThree + valueFour) / 2 + LIDARSPEEDMAXDIFF
                        && data.get(i).speed() > (valueThree + valueFour) / 2 - LIDARSPEEDMAXDIFF
                ) {
                    processedLidar.add(data.get(i));
                } else{
                    Logging.warning("Invalid lidar data found");
                }
            }
            ecu.computeAEBS(processedLidar, processedWheel, isWet);
        } else {
            Logging.error("Multiple Lidar sensor failure, unable to produce a viable result");
            ecu.displayDriverAlert("Lidar sensor failure, AEBS no longer operational");
        }
    }

    /** Function that validates the wheel speed values being in agreement before
     * passing them along to the ecu
     * @param data List of data from each sensor, should not exceed 4
     */
    public void validateWheel(List<WheelSensorData> data){
        assert(data.size() <= 4);
        for (int i = 0; i < data.size(); i++) {
            assert(data.get(i) != null);
        }
        processedWheel.clear();
        wheelSimilarValuesFound = false;
        for (int i = 0; i < data.size(); i++) {
            for (int j = 0; j < data.size(); j++) {
                if (data.get(i) != data.get(j)
                        && (data.get(i).rpm() + WHEELMAXDIFF > data.get(j).rpm()
                        && data.get(i).rpm() - WHEELMAXDIFF < data.get(j).rpm() )){
                    valueOne = data.get(i).rpm();
                    valueTwo = data.get(j).rpm();
                    wheelSimilarValuesFound = true;
                    break;
                }
            }
            if (wheelSimilarValuesFound) {
                break;
            }
        }
        if (wheelSimilarValuesFound) {
            for (int i = 0; i < data.size(); i++) {
                if (data.get(i).rpm() < (valueOne + valueTwo) / 2 + WHEELMAXDIFF
                        && data.get(i).rpm() > (valueOne + valueTwo) / 2 - WHEELMAXDIFF) {
                    processedWheel.add(data.get(i));
                } else{
                    Logging.warning("Invalid wheel data found");
                }
            }
            ecu.computeAEBS(processedLidar, processedWheel, isWet);
        } else{
            Logging.error("Multiple wheel sensor failure, unable to produce a viable result");
            ecu.displayDriverAlert("Wheel Sensor failure, AEBS no longer operational");
        }
        // Log sensor fail here
    }

    /** Setter for isWet
     *
     * @param n boolean value to set
     */
    public void setWet(boolean n){
        isWet = n;
    }

    /** Getter for isWet field
     *
     * @return if the conditions are currently wet
     */
    public boolean isWet(){
        return isWet;
    }

    public List<LidarSensorData> getProcessedLidar() {
        return processedLidar;
    }
    public List<WheelSensorData> getProcessedWheel() {
        return processedWheel;
    }
    public boolean isLidarSimilarValuesFound() {
        return lidarSimilarValuesFound;
    }
    public boolean isWheelSimilarValuesFound() {
        return wheelSimilarValuesFound;
    }
    @Deprecated
    public boolean isSimilarValuesFound() {
        return lidarSimilarValuesFound || wheelSimilarValuesFound;
    }

}
