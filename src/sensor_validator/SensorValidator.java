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

    public SensorValidator(ECU ecu){
        isWet = false;
        processedLidar = new ArrayList<>(3);
        processedWheel = new ArrayList<>(3);
        this.ecu = ecu;

    }

    public void validateLidar(List<LidarSensorData> data){

        processedLidar.clear();
        processedLidar.addAll(data);
        ecu.computeAEBS(data, processedWheel, isWet);

    }

    public void validateWheel(List<WheelSensorData> data){
        processedWheel.clear();
        processedWheel.addAll(data);
        ecu.computeAEBS(processedLidar, data, isWet);
    }
}
