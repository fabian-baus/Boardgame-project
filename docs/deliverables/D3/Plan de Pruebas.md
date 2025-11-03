# Test Plan

**Course:** Design and Testing (Bachelor’s Degree in Software Engineering, University of Seville)  
**Academic Year:** <!-- e.g., 2025/2026 -->  
**Group/Team:** <!-- e.g., L4-03 Team 33 -->  
**Project Name:** <!-- e.g., Petris -->  
**Repository:** <!-- repo URL -->  
**Members (max. 6):** <!-- Full Name (US-Id / @us.es email) -->

## 1. Introduction

This document describes the test plan for the **[Project Name]** project developed within the course **Design and Testing 1** by group **LX-XY**.  
The objective of this test plan is to ensure that the developed software meets the requirements specified in the user stories and that the necessary tests have been carried out to validate its functionality.

## 2. Scope

The scope of this test plan includes:

- Unit tests.
    - Backend unit tests, including service and repository tests.
    - Frontend unit tests: testing the JavaScript functions created in the frontend.
    - User interface unit tests: testing the UI of our frontend components.
- Integration tests. In our case, mainly controller tests that will also be executed using JUnit.

## 3. Testing Strategy

### 3.1 Types of Tests

#### 3.1.1 Unit Tests
Unit tests will be performed to verify the correct operation of individual software components.  
Automated testing tools such as **JUnit** for backend and **Jest** for frontend will be used.

#### 3.1.2 Integration Tests
Integration tests will focus on evaluating the interaction between the different system modules or components.  
We will perform them at the API level, testing our Spring controllers.

## 4. Testing Tools and Environment

### 4.1 Tools
- **Maven**: Dependency management and test execution.
- **JUnit**: Framework for unit testing.
- **Jacoco**: Generates code coverage reports. When running the `maven install` command, the coverage report is copied to the subfolder `/docs/deliverables/D3/coverage` in the repository (it can be viewed by opening the `index.html` file in that directory).
- **Allure**: Generates reports showing the status of the latest test executions. It allows grouping tests by module/epic and feature. When running the `maven install` command, the status report is copied to the subfolder `/docs/deliverables/D3/status` (viewable via `index.html` in that directory).
- **Jest**: Framework for unit testing in JavaScript.
- **React-test**: Library for creating unit tests for React components.

### 4.2 Testing Environment
Tests will be executed in the development environment and, eventually, in the test environment of the continuous integration server.

## 5. Test Planning

### 5.1 Test Status and Traceability by Module and Epic
The test status report (including traceability to modules and epics/user stories) can be found [here](
https://gii-is-dp1.github.io/group-project-seed/deliverables/D3/status/#behaviors).

### 5.2 Test Coverage
The test coverage report can be accessed [here](
https://gii-is-dp1.github.io/group-project-seed/deliverables/D3/coverage/).

*Important note for students:*  
Before submitting the project, you must modify the URLs so that they are linked to your specific project repository.  
Currently, they point to the _gii-is-DP1/group-project-seed_ repository.

| User Story | Test | Description | Status | Type |
|-------------|------|-------------|--------|------|
| [HU-02: User Login](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/63) | UT-01: LoginControllerTest | Verifies that a player can log in successfully with valid credentials and sees an error for invalid ones. | Planned | Backend unit test (controller) |
| [HU-04: Create Game Session](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/65) | UT-02: GameSessionServiceTest | Ensures that creating a new game session generates a unique code and initializes the lobby correctly. | Planned | Backend integration test (service + repository) |
| [HU-05: Join Game Session](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/66) | UT-03: JoinSessionControllerTest | Checks that a player can join an existing session and that all participants see the updated lobby. | Planned | Backend unit test (controller) |
| [HU-07: Manage Turn Actions](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/68) | UT-04: GameActionServiceTest | Validates that player actions are processed in the correct order and the game state updates properly. | Planned | Backend unit test (game logic) |
| [HU-18: Game End Detection](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/79) | UT-05: GameEndLogicTest | Tests that the system detects when the game has ended and triggers scoring and result display. | Planned | Backend unit test (rules logic) |
## 6. Acceptance Criteria

- All unit tests must pass successfully before the final delivery of the project.
- Code coverage must be at least 70%.
- There must be no critical failures in integration tests or core functionality.

## 7. Conclusion

This test plan establishes the structure and criteria necessary to ensure the quality of the developed software.  
It is the responsibility of the development and testing team to follow this plan to guarantee the delivery of a functional and error-free product.
