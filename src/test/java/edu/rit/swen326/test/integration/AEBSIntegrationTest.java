package edu.rit.swen326.test.integration;

import edu.rit.swen326.ecu.ECU;
import edu.rit.swen326.sensor_validator.SensorValidator;
import edu.rit.swen326.simulator.sensors.LidarSensorData;
import edu.rit.swen326.simulator.sensors.WheelSensorData;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

public class AEBSIntegrationTest {

    private ECU ecu;
    private SensorValidator validator;
    private List<LidarSensorData> lidarData;
    private List<WheelSensorData> wheelData;

    @BeforeEach
    void setUp() {
        ecu = new ECU();
        validator = new SensorValidator();
        lidarData = new ArrayList<>();
        wheelData = new ArrayList<>();
    }

    @Test
    void testSensorValidatorAndECUInteraction() {
        // FSR001, FSR002, FSR003, FSR004, FSR007, FSR008: Integration test for SensorValidator and ECU interaction.
        // Simulate a scenario where SensorValidator processes redundant sensor data (lidar and wheel) and passes the processed (validated) data to ECU.
        // Verify that ECU computes AEBS (e.g., emergency brake engagement) correctly.
        lidarData.add(new LidarSensorData(20, -20)); // Simulate hazard (collision imminent)
        lidarData.add(new LidarSensorData(25, -18)); // Within 20 units for both distance and speed
        lidarData.add(new LidarSensorData(300, 50)); // Outlier
        wheelData.add(new WheelSensorData(1000));
        wheelData.add(new WheelSensorData(1040)); // Within 50 units
        wheelData.add(new WheelSensorData(2000)); // Outlier

        validator.validateLidar(lidarData);
        validator.validateWheel(wheelData);

        // Verify that SensorValidator found similar values (i.e. processedLidar and processedWheel are not empty).
        assertTrue(validator.isLidarSimilarValuesFound(), "SensorValidator should find similar values in lidar data.");
        assertTrue(validator.isWheelSimilarValuesFound(), "SensorValidator should find similar values in wheel data.");
        assertTrue(validator.getProcessedLidar().size() > 0, "Processed lidar should not be empty if similar values found.");
        assertTrue(validator.getProcessedWheel().size() > 0, "Processed wheel should not be empty if similar values found.");

        // Simulate ECU computeAEBS (using the processed data) and verify emergency brake engagement.
        ecu.computeAEBS(validator.getProcessedLidar(), validator.getProcessedWheel(), true);
        assertTrue(ecu.isEmergencyBrakeEngaged(), "ECU emergency brake should engage (integration test).");
    }

    @Test
    void testEndToEndAEBSScenario() {
        // FSR001, FSR003, FSR004, FSR005 (if implemented), FSR007: End-to-End AEBS scenario.
        // Simulate a full AEBS scenario (hazard detected, TTC computed, braking applied) using a simulated sensor feed.
        // Verify that the system (SensorValidator + ECU) behaves as expected (e.g., emergency brake engages, driver alerts are triggered if implemented).
        lidarData.add(new LidarSensorData(20, -20)); // Simulate hazard (collision imminent)
        lidarData.add(new LidarSensorData(25, -18)); // Within 20 units for both distance and speed
        wheelData.add(new WheelSensorData(500)); // Simulate wheel speed (e.g. ~50 km/h)
        wheelData.add(new WheelSensorData(540)); // Within 50 units
        wheelData.add(new WheelSensorData(520));

        validator.validateLidar(lidarData);
        validator.validateWheel(wheelData);

        // Verify that SensorValidator processed the data (i.e. processedLidar and processedWheel are not empty).
        assertTrue(validator.isLidarSimilarValuesFound(), "SensorValidator should find similar values in lidar data (end-to-end scenario).");
        assertTrue(validator.isWheelSimilarValuesFound(), "SensorValidator should find similar values in wheel data (end-to-end scenario).");
        assertTrue(validator.getProcessedLidar().size() > 0, "Processed lidar should not be empty (end-to-end scenario).");
        assertTrue(validator.getProcessedWheel().size() > 0, "Processed wheel should not be empty (end-to-end scenario).");

        // Simulate ECU computeAEBS (using the processed data) and verify emergency brake engagement.
        ecu.computeAEBS(validator.getProcessedLidar(), validator.getProcessedWheel(), true);
        assertTrue(ecu.isEmergencyBrakeEngaged(), "ECU emergency brake should engage (end-to-end scenario).");
    }

    @Test
    void testFaultInjectionSensorFailure() {
        // FSR006: Fault-Injection test (simulate sensor failure).
        // Simulate a sensor failure (e.g. lidar sensor failure) and verify that the system (SensorValidator and ECU) logs a sensor failure (and, if implemented, alerts the driver).
        // (Note: In this test, we simulate a "failure" by passing an empty lidar list.)
        lidarData.clear(); // Simulate lidar sensor failure (no lidar data).
        wheelData.add(new WheelSensorData(1000));
        wheelData.add(new WheelSensorData(1040)); // Within 50 units
        wheelData.add(new WheelSensorData(2000)); // Outlier

        validator.validateLidar(lidarData);
        validator.validateWheel(wheelData);

        // Verify that SensorValidator did not find similar values (i.e. processedLidar is empty).
        assertFalse(validator.isLidarSimilarValuesFound(), "SensorValidator should not find similar values in lidar data (fault-injection test).");
        assertTrue(validator.getProcessedLidar().isEmpty(), "Processed lidar should be empty (fault-injection test).");
        // (If driver alert (FSR006) is implemented, add an assertion here.)
    }

} 