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
    boolean similarValuesFound = false;
    int lidarSpeedMaxDiff = 20;
    int lidarDistanceMaxDiff = 20;
    final int WHEELMAXDIFF = 50;

    public SensorValidator(){
        isWet = false;
        processedLidar = new ArrayList<>(3);
        processedWheel = new ArrayList<>(3);
        ecu = new ECU();

    }

    public void validateLidar(List<LidarSensorData> data){

        processedLidar.clear();
        processedLidar.addAll(data);
        ecu.computeAEBS(data, processedWheel, isWet);

    }

    public void validateWheel(List<WheelSensorData> data){
        processedWheel.clear();
        similarValuesFound = false;

        for (int i = 0; i < data.size(); i++) {
            for (int j = 0; j < data.size(); j++) {
                if (data.get(i) != data.get(j)
                        && (data.get(i).rpm() + WHEELMAXDIFF > data.get(j).rpm()
                        && data.get(i).rpm() - WHEELMAXDIFF < data.get(j).rpm() )){
                    valueOne = i;
                    valueTwo = j;
                    similarValuesFound = true;
                    break;
                }
            }
            if (similarValuesFound) {
                break;
            }
        }

        for (int i = 0; i < data.size() ; i++) {
            if (data.get(i).rpm() < (valueOne + valueTwo)/2 + WHEELMAXDIFF
                    && data.get(i).rpm() > (valueOne + valueTwo)/2 - WHEELMAXDIFF){
                processedWheel.add(data.get(i));
            }

        }


        ecu.computeAEBS(processedLidar, data, isWet);
    }

    public void setWet(boolean n){
        isWet = n;
    }

    public  boolean isWet(){
        return isWet;
    }

}
