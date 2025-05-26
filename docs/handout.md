SWEN326 – 2025 Project Handout
Victoria University of Wellington
Project: Developing an Automatic Emergency Braking System (AEBS)
Dr. Stuart Marshall

📅 Timeline
Phase	Dates
Draft Phase	24 Mar – 3 Apr
Team Formation	4 Apr – 8 Apr (midday cutoff)
Project Start	9 Apr
Requirements Clarification	9 Apr – 27 Apr
Group Development	9 Apr – 26 May
Individual Write-up	27 May – 30 May

1. Introduction
This group project focuses on developing a safety-critical software system for the automotive domain. Students must:

Define requirements.

Design and document a system.

Develop a prototype AEBS system.

Ensure traceability from requirements to code and tests.

Follow safety-critical software practices, especially those derived from ISO 26262.

Note: The goal isn't to fully implement a production-ready AEBS, but to learn about applying safety-critical concepts.

2. Problem Overview
Develop an Automotive Emergency Braking System (AEBS) for standard passenger cars.

AEBS responds to detected obstacles.

Manages braking mechanisms.

Maintains vehicle control.

Offers monitoring interface.

2.1 Asking for Clarification
Use the Project One Discussion Forum on Nuku.

Do not email the course coordinator.

Answers on the forum are the official clarifications.

3. The System
3.1 Driver Interface Specifications
Display Alerts: Visual + auditory warnings.

User Controls: Adjust sensitivity/intervention thresholds, activate/deactivate AEBS.

Emergency Indicators: Show braking actions and system readiness.

Keep the UI simple – split-second usability matters.

3.2 Sensor Data Specifications
Sensor Type	Purpose & Format	Frequency
Radar & Lidar	Distance (m) & speed (km/h)	100 ms
Camera	Classify objects visually	50 ms
Wheel Speed	RPM measurement of each wheel	10 ms

Implement redundancy for fault tolerance.

3.3 Control Signals & System Response
Signals sent at least every 50 ms.

Verify brake activation via sensors.

Consider braking successful if deceleration matches expected curve (±5%).

Retry braking twice before alerting driver.

3.4 Sensor Data Simulation
Radar/Lidar: 0.5–200m, simulate weather/object effects.

Camera: Light/weather-based classification errors.

Wheel Speed: 0–250 km/h with deceleration flags.

Implement fault detection, fail-safe mechanisms, and hazard mitigation.

4. Forming Teams
Use ECS team signup.

Team size: 4–6 students.

Sign up individually if needed.

If you don’t register: 0% for the assignment.

Students inactive after signup may be penalized.

5. Resources
5.1 Time
6 hrs/week per student (ideally front-loaded).

Final week = report writing.

5.2 AI Use
Allowed.

Must cite tool + prompts in Appendix A.

5.3 Programming Languages
Java, C, or Rust.

Use Power of Ten coding standards.

6. ISO 26262 Software Process
6.1 Planning
Create a Safety Plan with:

Safety goals and ASIL levels.

Requirements Management.

Verification & Configuration plans.

6.2 Analysis & Design
Use tools like Fault Tree Analysis (FTA).

Create architecture diagrams showing hardware/software integration.

6.3 Development
Follow strict guidelines (e.g., Power of Ten).

Use static analysis tools.

6.4 Integration
Ideally use HIL simulation.

Continuous integration practices encouraged.

Not fully required for this course — a basic simulator will do.

6.5 Verification & Validation
Unit + system tests under normal and fault conditions.

6.6 Documentation
Emphasize traceability between requirements, code, and tests.

7. Tasks
7.1 Group Agreement
Define:

Meeting times, task allocation, communication.

Member availability (hours/week).

Penalties for non-participation.

7.2 Two Software Systems
Core System: AEBS functionality.

Simulation Software: Simulate realistic + hazardous scenarios, redundant sensor data.

7.3 Simulation ≠ ISO 26262
Simulation tool doesn’t need full ISO 26262 compliance.

No need to implement Part 8 tool qualification.

8. Group Assessment
Submit:

GroupID_ProjectPlan.pdf

GroupID_RequirementsTrace.pdf

Optional: GitLab repo link or GroupID_GroupRepository.zip/tar

If GitLab is used: add user stuart as a developer.

9. Report (Individual)
A personal critique of your team’s work.

9.1 Format
Max 8 pages (excl. appendices).

12pt, single column.

Submit as: StudentID_report.pdf

Include:

Full Name

Student ID

Group ID

Sections:

Documentation

Code

Tests

Infrastructure

Process

Improvements

9.2 Coverage
Focus on a few significant insights — positive or negative — supported with evidence.

9.3 Appendices
Appendix A: AI usage + prompts.

Appendix B: Your contribution & time breakdown.

10. Grading (30% Total)
Component	Weight
Group Submission	15%
Individual Report	15%

10.1 Critique Scoring (0–5 Scale)
0.0: No effort

1.0: Satisfactory

2.0: Excellent

2.5: Outstanding

10.2 Effort Multiplier (×0–1.0)
Scales from 0 (no effort) to 1.0 (committed)

10.3 Example
If critique scores = 11/15, effort = 0.66:
Total = (11 + individual section scores) × 0.66

11. Submission
Group Work
Due: 11:59pm, Mon 26 May
Group Submission Portal

Individual Report
Due: 11:59pm, Fri 31 May
Report Submission Portal

Late Penalty
-10% per day

Requests must be made before due date

