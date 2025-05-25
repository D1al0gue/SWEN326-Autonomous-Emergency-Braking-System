package edu.rit.swen326.sensor_validator;
import edu.rit.swen326.ecu.ECU;
import edu.rit.swen326.simulator.sensors.LidarSensorData;
import edu.rit.swen326.simulator.sensors.WheelSensorData;

import java.util.ArrayList;
import java.util.List;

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

    public SensorValidator(){
        isWet = false;
        processedLidar = new ArrayList<>(3);
        processedWheel = new ArrayList<>(3);
        ecu = new ECU();

    }

    public void validateLidar(List<LidarSensorData> data){
        processedLidar.clear();
        lidarSimilarValuesFound = false;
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
                }
            }
            ecu.computeAEBS(processedLidar, processedWheel, isWet);
        }
    }

    public void validateWheel(List<WheelSensorData> data){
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
                }
            }
            ecu.computeAEBS(processedLidar, processedWheel, isWet);
        }
        // Log sensor fail here
    }

    public void setWet(boolean n){
        isWet = n;
    }

    public  boolean isWet(){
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
