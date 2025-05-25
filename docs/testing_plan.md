# AEBS Testing Plan

## Current Stage
- All unit and integration tests currently implemented are strictly for features that are complete and required by the assignment brief (FSR001–FSR008).
- No tests are written for unimplemented or out-of-scope features/components.
- The current test suite ensures traceability between requirements and tests, as required by the assignment.
- Additional or exploratory tests (e.g., performance, malformed data, stress) are not included unless specifically required by the assignment brief.
- The test plan and traceability matrix are updated after each major milestone to reflect progress and coverage.

## Current Status
- The codebase is now organized under `src/main/java/edu/rit/swen326/`.
- The test structure is set up under `src/test/` with `unit`, `integration`, and `system` subfolders.
- Unit tests for the ECU and SensorValidator components are complete.
- Integration tests for AEBS (SensorValidator + ECU) are complete.

## What We Need to Test (Based on Assignment Requirements)
1. Basic Functionality
   - Sensor data processing (radar, lidar, camera, wheel speed)
   - Brake control system
   - User interface alerts
   - System response timing

2. Safety Features
   - Fault detection
   - System redundancy
   - Emergency protocols
   - Hazard mitigation

3. Performance
   - Response times (within 50ms)
   - System stability
   - Resource usage

## Next Steps
- [x] Complete ECU Unit Tests
- [x] Write SensorValidator Unit Tests
- [x] Integration Testing (SensorValidator + ECU)
- [ ] System Testing (end-to-end AEBS scenarios, to be done when system is fully integrated)
- [ ] Documentation (continue updating plan and traceability matrix)
- [ ] Implement tests for new features (e.g., driver alerts, FSR005/FSR006) as they are completed

## Testing Structure
```
src/
  test/
    unit/           # Individual component tests
    integration/    # Tests for component interaction
    system/         # End-to-end system tests
    resources/      # Test data and configurations
```

## How to Run Tests
- Use `./gradlew test` to run all tests.

## Progress Tracking
- [x] Test structure set up
- [x] ECU unit tests complete
- [x] SensorValidator unit tests complete
- [x] Integration tests
- [ ] System tests
- [ ] Documentation complete

## Notes
- Only test completed features/components
- Keep tests simple and within assignment scope
- Maintain traceability between requirements and tests
- Follow ISO 26262 guidelines where applicable

## Traceability Matrix

| Requirement ID | Requirement Summary                                                                 | Test Class                | Test Method(s)                                                                                 |
|----------------|------------------------------------------------------------------------------------|---------------------------|----------------------------------------------------------------------------------------------|
| FSR001         | Monitor area in front, detect hazard within 150ms                                  | ECUTest                   | testSystemEnabledByDefault, testSystemDisable, testSystemEnable, testNoCollisionScenario, testCollisionScenario, testSystemDisabledNoBraking |
| FSR002         | Compare redundant sensors for valid output                                         | SensorValidatorTest       | testValidateLidarWithSimilarValues, testValidateLidarWithNoSimilarValues, testValidateWheelWithSimilarValues, testValidateWheelWithNoSimilarValues |
| FSR003         | Calculate Time To Collision with +/- 50ms accuracy                                 | ECUTest                   | testNoCollisionScenario, testCollisionScenario                                                 |
| FSR004         | Apply braking force proportional to TTC, consider road conditions                  | ECUTest, SensorValidatorTest | testWetConditions, testWetFlag                                                                |
| FSR005         | Provide warning before autonomous braking                                          | (To be implemented)       | (To be implemented)                                                                          |
| FSR006         | Alert driver about sensor failure/reduced functionality                            | (To be implemented)       | (To be implemented)                                                                          |
| FSR007         | Detect obstacles (vehicles, pedestrians, static objects)                           | ECUTest, SensorValidatorTest | testCollisionScenario, testValidateLidarWithSimilarValues                                     |
| FSR008         | Validate all detected obstacles (reduce false positives)                           | SensorValidatorTest       | testValidateLidarWithSimilarValues, testValidateLidarWithNoSimilarValues                      |

*This matrix will be updated as more tests are implemented.*

