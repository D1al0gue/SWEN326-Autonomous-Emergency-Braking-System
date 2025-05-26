# AEBS Test Implementation Details

This document details the test implementation for the AEBS system, including unit tests, integration tests, and their traceability to requirements.

## Unit Tests

### ECU Tests (`ECUTest.java`)

Tests the core ECU functionality:

1. System Enable/Disable (`testSystemEnableDisable`)
   - Verifies system is enabled by default
   - Tests system disable functionality
   - Tests system enable functionality

2. Time-to-Collision (TTC) Calculation (`testTTCCalculation`)
   - Tests TTC with zero relative speed (should return infinity)
   - Tests TTC with positive relative speed (should return infinity)
   - Tests TTC with negative relative speed (calculates actual TTC)

3. Wet/Dry Conditions (`testWetDryConditions`)
   - Tests emergency brake engagement in dry conditions
   - Tests emergency brake engagement in wet conditions

4. Vehicle Speed Calculation (`testVehicleSpeedCalculation`)
   - Tests speed calculation using wheel RPM
   - Verifies accuracy of speed calculations

5. Emergency Brake Engagement (`testEmergencyBrakeEngagement`)
   - Tests brake engagement with critical TTC
   - Tests no brake engagement with safe TTC

### Sensor Validator Tests (`SensorValidatorTest.java`)

Tests the sensor validation functionality:

1. Wet Flag Handling (`testWetFlag`)
   - Verifies default dry condition
   - Tests wet condition setting
   - Traces to FSR004

2. LiDAR Validation (`testValidateLidarWithSimilarValues`, `testValidateLidarWithNoSimilarValues`)
   - Tests validation of redundant LiDAR sensors
   - Tests handling of similar and dissimilar values
   - Traces to FSR002, FSR008

3. Wheel Sensor Validation (`testValidateWheelWithSimilarValues`, `testValidateWheelWithNoSimilarValues`)
   - Tests validation of redundant wheel sensors
   - Tests handling of similar and dissimilar values
   - Traces to FSR002

## Integration Tests (`AEBSIntegrationTest.java`)

Tests the interaction between components:

1. Sensor Validator and ECU Interaction (`testSensorValidatorAndECUInteraction`)
   - Tests complete sensor validation and ECU processing flow
   - Verifies emergency brake engagement
   - Traces to FSR001, FSR002, FSR003, FSR004, FSR007, FSR008

2. End-to-End AEBS Scenario (`testEndToEndAEBSScenario`)
   - Tests complete AEBS system behavior
   - Verifies sensor validation and brake engagement
   - Traces to FSR001, FSR003, FSR004, FSR007

3. Fault Injection (`testFaultInjectionSensorFailure`)
   - Tests system response to sensor failure
   - Verifies proper handling of missing sensor data
   - Traces to FSR006

## Requirements Traceability

| Test | Requirements Covered | Description |
|------|---------------------|-------------|
| `testSystemEnableDisable` | FSR001 | System state management |
| `testTTCCalculation` | FSR003 | Time-to-collision accuracy |
| `testWetDryConditions` | FSR004 | Road condition handling |
| `testValidateLidarWithSimilarValues` | FSR002, FSR008 | Sensor redundancy and validation |
| `testValidateWheelWithSimilarValues` | FSR002 | Wheel sensor validation |
| `testSensorValidatorAndECUInteraction` | FSR001-004, FSR007-008 | Component integration |
| `testEndToEndAEBSScenario` | FSR001, FSR003-004, FSR007 | Full system behavior |
| `testFaultInjectionSensorFailure` | FSR006 | Fault handling |

## Test Coverage

The test suite provides comprehensive coverage of:
- Core ECU functionality
- Sensor validation
- System integration
- Fault handling
- Safety-critical features

All tests follow ISO 26262 guidelines.