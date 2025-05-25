package edu.rit.swen326.test.unit;

import edu.rit.swen326.sensor_validator.SensorValidator;
import edu.rit.swen326.simulator.sensors.LidarSensorData;
import edu.rit.swen326.simulator.sensors.WheelSensorData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SensorValidatorTest {
    private SensorValidator validator;
    private List<LidarSensorData> lidarData;
    private List<WheelSensorData> wheelData;

    @BeforeEach
    void setUp() {
        validator = new SensorValidator();
        lidarData = new ArrayList<>();
        wheelData = new ArrayList<>();
    }

    @Test
    void testWetFlag() {
        // FSR004: System should handle wet/dry flag
        assertFalse(validator.isWet(), "Should be dry by default");
        validator.setWet(true);
        assertTrue(validator.isWet(), "Should be wet after setWet(true)");
    }

    @Test
    void testValidateLidarWithSimilarValues() {
        // FSR002, FSR008: Validate redundant lidar sensors, reduce false positives
        lidarData.add(new LidarSensorData(100, 10));
        lidarData.add(new LidarSensorData(105, 12));
        lidarData.add(new LidarSensorData(300, 50)); // Outlier
        validator.validateLidar(lidarData);
        assertTrue(validator.isLidarSimilarValuesFound(), "Should find similar values in lidar data");
        assertTrue(validator.getProcessedLidar().size() > 0, "Processed lidar should not be empty if similar values found");
    }

    @Test
    void testValidateLidarWithNoSimilarValues() {
        // FSR002, FSR008: No similar values, processedLidar should be empty
        lidarData.add(new LidarSensorData(100, 10));
        lidarData.add(new LidarSensorData(200, 30));
        lidarData.add(new LidarSensorData(400, 60));
        validator.validateLidar(lidarData);
        assertFalse(validator.isLidarSimilarValuesFound(), "Should not find similar values in lidar data");
        assertEquals(0, validator.getProcessedLidar().size(), "Processed lidar should be empty if no similar values found");
    }

    @Test
    void testValidateWheelWithSimilarValues() {
        // FSR002: Validate redundant wheel sensors
        wheelData.add(new WheelSensorData(1000));
        wheelData.add(new WheelSensorData(1020));
        wheelData.add(new WheelSensorData(2000)); // Outlier
        validator.validateWheel(wheelData);
        assertTrue(validator.isWheelSimilarValuesFound(), "Should find similar values in wheel data");
        assertTrue(validator.getProcessedWheel().size() > 0, "Processed wheel should not be empty if similar values found");
    }

    @Test
    void testValidateWheelWithNoSimilarValues() {
        // FSR002: No similar values, processedWheel should be empty
        wheelData.add(new WheelSensorData(1000));
        wheelData.add(new WheelSensorData(1500));
        wheelData.add(new WheelSensorData(2000));
        validator.validateWheel(wheelData);
        assertFalse(validator.isWheelSimilarValuesFound(), "Should not find similar values in wheel data");
        assertEquals(0, validator.getProcessedWheel().size(), "Processed wheel should be empty if no similar values found");
    }
} 