# Test Plan
**Course:** Diseño y Pruebas (Grado en Ingeniería del Software, Universidad de Sevilla)  
**Academic year:** 2025/2026
**Group:** LI-01
**Project Name:** Pocket Imperium  
**Repository:** https://github.com/gii-is-DP1/dp1-2025-2026-li-1/
**Members (máx. 6):**
Kim Sacher (kimsac@alum.us.es
Luc Henry Hirte (luchir@alum.es.us)
Fabian Baus (fabbau@alum.es.us)
Anca Stanoev (ancsta@alum.us.es)
Tyler Kelsey (not existing)
## 1. Introduction

This document describes the test plan for the Game **Pocket Imperium** developed within the course **Design and Testing 1** by group **LI-01**.  
The objective of this test plan is to ensure that the developed software meets the requirements specified in the user stories and that the necessary tests have been carried out to validate its functionality.

## 2. Scope

The scope of this test plan includes:

- Unit tests.
    - Backend unit tests, including service and repository tests.
    - Controller tests executed using JUnit and MockMvc.
- Integration tests.
    - Integration tests for critical business logic, especially the core game functionality (Perform Phase)
  
## 3. Testing Strategy

### 3.1 Types of Tests

#### 3.1.1 Unit Tests
Unit tests will be performed to verify the correct operation of individual software components.  
Automated testing tools such as JUnit and Mockito are used to isolate dependencies.

#### 3.1.2 Integration Tests
Integration tests will focus on evaluating the interaction between the different system modules or components.  
We will perform them at the API level, testing our Spring controllers.

## 4. Testing Tools and Environment

### 4.1 Tools
- **Maven**: Dependency management and test execution.
- **JUnit**: Framework for unit testing.
- **Jacoco**: Generates code coverage reports. When running the `maven install` command, the coverage report is copied to the subfolder `/docs/deliverables/D3/coverage` in the repository (it can be viewed by opening the `index.html` file in that directory).
- **Allure**: Generates reports showing the status of the latest test executions. It allows grouping tests by module/epic and feature. When running the `maven install` command, the status report is copied to the subfolder `/docs/deliverables/D3/status` (viewable via `index.html` in that directory).
- **Mockito**: For mocking dependencies in unit tests.
- **AssertJ**: For fluent assertions.
- **GitHub Actions**: To create an automated testing pipeline.


### 4.2 Testing Environment
Tests will be executed in the development environment and in the test environment of the continuous integration server via GitHub Actions.

**Pipeline Configuration**: We have established a CI pipeline `.github/workflows/automated_testing.yaml` designed to automatically run all unit and integration tests to ensure code quality and functionality of new commits. This is simply being done by running the `maven install` command. This workflow can be extended to also include static scanning for vulnerabilities and code quality.
- **Intended Behavior**: The pipeline is designed to trigger on every Pull Request (PR) to the main branch.
- **Current Configuration**: To conserve GitHub Actions minutes during the initial development phase, the trigger is currently set to workflow_dispatch (manual trigger). In a production environment this would be set to pull_request to branch main or every push to main.

## 5. Test Planning

### 5.1 Test Status and Traceability by Module and Epic
The test status report (including traceability to modules and epics/user stories) can be found [here](
https://gii-is-dp1.github.io/group-project-seed/deliverables/D3/status/#behaviors).

### 5.2 Test Coverage
The test coverage report can be accessed [here](
https://gii-is-dp1.github.io/group-project-seed/deliverables/D3/coverage/).

| User Story                                                                                                  | Test Class                                        | Description                                                                                                                                         | Status | Type                     |
|:------------------------------------------------------------------------------------------------------------|:--------------------------------------------------|:----------------------------------------------------------------------------------------------------------------------------------------------------|:---|:-------------------------|
| [HU-01: Edit Profile](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/62)                           | `UserControllerTests`                             | Verifies `shouldUpdateUser`. Tests that user details can be modified and saved via the API.                                                         | Implemented | Integration (Controller) |
| [HU-02: User Login](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/63)                             | `AuthControllerTests`                             | Verifies `shouldAuthenticateUser` and `shouldValidateToken`. Ensures JWT generation and credential validation.                                      | Implemented | Integration (Controller) |
| [HU-03: User Logout](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/64)                            | `AuthControllerTests`                             | No tests for logout functionality.                                                                                                                  | Planned | Integration (Controller) |
| [HU-04: Create Game Session](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/65)                    | `MatchServiceTests`                               | Verifies `shouldSaveMatch` and `startMatchCorrect`. Tests the creation and persistence of a match entity.                                           | Implemented | Unit (Service)           |
| [HU-05: Join Game Session](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/66)                      | `MatchServiceTests`                               | Verifies `successfullyJoinMatchAfterValidation` and `joinMatchWithWrongPassword`. Checks lobby logic and password protection.                       | Implemented | Unit (Service)           |
| [HU-06: Choose Card Order](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/67)                      | `MatchServiceTests`                               | Verifies `submitPlanWithValidCommands` and `submitPlanWithInvalidCommands`. Ensures players can submit plans and inputs are validated.              | Implemented | Unit (Service)           |
| [HU-07: Manage Turn Actions](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/68)                    | `BoardServiceTests` & `MatchServiceExterminateIT` | Validates `placeExpandShips`, `placeExploreShips` (Move), and `performStepExterminate` (Battle). Covers the core "Plan-Perform" loop.               | Implemented | Integration (Service)    |
| [HU-08: View Game State](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/69)                        | `MatchServiceTests`                               | Verifies `GetMatchTests`. Ensures the system returns the correct match object and board state to the requesting player.                             | Implemented | Unit (Service)           |
| [HU-09: Spectator Mode](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/70)                         | `MatchServiceTests`                               | No tests for spectator mode.                                                                                                                        | Planned | Unit (Service)           |
| [HU-10: Friend Management](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/71)                      | `FriendServiceTests`                              | Verifies `shouldSendFriendRequest`, `shouldAcceptFriendRequest`, and `shouldReturnFriendsList`. Covers the entire friendship lifecycle.             | Implemented | Unit (Service)           |
| [HU-11: Game Invitations](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/72)                       | `FriendServiceTests`                              | No tests for game invitations.                                                                                                                      | Planned | Unit (Service)           |
| [HU-12: View Statistics](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/73)                        | `UserServiceTests`                                | No tests for statistics calculation.                                                                                                                | Planned | Unit (Service)           |
| [HU-13: View Global Rankings](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/74)                   | `UserServiceTests`                                | No tests for global rankings.                                                                                                                       | Planned | Unit (Service)           |
| [HU-14: Achievements Display](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/75)                   | `UserServiceTests`                                | No tests for achievement display logic.                                                                                                             | Planned | Unit (Service)           |
| [HU-15: Admin: User Management](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/76)                 | `UserControllerTests`                             | Verifies `shouldDeleteOtherUser` and `shouldFindAll`. Ensures Admins can view and remove users.                                                     | Implemented | Integration (Controller) |
| [HU-16: Admin: Achievement Criteria Management](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/77) | `UserControllerTests`                             | No tests for achievement criteria management.                                                                                                       | Planned | Integration (Controller) |
| [HU-17: Parallel Games Support](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/78)                 | `MatchServiceTests`                               | No tests for parallel game concurrency.                                                                                                             | Planned | Unit (Service)           |
| [HU-18: Game End Detection](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/79)                     | `MatchServiceExploitIT`                           | Verifies `exploitFlow_shouldEndGameEarlyIfShipsAreEliminated`. Tests the detection of elimination conditions and transitioning to `FINISHED` phase. | Implemented | Integration (Service)    |
| [HU-19: Notifications](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/80)                          | `ChatServiceTests`                                | No tests for system notifications.                                                                                                                  | Planned | Unit (Service)           |
| [HU-20: Game History](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/81)                           | `MatchServiceTests`                               | No tests for game history archiving.                                                                                                                | Planned | Unit (Service)           |
| [HU-21: User Registration](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/120)                     | `AuthControllerTests`                             | Verifies `shouldRegisterUser`. Tests that a new user can successfully create an account with valid data.                                            | Implemented | Integration (Controller) |
| [HU-22: In-Game and Global Chat](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/121)               | `ChatControllerTests`                             | Verifies `testSendGlobalMessage` and `testSendPrivateMessage`. Ensures players can exchange messages in real-time.                                  | Implemented | Integration (Controller) |
| [HU-23: Initial Ship Placement](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/122)                | `BoardServiceTests`                               | Verifies `testPlaceInitialShips`. Ensures valid starting positions and unit counts before the main game loop begins.                                | Implemented | Integration (Service)    |
| [HU-24: Lobby Management](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/123)                      | `MatchServiceTests`                               | Verifies `exitMatchRemovesPlayer` and `removePlayerRemovesPlayer`. Validates logic for players leaving and hosts kicking users.                     | Implemented | Unit (Service)           |
| [HU-25: Exploit Phase](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/124)                         | `MatchServiceExploitIT`                           | Verifies `exploitFlow_shouldProcessSustainSelectScore...`. Tests the specific logic for ship sustenance limits and scoring calculations.            | Implemented | Integration (Service)    |
| [HU-26: Expand Phase](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/155)                          | `ExpandTests`                                     | Verifies `ExpandStrategy` action, tests the specific ship placement and validation logic for the expand action.                                     | Implemented | Unit Tests               |
| [HU-27: Explore Phase](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/156)                         | `ExploreTests`                                    | Verifies `ExploreStrategy` action, tests the specific ship placement and validation logic for the explore action.                                   | Implemented | Unit Tests               |
| [HU-28: Exterminate Phase](https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/157)                     | `MatchServiceExploitIT`                           | Verifies `ExterminateStrategy` action, tests the specific ship placement and validation logic for the expand action.                                | Implemented | Unit Tests               |

## 6. Acceptance Criteria
- All unit tests must pass successfully before the final delivery of the project.
- A pipeline must be established to automatically run tests upon pull requests, to ensure only working code is pushed to the repository.
- Code coverage must be at least 70%.
- There must be no critical failures in integration tests or core functionality.

## 7. Conclusion

This test plan establishes the structure and criteria necessary to ensure the quality of Pocket Imperium. The tests implemented cover the critical business rules of the game (Actions, Phases, and Scoring) as well as the User management system. While some auxiliary features (Achievements, Rankings) have partial test coverage via their parent entities, the core gameplay loop is heavily tested via both Unit and Integration strategies.
