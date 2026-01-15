# System Design Document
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



## Introduction

The objective of this project is to implement a web-based multiplayer game that reproduces the original tabletop experience while maintaining scalability and a clear, layered software architecture. Players can register, authenticate, create or join matches, and play asynchronously through a simple and responsive interface.

A typical match involves three players, lasts around 45 minutes, and ends when all systems are controlled or a set number of rounds is reached. The winner is determined by the total score based on controlled sectors and achievements.

This document describes the system’s design, including its domain model, architectural layers, component decomposition, and key design decisions that guided the implementation.

[Video explaining the rules of our game](https://www.youtube.com/watch?v=938qium71ec)

## UML Diagram(s):

### Domain/Design Diagram

This section presents the **final domain and design model** for our project.  
The diagram reflects the classes, associations, multiplicities, attribute constraints, enumerations, exceptions, and validators implemented in the system.  

It is **based on the conceptual model** from our requirements document but extended to include:
- Navigability and cardinality of all associations.  
- Attribute types and key constraints.  
- Technology-specific base entities (`BaseEntity`, `NamedEntity`, etc.).  
- Validators with explicit `<<validates>>` dependencies.  
- Logical exception relationships showing where errors may originate.  

The model has been **verified against the database schema**, ensuring that every class and relationship shown corresponds to actual persisted entities or validated DTOs.

![Domain Design Diagram](../../diagrams/DomainModelFinal.png)

## Layer Diagram (including Controllers, Services and Repositories)

The following UML diagram represents the layered architecture of the system.  
It is divided into three horizontal layers: **Presentation**, **Service**, and **Repository**.  
The **Presentation Layer** contains the controllers and frontend views responsible for managing HTTP requests and user interaction.  
The **Service Layer** encapsulates the business logic and coordinates between the controllers and repositories, while the **Repository Layer** handles all data access and database operations.  

Additionally, cross-cutting infrastructure components such as `AuthTokenFilter` (responsible for authentication filtering) and `MessageResponse` (used for consistent exception handling) are represented separately to illustrate their supporting role across layers.  
This structure ensures a clear separation of concerns, promotes maintainability, and allows each layer to evolve independently while maintaining consistent communication between them.

![Layer Diagram](../../diagrams/LayerDiagramFinal.png)

## Decomposition of the game board mockups into components

In this section we will process the game board mockup (or mockups if the board changes in the different phases of the game). We will label the areas of each of the screens to identify components to implement. For each mockup, the component hierarchy tree will be specified, as well as, for each component, the state it needs to maintain, the API calls it must perform, and the global configuration parameters we consider each specific component needs to use.
For example, for the user metrics visualization screen in a hypothetical social game module:

![Game Dashboard](../../../src/main/resources/images/Game_dashboard.png)

 App – Main component of the application

Game Dashboard - Main component of this mockup. Defines the onSubmit functions for the action cards and returns the page to the App component.
$\color{red}{\textsf{NavBar – Navigation bar at the top}}$

$\color{blue}{\textsf{[ NavButton ]. Displays a navigation button with an associated textual description.}}$

$\color{white}{\textsf{Header - Displays the Header of the current page}}$

$\color{purple}{\textsf{ActionCardTable – In this component the action cards will be displayed in seperate columns. There will be one row for creating a game and one for joining an existing game.}}$

$\color{magenta}{\textsf{[ ActionCard ] – Displays an action card. Needs to maintain the states for hovering the card and button, so the card and button expand when hovered. Uses configured functions from the Main Container to handle navigation on submit of the buttons.}}$


![Game Dashboard](../../../src/main/resources/images/Profile.png)

App – Main component of the application

$\color{red}{\textsf{NavBar – Navigation bar at the top}}$

$\color{blue}{\textsf{[ NavButton ]. Displays a navigation button with an associated textual description.}}$

$\color{magenta}{\textsf{ProfileCard - Main component of this mockup. Defines the onSubmit functions for the saving changes, discarding changes and editing the profile picture and returns the page built of the components to the App component. It handles the user State and for that performs and api call to get the user. It also defines the functions to save changes on profile information and profile picture and passes them down. It contains one big profile Card that contains to the left a row with the profile picture and editing options. On the right row it contains in the upper columns user information and in the lower column the most important user statistics. }}$

$\color{yellow}{\textsf{ProfileStatistics – This Card contains a List with Profile Statistics. It performs an api call to the statistics endpoint to get the necessary inforamtion.}}$

$\color{black}{\textsf{[ StatisticsItem ] – Displays one of the three main statistics (Games Played, Win Rate and Total Score). These props are passed down from the profileStatistics Component.}}$

$\color{purple}{\textsf{[ ProfileInformation ] – This card contains Information about the user, specifically the immutable username and the mutable email-adress, age and nationality, which are displayed in an editable list. This information gets passed down from the Main Component that handles the user state. It has a button to save changes and needs to manage a state that decides whether the user is editing or not and thus enable or disable editing in the list items. To save the changes it makes an api call via a fucntion that is passed down from the Main Component.}}$

$\color{white}{\textsf{[ InformationItem ] – This item contains the information and gets the editing state form the Profile Component. If editing is enabled, every item except username can be edited otherwise editing is disabled.}}$

$\color{darkred}{\textsf{[ ProfileSidebar ] – This sidebar displays the profile picture as well as username and role of the player. This information gets passed down from the main component. It also contains a button to edit the profile picture.}}$

![Game Dashboard](../../../src/main/resources/images/Game_Lobby.png)

App – Main component of the application

GameLobby - Main component of this mockup. Performs an api call to get the game information from the backend and handles the match state. Defines the page with header, a player card list and two button rows below. Passes the functions to kick players, delete, exit or start a game down and returns the rendered page.

$\color{red}{\textsf{NavBar – Navigation bar at the top}}$

$\color{blue}{\textsf{[ NavButton ]. Displays a navigation button with an associated textual description.}}$

$\color{white}{\textsf{Header - Displays the match name and the number of missing players. This information is passed down from the Main Component.}}$

$\color{green}{\textsf{ProfileCardTable – Returns a table of playercards that contain the player information. Contains at maximum 3 playercards. Information about the current players is passed down from the main Component.}}$

$\color{magenta}{\textsf{[ ProfileCardItem ] – Defines a playercard that contains and displays the profile picture, the username and the kind of player (host/player). Displays a remove player button if the player logged-in is the host of the game. The information needed as well as the function to kick a player from a match is passed down. Handles the state if a mouse enters the card to enhance visuals.}}$

$\color{purple}{\textsf{ Startbutton  – Displays a button to start the match. If the logged-in user is the host it displays a startbutton, that is disabled until 3 players are in the lobby, for all other players it just renders a paragraph saying "waiting for host to start the game". The function to start a game as well as the user information and the logged-in user information is passed down from the main component. }}$

$\color{green}{\textsf{ Footer  – Displays a table with two rows, containing either a button to leave the lobby or the game.}}$

$\color{darkblue}{\textsf{[ FooterRowItem ] – Displays a button with functionality that is passed down. It is either a button to leave the lobby and return to the matchlist, without leaving the game or to leave/delete the game. The button to delete the game is only shown if the logged-in user is the host of the game. All functionality like user information and functions to leave the lobby and match are passed down.}}$

![Game Dashboard](../../../src/main/resources/images/Game_Initial.png)

App – Main component of the application

GamePlayingContainer - Main component of this mockup. It is the supercomponent throughout the game and displays the game board as well as different right hand components, depending on the phase of the game. It defines the functions to pass down to its subcomponent and handles fetching the sector templates and the match information from the backend. The match information is stored in a state which is also being passed down to its children.

InitialView - Receives all functionality passed down by GamePlayingContainer and passes it on to its children to aggregate it as a card and returns this whole card.

$\color{red}{\textsf{NavBar – Navigation bar at the top}}$

$\color{blue}{\textsf{[ NavButton ]. Displays a navigation button with an associated textual description.}}$

$\color{white}{\textsf{Header - Displays the match name and the current phase. This information is passed down from GamePlayingContainer.}}$

$\color{magenta}{\textsf{DistributeActionCard – Is displayed during the initial ship-distribution phase. Shows a Card that has a button to finish the turn. This button is disabled unless 2 ships were placed and does not show if it is not the logged-in users turn. The function that is executed on submit of this button is being passed down from GamePlayingContainer.}}$

$\color{purple}{\textsf{BoardCard – Shows the current State including all hexes, placed ships and systems of the board, which is being passed down as game state from GamePlayingContainer. All hexes have coordinates, so the game state can be updated accordingly when players place ships. Each hex should therefore be a button that, on submit displays a ship that has been placed. The logic to propagate placements is also being passed down from GamePlayingContainer. }}$

$\color{green}{\textsf{[ Hex ] –  Each hex of the board is clickable to add ships to it. Functionality to save ship placement is being passed down.}}$

![Game Dashboard](../../../src/main/resources/images/Game_Plan.png)

App – Main component of the application

GamePlayingContainer - Main component of this mockup. It is the supercomponent throughout the game and displays the game board as well as different right hand components, depending on the phase of the game. It defines the functions to pass down to its subcomponent and handles fetching the sector templates and the match information from the backend. The match information is stored in a state which is also being passed down to its children.

PlanView - Receives all functionality passed down by GamePlayingContainer and passes it on to its children to aggregate it as a card and returns this whole card.

$\color{red}{\textsf{NavBar – Navigation bar at the top}}$

$\color{blue}{\textsf{[ NavButton ]. Displays a navigation button with an associated textual description.}}$

$\color{magenta}{\textsf{Header - Displays the current round of the game as well as the current phase of the game. This information is passed down via the game state of GamePlayingContainer. }}$

🟪 CommandBoard – Displays all available cards as well as the selected card order. Once the command order is selected the two buttons to either reset or submit the command order are enabled. The functionality to submit the plan is being passed down from game view. It manages a state to store the order of the chosen cards.

$\color{purple}{\textsf{[ CommandCard ] – Displays a Card with different text that can be chosen by the player.}}$

🟧 [ Selected Order ] – Displays the currently chosen order. Receives a state from CommandBoard to keep the order of the cards. Includes the description of each chosen command as well as buttons on the right to move commands up, down and remove them from the selected commands.

🟦 ButtonRow  – Contains a button to reset and submit a selected command order. The buttons are disabled if a plan has already been submitted, the submit button is furthermore disabled if not 3 cards were chosen. The information (logged in user, previously submitted plans, functionality for submit button) to perform these checks is being passed down. After submitting a plan a player needs to wait for the rest to submit their plans.

$\color{white}{\textsf{BoardCard – Shows the current State including all hexes, placed ships and systems of the board, which is being passed down as game state from GamePlayingContainer. All hexes have coordinates, so the game state can be updated accordingly when players place ships. Each hex should therefore be a button that, on submit displays a ship that has been placed. The logic to propagate placements is also being passed down from GamePlayingContainer. After all plans have been submitted, players are chosen according to the rules to move, add or remove ships from the board.}}$

$\color{green}{\textsf{[ Hex ] –  Each hex of the board is clickable to add ships to it. Functionality to save ship placement is being passed down.}}$

![Game Dashboard](../../../src/main/resources/images/Game_End.png)

App – Main component of the application

GamePlayingContainer - Main component of this mockup. It is the supercomponent throughout the game and displays the game board as well as different right hand components, depending on the phase of the game. It defines the functions to pass down to its subcomponent and handles fetching the sector templates and the match information from the backend. The match information is stored in a state which is also being passed down to its children. At the end of the game it displays the EndView.

EndView - Receives all functionality passed down by GamePlayingContainer and passes it on to its children to aggregate it as a page and returns this whole card.

$\color{orange}{\textsf{NavBar – Navigation bar at the top}}$

$\color{blue}{\textsf{[ NavButton ]. Displays a navigation button with an associated textual description.}}$

$\color{white}{\textsf{Ranking - Displays 3 cards with the positioning of each player. The information is passed down via the game state.}}$

$\color{magenta}{\textsf{ButtonRow – Displays two rows with a button each. One button to play again, which would add the same players in a lobby again if all players press this button and one button to start a new game. This functionality is passed down from GamePlayingContainer.}}$

$\color{red}{\textsf{StatisticsCard – Shows a Statistics card, containing for one the duration of the match and 3 additional cards displaying the sectors lost and conquered of each player.}}$

$\color{green}{\textsf{[ TimeCard ] –  Displays a card that shows the time of the game played. The game information is passed town from the main component.}}$

$\color{blue}{\textsf{[ PlayerCard ] –  Displays a card for each player that participated in the game and the sectors conquered and lost for each one. It also displays the winner and the fastest and slowest player. The necessary information is also being passed down via the game state from gameView. }}$


## Design and Architectural Patterns Applied

### **Pattern: Layered Architecture**
**Type:** Architectural

**Application Context**
Applied throughout the backend to organize the system into **Controller**, **Service**, and **Repository** layers. Each layer has a clearly defined responsibility, ensuring separation of concerns and maintainable code.

**Classes or packages created**
`controllers`, `services`, and `repositories` packages (e.g., `AuthController`, `MatchService`, `UserRepository`).

**Advantages achieved by applying the pattern**
Improves maintainability and scalability by isolating logic in distinct layers, facilitating testing and allowing changes in one layer without affecting others.

---

### **Pattern: Model-View-Controller (MVC)**
**Type:** Architectural

**Application Context**
Applied in applications with user interfaces to enforce a separation of concerns. It divides the application into three interconnected components: the Model (manages data and business logic), the View (the UI that displays the data), and the Controller (handles user input and updates the Model or View).

**Classes or packages created**
e.g. `GamePlayingContainer`, `GameController`, `MatchService`

**Advantages achieved by applying the pattern**
Improves maintainability and testing by clearly separating logic. It allows multiple Views to be created for the same Model (e.g., a web view and a mobile app view) and enables different teams to work on the UI and business logic in parallel.

---

### **Pattern: Dependency Injection**
**Type:** Design

**Application Context**
Implemented using **Spring Boot’s dependency injection mechanism** (`@Service`, `@Repository`, `@Autowired`). It automatically provides components where needed, reducing manual instantiation.

**Classes or packages created**
All service and repository classes, such as `FriendService`, `MatchService`, `UserRepository`, and `AchievementRepository`.

**Advantages achieved by applying the pattern**
Promotes loose coupling, simplifies testing, and enhances modularity by allowing components to be easily replaced or mocked.

---

### **Pattern: Data Transfer Object (DTO)**
**Type:** Design

**Application Context**
Used to transfer data between backend and frontend while hiding internal entity structures. DTOs ensure a clean interface between layers and prevent exposing sensitive information.

**Classes or packages created**
`GameDto`, `MatchDto`, `JwtResponse`, `SignupRequest`, and `LoginRequest` inside the `dto` or `request` package.

**Advantages achieved by applying the pattern**
Improves security and flexibility by decoupling internal domain entities from external data representations, allowing tailored API responses.

---

### **Pattern: Builder Pattern**
**Type:** Design (Creational)

**Application Context**
Used to encapsulate the complex construction logic of the game board. The board requires loading templates, shuffling sectors, creating hexes, and setting up adjacency, which is too complex for a simple constructor.

**Classes or packages created**
`BoardBuilder`

**Advantages achieved by applying the pattern**
Separates the construction of the complex `Match` board from its representation. It allows the game creation logic to be readable and ensures the board is always in a valid state before the match starts.

---

### **Pattern: Strategy Pattern**
**Type:** Design (Behavioral)

**Application Context**
Used to handle the different logic for game commands (`EXPAND`, `EXPLORE`, `EXTERMINATE`). Instead of a massive conditional block, each command has its own class encapsulating its rules.

**Classes or packages created**
`CommandExecution` interface, `ExpandStrategy`, `ExploreStrategy`, `ExterminateStrategy`.

**Advantages achieved by applying the pattern**
Enables the Open/Closed Principle. We can add new command types or modify the rules of combat without risking bugs in the movement logic.

---

### **Pattern: State Pattern**
**Type:** Design (Behavioral)

**Application Context**
Used to manage the game's lifecycle (`LOBBY` → `PLAN` → `PERFORM` → `EXPLOIT`). It enforces rules about what actions are allowed in each phase.

**Classes or packages created**
`MatchState` interface, `LobbyState`, `PlanState`, `PerformState`, `ExploitSustainState`, etc.

**Advantages achieved by applying the pattern**
Eliminates complex `if-else` chains in the Service layer. Makes the system "safe by default" because actions not implemented in the current state automatically throw exceptions.

---

### **Pattern: Simple Factory**
**Type:** Design (Creational)

**Application Context**
Used to encapsulate the logic of instantiating the correct `MatchState` implementation based on the `GamePhase` enum.

**Classes or packages created**
`MatchStateFactory`

**Advantages achieved by applying the pattern**
Decouples the `MatchService` from the concrete state classes. Centralizes the state creation logic in one place.

---

## Design Decisions
_In this section we will describe the design decisions that have been made throughout the application development that go beyond the mere application of design or architectural patterns._  

 
### Decision 1: Use of a layered architecture (Controller–Service–Repository)
#### Problem Description
To manage code complexity and promote scalability, we needed to decide how to structure the backend modules (controllers, services, repositories). Some early prototypes mixed persistence logic directly in controllers.

#### Evaluated solution alternatives:  
Alternative 1.a: Implement controllers that directly access the repository layer.
Advantages: Simple and fast for small applications.
Disadvantages: Violates separation of concerns, hard to test, and difficult to maintain.

Alternative 1.b: Introduce a service layer to encapsulate business logic, ensuring that controllers only handle HTTP communication.
Advantages: Clear separation between API, logic, and persistence; easier testing and reuse of logic.
Disadvantages: Slightly more boilerplate code.

#### Justification of the adopted solution:

We chose Alternative 1.b, adding a dedicated service layer. This enables unit testing of services without controllers and supports future scalability (e.g., adding caching, validation, or asynchronous operations).

### Decision 2: Template System for Sector Generation
Problem description:

In Pocket Imperium, the central and outer sectors have predefined layouts (system types, starting positions, etc.). We needed a way to generate these sectors consistently at game initialization without hardcoding their structures.

#### Evaluated solution alternatives:

Alternative 2.a: Hardcode all sector layouts in code.
Advantages: Fast to implement.
Disadvantages: Difficult to modify or reuse; not scalable.

Alternative 2.b: Create Sector Template entities with metadata for system types and hex layouts, loaded from configuration or the database.
Advantages: Reusable templates, easy to extend with new maps.
Disadvantages: Requires more setup.

#### Justification of the adopted solution:

We chose Alternative 2.b, defining SectorTemplate entities that describe the hex layout, system distribution, and coordinates.
During game initialization, the backend instantiates actual Sector objects based on these templates.
This approach allows custom maps and facilitates future expansions with new sector types or random generation.

### Design Decision 3: User Profile Data Structure
#### Problem description:

User profiles must persist across games, storing statistics like total victories, defeats, and ELO rating. We needed a structure that allows easy updates after each match without redundancy.

#### Evaluated solution alternatives:

Alternative 3.a: Store minimal data (username, password) and compute statistics on demand.
Advantages: Simpler data model.
Disadvantages: Requires expensive queries across match history.

Alternative 3.b: Maintain a UserProfile entity linked to a UserAccount, storing aggregated statistics updated after each game.
Advantages: Fast lookups, easier to show leaderboards.
Disadvantages: Requires updates after every match.

#### Justification of the adopted solution:

We implemented Alternative 3.b, introducing a UserProfile entity linked 1:1 with User.
The profile includes fields for matches played, victories, defeats, and average ranking. After each completed game, the backend updates these aggregates via the ProfileService.

### Decision 4: Player–Game Relationship
#### Problem description:

Each player can participate in multiple games, but each game must maintain references to its participants for synchronization and scoring.

#### Evaluated solution alternatives:

Alternative 4.a: Store user IDs directly within the Game entity.
Advantages: Simple schema.
Disadvantages: Limits flexibility for player-specific data in each match.

Alternative 4.b: Introduce a PlayerInGame join entity linking User and Game, storing game-specific information.
Advantages: Supports per-game customization and clear relationships.
Disadvantages: Slightly more complex schema.

#### Justification of the adopted solution:

We implemented Alternative 4.b, defining a PlayerInGame entity with references to both User and Game.
This design allows tracking player state, command choices, and final results individually, simplifying synchronization and scoring logic during turn resolution.

## Decision 5: Use of Builder Pattern for Board Generation

### Problem Description

The game board in Pocket Imperium is complex. It consists of multiple Sector entities, each containing 4-6 Hex entities (some are Systems, some Empty), which in turn have coordinates, levels, and adjacency relationships. Creating a valid Match with a fully populated board involves a complex sequence of instantiation and linking that varies based on player count or map size.

### Evaluated solution alternatives:

### Alternative 5.a: Telescoping Constructors or Large Initialization Methods.

Advantages: No extra classes needed.

Disadvantages: Code becomes unreadable and error-prone. Passing many parameters (e.g., sector lists, player counts, template configs) to a constructor is messy. Hard to ensure the board is in a valid state after construction.

### Alternative 5.b: Builder Pattern (BoardBuilder).

Advantages: Encapsulates the construction logic. Allows step-by-step creation of the board. Separates the representation of the board from the logic of creating it.

Disadvantages: Introduces an extra class.

### Justification of the adopted solution:

We adopted Alternative 5.b. A BoardBuilder constructs the board step-by-step.

It loads SectorTemplates.

It instantiates BoardSector and BoardHex entities.

It sets coordinates and establishes adjacency links between hexes.

It assigns initial ownership where applicable. This ensures that when a Match is saved, the board is guaranteed to be structurally complete and valid, keeping the Match entity code clean.

## Decision 6: Strategy Pattern for Command Resolution

### Problem Description

During the Perform phase, players execute commands: Expand, Explore, or Exterminate. Each command has unique logic, validation rules, and effects on the board state. Hardcoding all this logic into a single resolving method would violate the Single Responsibility Principle.

### Evaluated solution alternatives:

Alternative 6.a: Single resolveCommand() method.

Advantages: All logic in one place.

Disadvantages: Violates Open/Closed principle. The method becomes huge and complex.

Alternative 6.b: Strategy Pattern (CommandStrategy).

Advantages: Defines a common interface CommandStrategy with a method execute(Match match, Player player, ActionDto action). Concrete implementations (ExpandStrategy, ExploreStrategy) handle specific logic.

Disadvantages: Requires interface definition and dependency injection of strategies.

Alternative 6.c: Calling different methods with each controller.

Advantages: Split the command logic into multiple methods

Disadvantages: Logic very decentralized split, very equal to a big if else statement.

We adopted Alternative 6.b. We have distinct logic paths (Strategies) for each command type. When the game engine processes the turn order, it identifies the command type and delegates execution to the specific Implementation of the CommandStrategy. This makes testing specific actions much easier and allows us to tweak the rules of one command without breaking the others. 

### Decision 7: State Pattern for Game Flow Management
#### Problem Description
The game has a complex lifecycle with distinct phases: `LOBBY` → `INITIAL_PLACING` → `PLAN` → `PERFORM` → `EXPLOIT` (with sub-phases `SUSTAIN`, `SELECT`, `SCORE`). Handling the rules for valid actions in each phase resulted in repeated phase checks inside the Service layer.

#### Evaluated solution alternatives:
**Alternative 7.a:** Conditional Logic in and many validations in Service(Guard Clauses).
    Advantages: Keeps logic centralized in one file.
    Disadvantages: Results in a "God Class" Service. High risk of bugs where an action is allowed in the wrong phase. Hard to read and maintain.
 **Alternative 7.b:** State Pattern.
   Advantages: Encapsulates phase-specific behavior in separate classes (`LobbyState`, `PerformState`, etc.). Eliminates conditional complexity. Makes the system "safe by default" (actions throw exceptions unless explicitly allowed by the current state and implemented by the specific subclass).
   *Disadvantages:* Increases class count.

#### Justification of the adopted solution:
We adopted **Alternative 7.b**. We implemented a `MatchState` interface and a `MatchStateFactory`. The `MatchService` delegates actions to the current state object. The `MatchState` throws exceptions for all methods by default if they are not overriden in a subclass. This drastically reduced the complexity of `MatchService` and ensured strict adherence to game rules regarding phase transitions.


### Decision 8: Adoption of Rich Domain Model
#### Problem Description
Initially, the `MatchService` contained all the game logic, while the `Match` entity was anemic (only getters/setters). This led to "Feature Envy," where the Service managed the Entity's internal state.

#### Evaluated solution alternatives:
* **Alternative 8.a:** Anemic Domain Model (Logic in Service).
* **Alternative 8.b:** Rich Domain Model (Logic in Entity).

#### Justification of the adopted solution:
We adopted **Alternative 8.b** for core mechanics concerning the match state. We moved methods like `updatePlayerOrder` and `getTriPrimeController` into the `Match` entity. The entity is now responsible for the consistency of its own internal state.
 
## Applied Refactorings

During the development process, we identified areas where code complexity was increasing and applied specific refactorings to improve maintainability, testability, and frontend performance.

### 6.1. Extraction of Board Generation Logic (Builder Pattern)
**Motivation:** Initially, the logic to generate the board, instantiate sectors, and link hexes was mixed within the `BoardService`. It involved complex loops and list manipulation that obscured the service's purpose.
**Refactoring:** We extracted this logic into a dedicated **Builder** class (`BoardBuilder`).
**Result:** The board creation is now encapsulated. `BoardService` simply calls `.build()`.

### 6.2. Adoption of Strategy Pattern for Command Execution
**Motivation:** The `performTurn` logic was originally implemented as a large block handling "Expand", "Explore", and "Exterminate" actions.
**Refactoring:** We extracted the logic into `ExpandStrategy`, `ExploreStrategy`, and `ExterminateStrategy` classes implementing a common `CommandExecution` interface.
**Result:** High cohesion and low coupeling. Adding a new command type or modifying combat rules now only affects a single class, not the entire service.

### 6.3. Decomposition of MatchService via State Pattern
**Motivation:** `MatchService` was responsible for persistence, validation, game flow logic, scoring, and state transitions. It contained repetitive `switch` statements checking the `GamePhase` for every user action. Also for every action of the game the phase needed to be validated, since only specific actions are allowed during specific phases.
**Refactoring:** We applied **"Replace Conditional with Polymorphism"** by implementing the **State Pattern**. Logic for all phases (e.g., `processSustain`, `submitPlan`, `joinMatch`) was moved into specific State classes (`ExploitSustainState`, `PlanState`, `LobbyState`).
**Result:** `MatchService` size was reduced significantly. It now acts as an orchestrator, delegating logic to the State objects. Also the game is now safe by default since all actions are denied, except if they are implemented in a state class.

### 6.4. Frontend: Centralization of State via Context and Hooks
**Motivation:** In the initial frontend implementation, game state (user ID, match ID, current phase) was passed down through multiple layers of components ("prop drilling"), making the UI components verbose and tightly coupled to the component hierarchy.
**Refactoring:** We introduced React Context (`GameContext`) to hold global game state and created **Custom Hooks** (e.g., `useMatch`, `useGameLogic`) to encapsulate business logic.
**Result:** UI components are now more presentational. They consume data directly from the context where needed, and complex logic is more separated from the view layer, cleaning up the codebase.

## A+ Proposals

This section details the optional A+ criteria implemented in the project.

### 1. Specification of Design Patterns (JPatterns)
**Implemented by:** Fabian Baus  
**Status:** Implemented  
**Sources:**
* *Library:* [JPatterns (org.jpatterns:jpatterns:0.0.1)](http://jpatterns.org/)
* *Pattern References:* Mainly from the course slides and presented references. Some patterns found on google were also adapted in the project (e.g. Factory Pattern)

**Description:**
I have integrated the `jpatterns` library (version 0.0.1) to explicitly document the design patterns applied in the codebase using Java annotations. This serves as live architectural documentation, making the code easier to understand and verifying the correct implementation of standard patterns. The design patterns and decisions themselves are already described in the document, thus i will focus on where the annotations where made, but will not repeat the pattern descriptions again.

**Code Locations & Patterns Specified:**

* **State Pattern** (Managing Game Phases)
    * **Context:** `es.us.dp1.lx_yy_25_26.my_game.entities.Match` - Annotated with `@StatePattern.Context`
    * **Abstract State:** Abstract State `es.us.dp1.lx_yy_25_26.my_game.states.MatchState` - Annotated with `@StatePattern.State`
    * **Concrete States:** All substates that inherit from Matchstate (e.g. `LobbyState`, `PlanState`, `PerformState`) - Annotated with `@StatePattern.ConcreteState`

* **Strategy Pattern** (Handling Command Execution)
    * **Context:** `es.us.dp1.lx_yy_25_26.my_game.services.MatchService` - Annotated with `@StrategyPattern.Context`
    * **Strategy Interface:** `es.us.dp1.lx_yy_25_26.my_game.services.strategies.CommandExecution` - Annotated with `@StrategyPattern.Strategy`
    * **Concrete Strategies:** `ExpandStrategy`, `ExploreStrategy`, `ExterminateStrategy` - Annotated with `@StrategyPattern.ConcreteStrategy`
    * **Strategy Field:** `MatchService.commandStrategies` - Annotated with `@StrategyPattern.StrategyField`

* **Builder Pattern** (Board Construction)
    * **Builder:** `es.us.dp1.lx_yy_25_26.my_game.services.BoardBuilder` - Annotated with `@BuilderPattern.Builder` 

* **Factory Method Pattern** (State Instantiation)
    * **Creator:** `es.us.dp1.lx_yy_25_26.my_game.states.MatchStateFactory` - Annotated with `@FactoryMethodPattern.Creator`
    * **Product:** `es.us.dp1.lx_yy_25_26.my_game.states.MatchState` - Annotated with `@FactoryMethodPattern.Product`
  
* **Model-View-Controller & DAO**
    * **Controllers:** All REST controllers annotated with `@ModelViewController.Controller`.
    * **Models:** All Entities (`Match`, `User`, `GamePlayer`) annotated with `@ModelViewController.Model`.
    * **DAOs:** All Repositories (`MatchRepository`, etc.) annotated with `@DataAccessObjectPattern.Dao` and `@ModelViewController.Model`.
    * **Services:** Annotated with `@ModelViewController.Model`.
