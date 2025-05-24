package sensor_validator;
import ecu.ECU;
import simulator.sensors.LidarSensorData;
import simulator.sensors.WheelSensorData;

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
                    similarValuesFound = true;
                    break;
                }
            }
            if (similarValuesFound) {
                break;
            }
        }

        if (similarValuesFound) {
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
        similarValuesFound = false;

        for (int i = 0; i < data.size(); i++) {
            for (int j = 0; j < data.size(); j++) {
                if (data.get(i) != data.get(j)
                        && (data.get(i).rpm() + WHEELMAXDIFF > data.get(j).rpm()
                        && data.get(i).rpm() - WHEELMAXDIFF < data.get(j).rpm() )){
                    valueOne = data.get(i).rpm();
                    valueTwo = data.get(j).rpm();
                    similarValuesFound = true;
                    break;
                }
            }
            if (similarValuesFound) {
                break;
            }
        }

        if (similarValuesFound) {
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

}