## Recent Changes
- Expanded unit tests for ECU and SensorValidator to achieve 100% MC/DC coverage and Power of Ten compliance (minimum two assertions per test).
- Added new public getters to ECU and SensorValidator to enable direct assertions in tests.
- Added new test methods for both positive and negative sensor validation scenarios.
- All test methods now reference the relevant FSR requirement IDs in comments for traceability.

## Next Steps for Testing
- Implement integration tests to verify interaction between SensorValidator, ECU, and other components.
- Implement system tests for end-to-end AEBS scenarios.
- Simulate and test fault conditions (e.g., sensor failure, communication loss) and verify safe system response (FSR006).
- Implement tests for driver warnings and alerts (FSR005, FSR006) as those features are completed.
- Continue updating this plan and the traceability matrix after each major testing milestone.

## Integration Test Plan

Integration tests verify that the AEBS components (e.g., SensorValidator and ECU) interact as expected. The following integration tests are planned:

- **SensorValidator and ECU Interaction:**  
  Simulate a scenario in which SensorValidator processes redundant sensor data (lidar and wheel) and passes the processed (validated) data to ECU. Verify that ECU computes AEBS (e.g., emergency brake engagement) correctly.  
  (Traceable to FSR001, FSR002, FSR003, FSR004, FSR007, FSR008.)

- **End-to-End AEBS Scenarios:**  
  Simulate a full AEBS scenario (e.g., hazard detected, TTC computed, braking applied) using a simulated sensor feed. Verify that the system (SensorValidator + ECU) behaves as expected (e.g., emergency brake engages, driver alerts are triggered if implemented).  
  (Traceable to FSR001, FSR003, FSR004, FSR005 (if implemented), FSR007.)

- **Fault-Injection Tests:**  
  Simulate sensor failures (e.g., lidar or wheel sensor failure) and verify that the system (SensorValidator and ECU) logs a sensor failure and (if implemented) alerts the driver (FSR006).  
  (Traceable to FSR006.)

Integration tests will be implemented in a new test class (e.g., AEBSIntegrationTest) under src/test/integration.

---

## Updated Traceability Matrix (Integration Tests)

| Requirement ID | Requirement Summary                                                                 | Test Class (Integration) | Test Method(s) (Integration)                                                                 |
|----------------|------------------------------------------------------------------------------------|---------------------------|----------------------------------------------------------------------------------------------|
| FSR001         | Monitor area in front, detect hazard within 150ms                                  | AEBSIntegrationTest       | testSensorValidatorAndECUInteraction, testEndToEndAEBSScenario                               |
| FSR002         | Compare redundant sensors for valid output                                         | AEBSIntegrationTest       | testSensorValidatorAndECUInteraction                                                         |
| FSR003         | Calculate Time To Collision with +/- 50ms accuracy                                 | AEBSIntegrationTest       | testEndToEndAEBSScenario                                                                     |
| FSR004         | Apply braking force proportional to TTC, consider road conditions                  | AEBSIntegrationTest       | testEndToEndAEBSScenario                                                                     |
| FSR005         | Provide warning before autonomous braking                                          | AEBSIntegrationTest (if implemented) | (To be implemented)                                                                          |
| FSR006         | Alert driver about sensor failure/reduced functionality                            | AEBSIntegrationTest (Fault-Injection) | testFaultInjectionSensorFailure (if implemented)                                              |
| FSR007         | Detect obstacles (vehicles, pedestrians, static objects)                           | AEBSIntegrationTest       | testEndToEndAEBSScenario                                                                     |
| FSR008         | Validate all detected obstacles (reduce false positives)                           | AEBSIntegrationTest       | testSensorValidatorAndECUInteraction                                                         |

*Integration tests will be implemented in a new test class (AEBSIntegrationTest) under src/test/integration.*

---

## Next Steps (Updated)

- Implement integration tests (AEBSIntegrationTest) as outlined above.
- Simulate fault conditions (e.g., sensor failure) and verify safe system response (FSR006).
- As new features (e.g., driver alerts (FSR005, FSR006)) are implemented, add corresponding integration tests.
- Continue updating this plan and the traceability matrix after each major testing milestone. 