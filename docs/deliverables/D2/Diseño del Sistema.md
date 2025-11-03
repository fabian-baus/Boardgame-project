# System Design Document
**Subject:** Design and Testing (Software Engineering Degree, University of Seville)  
**Academic year:** <!-- e.g., 2025/2026 -->  
**Group/Team:** <!-- e.g., L4-03 Team 33 -->  
**Project name:** <!-- e.g., Petris -->  
**Repository:** <!-- repo URL -->  
**Members (max. 6):** <!-- Name Surname (US-Id / email @us.es) -->

_This is a template that serves as a guide to complete this deliverable. Please, keep the same sections and the contents indicated so that its review is more agile._ 

## Introduction

_In this section you must generally describe the functionality of the project in broad terms. What value can it provide? What objectives do we intend to achieve with its implementation? How many players can participate in a game at maximum and minimum? How is a game usually played? How long does it usually last? When does the game end? How many points does each player gain, or what is the criterion to choose the winner?_

[Link to the video explaining the game rules / gameplay video by the group](http://youtube.com)

## UML Diagram(s):

### Domain/Design Diagram

_In this section you must provide a UML class diagram that describes the domain model. Remember it must be based on the conceptual diagram from the system requirements analysis document, but it must:_  
•	_Specify the directionality of relationships (unless they are bidirectional)_  
•	_Specify the cardinality of relationships_  
•	_Specify the type of attributes_  
•	_Specify the simple constraints applied to each attribute of each domain class_  
•	_Include the technology-specific classes used, such as BaseEntity, NamedEntity, etc._  
•	_Include the specific validators created for the different domain classes (indicating, where appropriate, a usage relationship with the <<validates>> stereotype)._  

_An example diagram for the exercises proposed in the lab bulletins would be (we have omitted the generalizations towards BaseEntity to simplify the diagram):_  

_Example:_  

```mermaid
classDiagram
    note "From Duck till Zebra"
    Animal <|-- Duck
    note for Duck "can fly\ncan swim\ncan dive\ncan help in debugging"
    Animal <|-- Fish
    Animal <|-- Zebra
    Animal : age
    Animal : gender
    class Duck{
        beakColor        
    }
    class Fish{
       sizeInFeet
    }
    class Zebra{
        is_wild
        
    }

```
In this case we have used mermaid again to create the domain/design diagram, but remember that you can use any other tool you consider appropriate to create your diagrams and include them in this document as an image as explained in this tutorial (link). 

## Layer Diagram (including Controllers, Services and Repositories)

In this section you must provide a UML class diagram that describes the set of controllers, services, and repositories implemented. Include the system’s layer division as horizontal packages as shown in the following example:

![your-UML-diagram-name](http://www.plantuml.com/plantuml/proxy?cache=no&src=https://raw.githubusercontent.com/gii-is-DP1/group-project-seed/main/docs/diagrams/LayersUMLPackageDiagram.iuml)

Important note for the student: When submitting the project, you must modify the URL so that it is associated with the specific repository of your project. Note that right now it points to the repository gii-is-DP1/group-project-seed.

The diagram must also specify the usage relationships between controllers and services, between services and services, and between services and repositories.
As shown in the example diagram, for repositories you must specify the custom queries created (using the signature of their associated method).

In this case, since mermaid does not support the definition of packages, we have used a very similar tool called plantUML
. This other tool has a form to preview diagrams available at https://www.plantuml.com/plantuml/uml/
. What we have done is prepare the diagram in that form, and once we had it ready, save it in a separate file inside the repository itself, and link it with the form so that it generates the diagram image using a feature that allows specifying the diagram code from a URL. For example, if you access this URL you will see the editor with the code loaded from the original repository file:
. [http://www.plantuml.com/plantuml/proxy?cache=no&src=https://raw.githubusercontent.com/gii-is-DP1/group-project-seed/main/docs/diagrams/LayersUMLPackageDiagram.iuml](http://www.plantuml.com/plantuml/proxy?cache=no&src=https://raw.githubusercontent.com/gii-is-DP1/group-project-seed/main/docs/diagrams/LayersUMLPackageDiagram.iuml)._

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

GameView - Main component of this mockup. It is the supercomponent throughout the game and displays the game board as well as different right hand components, depending on the phase of the game. It defines the functions to pass down to its subcomponent and handles fetching the sector templates and the match information from the backend. The match information is stored in a state which is also being passed down to its children.

InitialView - Receives all functionality passed down by GameView and passes it on to its children to aggregate it as a card and returns this whole card.

$\color{red}{\textsf{NavBar – Navigation bar at the top}}$

$\color{blue}{\textsf{[ NavButton ]. Displays a navigation button with an associated textual description.}}$

$\color{white}{\textsf{Header - Displays the match name and the current phase. This information is passed down from GameView.}}$

$\color{magenta}{\textsf{DistributeActionCard – Is displayed during the initial ship-distribution phase. Shows a Card that has a button to finish the turn. This button is disabled unless 2 ships were placed and does not show if it is not the logged-in users turn. The function that is executed on submit of this button is being passed down from GameView.}}$

$\color{purple}{\textsf{BoardCard – Shows the current State including all hexes, placed ships and systems of the board, which is being passed down as game state from GameView. All hexes have coordinates, so the game state can be updated accordingly when players place ships. Each hex should therefore be a button that, on submit displays a ship that has been placed. The logic to propagate placements is also being passed down from GameView. }}$

$\color{green}{\textsf{[ Hex ] –  Each hex of the board is clickable to add ships to it. Functionality to save ship placement is being passed down.}}$

![Game Dashboard](../../../src/main/resources/images/Game_Plan.png)

App – Main component of the application

GameView - Main component of this mockup. It is the supercomponent throughout the game and displays the game board as well as different right hand components, depending on the phase of the game. It defines the functions to pass down to its subcomponent and handles fetching the sector templates and the match information from the backend. The match information is stored in a state which is also being passed down to its children.

PlanView - Receives all functionality passed down by GameView and passes it on to its children to aggregate it as a card and returns this whole card.

$\color{red}{\textsf{NavBar – Navigation bar at the top}}$

$\color{blue}{\textsf{[ NavButton ]. Displays a navigation button with an associated textual description.}}$

$\color{magenta}{\textsf{Header - Displays the current round of the game as well as the current phase of the game. This information is passed down via the game state of GameView. }}$

🟪 CommandBoard – Displays all available cards as well as the selected card order. Once the command order is selected the two buttons to either reset or submit the command order are enabled. The functionality to submit the plan is being passed down from game view. It manages a state to store the order of the chosen cards.

$\color{purple}{\textsf{[ CommandCard ] – Displays a Card with different text that can be chosen by the player.}}$

🟧 [ Selected Order ] – Displays the currently chosen order. Receives a state from CommandBoard to keep the order of the cards. Includes the description of each chosen command as well as buttons on the right to move commands up, down and remove them from the selected commands.

🟦 ButtonRow  – Contains a button to reset and submit a selected command order. The buttons are disabled if a plan has already been submitted, the submit button is furthermore disabled if not 3 cards were chosen. The information (logged in user, previously submitted plans, functionality for submit button) to perform these checks is being passed down. After submitting a plan a player needs to wait for the rest to submit their plans.

$\color{white}{\textsf{BoardCard – Shows the current State including all hexes, placed ships and systems of the board, which is being passed down as game state from GameView. All hexes have coordinates, so the game state can be updated accordingly when players place ships. Each hex should therefore be a button that, on submit displays a ship that has been placed. The logic to propagate placements is also being passed down from GameView. After all plans have been submitted, players are chosen according to the rules to move, add or remove ships from the board.}}$

$\color{green}{\textsf{[ Hex ] –  Each hex of the board is clickable to add ships to it. Functionality to save ship placement is being passed down.}}$

![Game Dashboard](../../../src/main/resources/images/Game_End.png)

App – Main component of the application

GameView - Main component of this mockup. It is the supercomponent throughout the game and displays the game board as well as different right hand components, depending on the phase of the game. It defines the functions to pass down to its subcomponent and handles fetching the sector templates and the match information from the backend. The match information is stored in a state which is also being passed down to its children. At the end of the game it displays the EndView.

EndView - Receives all functionality passed down by GameView and passes it on to its children to aggregate it as a page and returns this whole card.

$\color{orange}{\textsf{NavBar – Navigation bar at the top}}$

$\color{blue}{\textsf{[ NavButton ]. Displays a navigation button with an associated textual description.}}$

$\color{white}{\textsf{Ranking - Displays 3 cards with the positioning of each player. The information is passed down via the game state.}}$

$\color{magenta}{\textsf{ButtonRow – Displays two rows with a button each. One button to play again, which would add the same players in a lobby again if all players press this button and one button to start a new game. This functionality is passed down from GameView.}}$

$\color{red}{\textsf{StatisticsCard – Shows a Statistics card, containing for one the duration of the match and 3 additional cards displaying the sectors lost and conquered of each player.}}$

$\color{green}{\textsf{[ TimeCard ] –  Displays a card that shows the time of the game played. The game information is passed town from the main component.}}$

$\color{blue}{\textsf{[ PlayerCard ] –  Displays a card for each player that participated in the game and the sectors conquered and lost for each one. It also displays the winner and the fastest and slowest player. The necessary information is also being passed down via the game state from gameView. }}$


## Design and Architectural Patterns Applied
In this section specify the set of design and architectural patterns applied during the project. To specify the application of each pattern, you can use the following template:

### Pattern: < Pattern name >
*Type*: Architectural | Design  

*Application Context*  

Describe the parts of the application where the pattern has been applied. If appropriate, specify the package where the elements associated with the pattern’s application have been included.  

*Classes or packages created*  

Indicate the classes or packages created as a result of applying the pattern.  

*Advantages achieved by applying the pattern*  

Describe why it was useful to apply the pattern.  

## Design Decisions
_In this section we will describe the design decisions that have been made throughout the application development that go beyond the mere application of design or architectural patterns._  

### Decision X
#### Problem description:*  

Describe the design problem detected, or why it was necessary to consider the available design possibilities to implement the functionality associated with this design decision.  

#### Evaluated solution alternatives:  
Specify the different alternatives that were evaluated before selecting the specific design finally implemented in the system. If appropriate, you may include the advantages and disadvantages of each alternative.  

#### Justification of the adopted solution  

Describe why the adopted solution was chosen. If appropriate, this may be done based on which advantages/disadvantages of each solution we consider most important.  
We remind you that the decision on how to implement the different business rules, how to report errors on the frontend, and which data to return or obtain through APIs and how to customize their representation if necessary are relevant design decisions.  

_Examples of using the template with other design decisions:_  

### Decision 1: Importing real data for demonstration  
#### Problem description:  

As a group we would like to be able to test with a sufficient set of real data, because it is more motivating. The problem is that by including all that data as part of the database initialization script, system startup for development and testing becomes very tedious.  

#### Evaluated solution alternatives:  

*Alternative 1.a*: Include the data in the DB initialization script itself (data.sql).  

*Advantages:*  
•	Simple, only requires writing the SQL that generates the data.  
*Disadvantages:*  
•	Slows down all system work for development.  
•	We have to search for the real data ourselves.  

*Alternative 1.b*: Create a script with the additional data to include (extra-data.sql) and a controller in charge of reading it and launching the queries on demand when we want more data to show.  

*Advantages:*  
•	We can reuse part of the data we already have specified in (data.sql).  
•	Does not affect the daily development and testing work of the application.  
*Disadvantages:*  
•	May mean breaking the layered architecture if we don’t create a data loading service.  
•	We have to search for the additional real data ourselves.  

*Alternative 1.c*: Create a controller that calls a data import service, which in turn invokes a REST client of the official XXXX data API to fetch the data, process it and be able to save it from the import service.  

*Advantages:*  
•	We don’t need to invent or look for the data ourselves.  
•	100% complies with the layered architecture of the application.  
•	Does not affect the daily development and testing work of the application.  
*Disadvantages:*  
•	Requires much more work.  
•	Adds some complexity to the project.  

*Justification of the adopted solution*  
As we consider layered architecture fundamental and we don’t want to give up agile work during application development, we selected design alternative 1.c.  

### Decision 2: Use of a layered architecture (Controller–Service–Repository)
#### Problem Description
To manage code complexity and promote scalability, we needed to decide how to structure the backend modules (controllers, services, repositories). Some early prototypes mixed persistence logic directly in controllers.

#### Evaluated solution alternatives:  
Alternative 2.a: Implement controllers that directly access the repository layer.
Advantages: Simple and fast for small applications.
Disadvantages: Violates separation of concerns, hard to test, and difficult to maintain.

Alternative 2.b: Introduce a service layer to encapsulate business logic, ensuring that controllers only handle HTTP communication.
Advantages: Clear separation between API, logic, and persistence; easier testing and reuse of logic.
Disadvantages: Slightly more boilerplate code.

#### Justification of the adopted solution:

We chose Alternative 2.b, adding a dedicated service layer. This enables unit testing of services without controllers and supports future scalability (e.g., adding caching, validation, or asynchronous operations).

### Decision 3: Template System for Sector Generation
Problem description:

In Pocket Imperium, the central and outer sectors have predefined layouts (system types, starting positions, etc.). We needed a way to generate these sectors consistently at game initialization without hardcoding their structures.

#### Evaluated solution alternatives:

Alternative 3.a: Hardcode all sector layouts in code.
Advantages: Fast to implement.
Disadvantages: Difficult to modify or reuse; not scalable.

Alternative 3.b: Create Sector Template entities with metadata for system types and hex layouts, loaded from configuration or the database.
Advantages: Reusable templates, easy to extend with new maps.
Disadvantages: Requires more setup.

#### Justification of the adopted solution:

We chose Alternative 3.b, defining SectorTemplate entities that describe the hex layout, system distribution, and coordinates.
During game initialization, the backend instantiates actual Sector objects based on these templates.
This approach allows custom maps and facilitates future expansions with new sector types or random generation.

### Design Decision 4: User Profile Data Structure
#### Problem description:

User profiles must persist across games, storing statistics like total victories, defeats, and ELO rating. We needed a structure that allows easy updates after each match without redundancy.

#### Evaluated solution alternatives:

Alternative 4.a: Store minimal data (username, password) and compute statistics on demand.
Advantages: Simpler data model.
Disadvantages: Requires expensive queries across match history.

Alternative 4.b: Maintain a UserProfile entity linked to a UserAccount, storing aggregated statistics updated after each game.
Advantages: Fast lookups, easier to show leaderboards.
Disadvantages: Requires updates after every match.

#### Justification of the adopted solution:

We implemented Alternative 4.b, introducing a UserProfile entity linked 1:1 with User.
The profile includes fields for matches played, victories, defeats, and average ranking. After each completed game, the backend updates these aggregates via the ProfileService.

### Decision 5: Player–Game Relationship
#### Problem description:

Each player can participate in multiple games, but each game must maintain references to its participants for synchronization and scoring.

#### Evaluated solution alternatives:

Alternative 5.a: Store user IDs directly within the Game entity.
Advantages: Simple schema.
Disadvantages: Limits flexibility for player-specific data in each match.

Alternative 5.b: Introduce a PlayerInGame join entity linking User and Game, storing game-specific information.
Advantages: Supports per-game customization and clear relationships.
Disadvantages: Slightly more complex schema.

#### Justification of the adopted solution:

We implemented Alternative 5.b, defining a PlayerInGame entity with references to both User and Game.
This design allows tracking player state, command choices, and final results individually, simplifying synchronization and scoring logic during turn resolution.

## Applied Refactorings

If you have made refactorings in your code, you can document them using the following format:

### Refactoring X:  
In this refactoring we added a parameter map to the game in order to help customize the precomputed information from which we start in each phase of the game.  
#### Initial state of the code
```Java 
class Animal
{
}

``` 
_You can add information about the specific language in which the code is written to enable syntax highlighting as specified in [este tutorial](https://docs.github.com/es/get-started/writing-on-github/working-with-advanced-formatting/creating-and-highlighting-code-blocks)_

#### Estado del código refactorizado

```
código fuente en java, jsx o javascript
```
#### Problem that led us to perform the refactoring
_E.g.: It was difficult to add information to implement the business logic in each of the phases of the game (in our case it varies a lot)_
#### Advantages of the new version of the code compared to the original version
_E.g.: Now we can arbitrarily add the data we need to the game context to make it easier to carry out turns and plays_
