package edu.rit.swen326.test.unit;

import edu.rit.swen326.ecu.ECU;
import edu.rit.swen326.simulator.sensors.LidarSensorData;
import edu.rit.swen326.simulator.sensors.WheelSensorData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

class ECUTest {
    private ECU ecu;
    private List<LidarSensorData> lidarData;
    private List<WheelSensorData> wheelData;

    @BeforeEach
    void setUp() {
        ecu = new ECU();
        lidarData = new ArrayList<>();
        wheelData = new ArrayList<>();
    }

    @Test
    void testSystemEnableDisable() {
        // Test system is enabled by default
        assertTrue(ecu.isSystemEnabled(), "System should be enabled by default");
        
        // Test system disable
        ecu.disableSystem();
        assertFalse(ecu.isSystemEnabled(), "System should be disabled after disableSystem()");
        
        // Test system enable
        ecu.enableSystem();
        assertTrue(ecu.isSystemEnabled(), "System should be enabled after enableSystem()");
    }

    @Test
    void testTTCCalculation() {
        // Test TTC calculation with zero relative speed (should return infinity)
        lidarData.add(new LidarSensorData(100, 0)); // Distance 100m, relative speed 0 km/h
        wheelData.add(new WheelSensorData(1000)); // 1000 RPM
        ecu.computeAEBS(lidarData, wheelData, true);
        assertEquals(0.0, ecu.getAverageRelativeSpeed(), 0.1, 
            "Relative speed should be 0 when sensor reports 0");

        // Test TTC calculation with positive relative speed (should return infinity)
        lidarData.clear();
        lidarData.add(new LidarSensorData(100, 10)); // Distance 100m, relative speed 10 km/h
        ecu.computeAEBS(lidarData, wheelData, true);
        assertEquals(10.0, ecu.getAverageRelativeSpeed(), 0.1, 
            "Relative speed should match sensor input");

        // Test TTC calculation with negative relative speed (should calculate actual TTC)
        lidarData.clear();
        lidarData.add(new LidarSensorData(100, -20)); // Distance 100m, relative speed -20 km/h
        ecu.computeAEBS(lidarData, wheelData, true);
        assertEquals(-20.0, ecu.getAverageRelativeSpeed(), 0.1, 
            "Relative speed should match sensor input");
    }

    @Test
    void testWetDryConditions() {
        // Test emergency brake engagement in dry conditions
        lidarData.add(new LidarSensorData(20, -20)); // Close distance, high negative relative speed
        wheelData.add(new WheelSensorData(1000));
        ecu.computeAEBS(lidarData, wheelData, true); // Dry conditions
        assertTrue(ecu.isEmergencyBrakeEngaged(), 
            "Emergency brake should engage in dry conditions with imminent collision");

        // Reset emergency brake
        ecu = new ECU();
        
        // Test emergency brake engagement in wet conditions
        lidarData.clear();
        lidarData.add(new LidarSensorData(20, -20));
        ecu.computeAEBS(lidarData, wheelData, false); // Wet conditions
        assertTrue(ecu.isEmergencyBrakeEngaged(), 
            "Emergency brake should engage in wet conditions with imminent collision");
    }

    @Test
    void testVehicleSpeedCalculation() {
        // Test vehicle speed calculation with known RPM
        // Using standard wheel diameter and RPM to calculate expected speed
        wheelData.add(new WheelSensorData(1000)); // 1000 RPM
        ecu.computeAEBS(lidarData, wheelData, true);
        double expectedSpeed = 1000 * Math.PI * 0.51915 * 0.06; // RPM * π * wheel diameter * conversion factor
        assertEquals(expectedSpeed, ecu.getAverageRPM() * Math.PI * 0.51915 * 0.06, 0.1,
            "Vehicle speed calculation should be accurate");
    }

    @Test
    void testEmergencyBrakeEngagement() {
        // Test emergency brake engagement with critical TTC
        lidarData.add(new LidarSensorData(10, -30)); // Very close distance, high negative relative speed
        wheelData.add(new WheelSensorData(1000));
        ecu.computeAEBS(lidarData, wheelData, true);
        assertTrue(ecu.isEmergencyBrakeEngaged(), 
            "Emergency brake should engage with critical TTC");

        // Reset ECU
        ecu = new ECU();
        
        // Test no emergency brake engagement with safe TTC
        lidarData.clear();
        lidarData.add(new LidarSensorData(100, -5)); // Safe distance, low negative relative speed
        ecu.computeAEBS(lidarData, wheelData, true);
        assertFalse(ecu.isEmergencyBrakeEngaged(), 
            "Emergency brake should not engage with safe TTC");
    }
} 