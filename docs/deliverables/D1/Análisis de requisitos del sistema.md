# Documento de análisis de requisitos del sistema
**Asignatura:** Diseño y Pruebas (Grado en Ingeniería del Software, Universidad de Sevilla)  
**Curso académico:** 2025/2026 
**Grupo/Equipo:** LI-01 
**Nombre del proyecto:** Pocket Imperium  
**Repositorio:** https://github.com/gii-is-DP1/dp1-2025-2026-li-1/ 
**Integrantes (máx. 6):** 
Kim Sacher (kimsac@alum.us.es
Luc Henry Hirte (luchir@alum.es.us)
Fabian Baus (fabbau@alum.es.us)
Anca Stanoev (ancsta@alum.us.es)
Tyler Kelsey (not existing)

_Esta es una plantilla que sirve como guía para realizar este entregable. Por favor, mantén las mismas secciones y los contenidos que se indican para poder hacer su revisión más ágil._

## Introducción

This project aims to provide a digital version of the game Pocket Imperium. It should resemble as closely as possible the original game and implement it with all its functionality and rules. Also it should implement a global statistic board and a social gaming feature to allow playing with your friends. All games must be played by a total of 3 players and take about 45 minutes. A game typically consists of 9 rounds, with each round strictly following the order of three phases: Plan, where players secretly select and order their command cards; Perform, where the commands are executed sequentially (Expand, Explore, Exterminate); Exploit, where players must sustain their fleets based on the system level and then score points by choosing sectors they occupy and collecting the value of controlled systems within them. The game concludes either after the completion of the ninth round or immediately if one player is completely eliminated (all ships removed from the board). Players accumulate points during each Exploit phase and after the ninth round a final scoring round is conducted where all remaining systems are scored at double their value, and the player who has amassed the highest total score is declared the winner.

[Video explaining the rules of our game](https://www.youtube.com/watch?v=938qium71ec)


## Tipos de Usuarios / Roles

### 1. Guest User: 
A non-authenticated User, that can registrate, read the documentation or watch public games. He can not create or join any games.

### 2.1 Player:
An authenticated User with an account, that can create, join and watch any public games or those of his friends. He can send friend requests and accept game invitations.

### 2.2 AI-Player:
If a User cannot invite sufficient friends for a game or wants to play alone to practice, he can invite an AI-Player that will play the game instead of a real user.

### 3. Game Master:
The user that created a game is the game master and can kick players from a lobby, cancel games and invite other people to join the game.

### 4. Admin:
The admin has elevated privileges and can manually adjust game scores, ban players or accounts and introduce new rules or archievements.

### 5. System:
Takes on automatic tasks like giving out achievements once player reach sufficient scores for them, updates game scores and statistics and so on.


## Historias de Usuario

Below are all the user stories to be implemented:
### HU-01: Edit Profile ([link to issue])
|Description|
|-----------|
|As a registered Player, I want to edit my personal details (e.g., email, username, password) in my profile so that my account information is always correct and reflects any changes.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|Player navigates to their profile page, selects “Edit Profile”, modifies one or more fields (e.g., username, email, password), and clicks “Save”. The system validates the inputs, updates the account information if valid, and displays a confirmation message. If any input is invalid, the system shows an error message and highlights the problematic fields.|

---

### HU-02: User Login ([link to issue])
|Description|
|-----------|
|As a Player, I want to log in with my credentials so that I can access my account and play games.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|Player navigates to the Login page, enters their username/email and password, and clicks “Login”. The system allows access if credentials are correct, otherwise displays an error message and allows the player to retry.|

---

### HU-03: User Logout ([link to issue])
|Description|
|-----------|
|As a Player, I want to log out of the system so that my account remains secure.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|Player clicks the “Logout” button. The system ends the session and redirects the player to the Login page.|

---

### HU-04: Create Game Session ([link to issue])
|Description|
|-----------|
|As a Player, I want to create a new game session so that I can invite other players to join and start a match.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|Player navigates to the “Create Game” page, sets the game parameters, and clicks “Create”. The system generates a unique game code, creates a new game session, and displays the session lobby with the game details. The player can share the code or invite friends directly to join the match.|

---

### HU-05: Join Game Session ([link to issue])
|Description|
|-----------|
|As a Player, I want to join an existing game session so that I can participate in a match with friends.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|Player navigates to the “Join Game” page, enters a valid game code or selects an invitation, and clicks “Join”. The system adds the player to the session if valid and updates the game lobby to show all current participants. If invalid, an error message is displayed.|

---

### HU-06: Choose Card Order ([link to issue])
|Description|
|-----------|
|As a Player, I want to choose the order of my cards at the start of my turn so that I can plan my strategy effectively.|

| Mockups                                          |
|--------------------------------------------------|
| ![Card Selection](../../mockups/Card_Selection.png) |

|Interactions|
|------------|
|At the start of their turn, the system presents the player’s hand of cards. The player arranges the cards in the desired order, confirms, and the system locks in the sequence before enabling turn actions.|

---

### HU-07: Manage Turn Actions ([link to issue])
|Description|
|-----------|
|As a Player, I want to perform my game actions in turn so that the game progresses correctly and fairly.|

| Mockups                             |
|-------------------------------------|
| ![Game](../../mockups/Game.png) |

|Interactions|
|------------|
|The system prompts the active player with available actions for their turn. The player selects actions, confirms them, and the system updates the game state accordingly. The turn ends once all actions are applied, and the system moves to the next player.|

---

### HU-08: View Game State ([link to issue])
|Description|
|-----------|
|As a Player, I want to view the current game state so that I can make informed decisions during my turn.| 

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|The system displays the current board layout, player statistics, and other players’ actions when allowed. Updates occur in real-time to reflect the latest moves.|

---

### HU-09: Spectator Mode ([link to issue])
|Description|
|-----------|
|As a Player, I want to watch games I am not participating in so that I can follow my friends’ matches.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|Player selects a game to watch. The system displays live updates of the game state without allowing interaction, showing moves and status changes for all participants.|

---

### HU-10: Friend Management ([link to issue])
|Description|
|-----------|
|As a Player, I want to send, accept, and remove friend invitations so that I can manage my social connections in the system.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|Player sends, accepts, or removes invitations. The system updates the friends list and sends notifications to relevant players.|

---

### HU-11: Game Invitations ([link to issue])
|Description|
|-----------|
|As a Player, I want to invite friends to a game session so that they can join matches easily.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|Player selects friends from their list and sends invitations. The system notifies recipients and tracks responses until all invited players have joined or declined.|

---

### HU-12: View Statistics ([link to issue])
|Description|
|-----------|
|As a Player, I want to view my game statistics so that I can track my performance over time.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|Player navigates to the Statistics page. The system shows number of games played, wins, points, averages, maximums, and minimums in an organized format.|

---

### HU-13: View Global Rankings ([link to issue])
|Description|
|-----------|
|As a Player, I want to view rankings of all players so that I can compare my performance with others.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|The system generates a ranking table based on games won, points, and other performance metrics, updating it in real-time or after each game session.|

---

### HU-14: Achievements Display ([link to issue])
|Description|
|-----------|
|As a Player, I want to see my achievements so that I can know which milestones I have completed.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|The system shows unlocked achievements, progress toward future milestones, and any recently earned rewards in a clear format.|

---

### HU-15: Admin: User Management ([link to issue])
|Description|
|-----------|
|As an Admin, I want to view, edit, and delete user accounts so that I can manage the system effectively.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|Admin selects a user, performs create, read, update, or delete actions. The system enforces permissions and updates the database accordingly.|

---

### HU-16: Admin: Achievement Criteria Management ([link to issue])
|Description|
|-----------|
|As an Admin, I want to define and edit achievement criteria so that new goals can be set for players.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|Admin creates or modifies achievement thresholds. The system applies updated criteria to track player progress and award achievements correctly.|

---

### HU-17: Parallel Games Support ([link to issue])
|Description|
|-----------|
|As a Player, I want to participate in multiple games simultaneously so that I can enjoy more gameplay without waiting.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|The system allows navigation between active games. The player can make moves in each game during their respective turns without conflicts.|

---

### HU-18: Game End Detection ([link to issue])
|Description|
|-----------|
|As a Player, I want the system to detect when a game ends so that results are recorded and displayed properly.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|The system automatically checks for game-ending conditions. When met, it displays results, updates statistics, and awards achievements where applicable.|

---

### HU-19: Notifications ([link to issue])
|Description|
|-----------|
|As a Player, I want to receive notifications for friend invitations, game invites, and system messages so that I stay informed.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|Notifications appear in real-time. Players can view, acknowledge, or dismiss them.|

---

### HU-20: Game History ([link to issue])
|Description|
|-----------|
|As a Player, I want to view past game sessions so that I can analyze my previous matches.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|The system lists previous games, results, points, and moves of all players in a readable format for review and analysis.|





## Diagrama conceptual del sistema


```mermaid
classDiagram
direction TB
    class GameManager {
        <<interface>>
    }

    class Game {
    }

    class SceneManager {
        <<interface>>
    }

    class Menu {
    }

    class LoginMenu {
    }

    class SignupMenu {
    }

    class EditProfileMenu {
    }

    class StatisticsDisplay {
    }

    class AdminStatisticsEditMenu {
    }

    class MainMenu {
    }

    class Display {
    }

    class UI {
        <<interface>>
    }

    class UIChat {
    }

    class UIGameInfo {
    }

    class UIPlayer {
    }

    class PauseMenu {
    }

    class GameCreationMenu {
    }

    class AdminGamesDisplay {
    }

    class AdminPlayerDisplay {
    }

    class GameObject {
        <<interface>>
    }

    class Map {
    }

    class Hex {
    }

    class Sector {
    }

    class SystemHex {
    }

    class NonSystemHex {
    }

    class TriPrime {
	    Unique
    }

    class Ship {
    }

    class Card {
    }

    class Expand {
    }

    class Explore {
    }

    class Exterminate {
    }

    class Player {
    }

    GameObject <|-- Ship
    GameObject <|-- Card
    GameObject <|-- Map
    Map <|-- Sector : always 9
    Map <|-- Hex : always 40
    Hex <|-- SystemHex : always 25
    Hex <|-- NonSystemHex : always 15
    SystemHex <|-- TriPrime
    Card <|-- Exterminate
    Card <|-- Expand
    Card <|-- Explore

    UI <.. UIGameInfo
    UI <.. UIPlayer
    UI <.. UIChat

    Menu <|-- LoginMenu
    Menu <|-- EditProfileMenu
    Menu <|-- MainMenu
    Menu <|-- PauseMenu
    Menu <|-- GameCreationMenu
    Menu <|-- AdminStatisticsEditMenu
    Menu <|-- SignupMenu

    Display <|-- StatisticsDisplay
    Display <|-- AdminGamesDisplay
    Display <|-- AdminPlayerDisplay

    SceneManager <.. Menu
    SceneManager <.. Display

    SceneManager <.. UI
    SceneManager <.. Game
    GameManager <|.. Game
    Game <-- Map : Unique
    Game <-- Player : always 3
    Hex o-- Ship : max HexLevel + 1
    Player o-- Ship : max 15
    Player o-- Card : always - or 3
```
## Reglas de Negocio

### R1 - Setup:

#### R1.1 - Initial Ship Deployment:
Each placement during the initial deployment must consist of two ships, which must only be placed on a Level 1 System.

#### R1.2 - Initial Deployment Occupancy:
Ships must only be placed on a system in a sector that is unoccupied by any player. Also any player may only occupy one of the two Level 1 systems in any sector.

#### R1.3 - Player Count:
A game session consists of 3 players. These can either be real players or up to 2 AI-Players.

### R2 - Execution Order:
All chosen commands are performed in the following order : Expand, Explore, Exterminate. If more than one player has chosent he same command, those will be executed in player order starting with the start player and going clockwise.

### R3 - Command Restrictions:

#### R3.1 - Expand:
You may only add new ships to system hexes you control.

#### R3.2 - Explore:
Each ship may only be involved in one fleet movement each round. Each fleet may move up to two hexes, but cannot move through any hexes occupied by another player. Players cannot move through the Tri-Prime, if a fleet moves into it, it must stop.

#### R3.3 - Exterminate:
Each ship may only be involved in one invasion in each round. A player can only invade systems they do not control.

### R4 - Exploit Phase and Scoring:
Each hex can sustain 1+(System Level) number of ships. Any ships beyond this limit will be removed. A player may only choose a sector to score if it is currently occupied by at least one ship. The Tri-Prime sector may not be chosen during the regular Exploit phase.

### R5 - Game End Conditions:
The game ends after 9 rounds. The game ends at the end of any round if all of one player's fleets are completely eliminated. During the final scoring, all systems score double their value.

### R6 - Social functions:

#### R6.1 - Friend Management:
The System must allow for adding friends, inviting them and generating notifications when a Player receives a new friend or game invitation.

#### R6.2 - Spectator:
The System must provide a Spectator mode, so friends or anyone can watch, but not interact with a game.

### R7 - User Management:

#### R7.1 - Accounts:
The system must ensure that registered username and email are unique. Guest users may not participate in any games.

#### R7.2 - Parallel Games:
The System must allow for participation in multiple games simultaneously. 
