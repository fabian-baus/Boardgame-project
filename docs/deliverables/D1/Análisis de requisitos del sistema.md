# System requirements analysis document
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

This project aims to provide a digital version of the game Pocket Imperium. It should resemble as closely as possible the original game and implement it with all its functionality and rules. Also it should implement a global statistic board and a social gaming feature to allow playing with your friends. All games must be played by a total of 3 players and take about 45 minutes. A game typically consists of 9 rounds, with each round strictly following the order of three phases: Plan, where players secretly select and order their command cards; Perform, where the commands are executed sequentially (Expand, Explore, Exterminate); Exploit, where players must sustain their fleets based on the system level and then score points by choosing sectors they occupy and collecting the value of controlled systems within them. The game concludes either after the completion of the ninth round or immediately if one player is completely eliminated (all ships removed from the board). Players accumulate points during each Exploit phase and after the ninth round a final scoring round is conducted where all remaining systems are scored at double their value, and the player who has amassed the highest total score is declared the winner.

[Video explaining the rules of our game](https://www.youtube.com/watch?v=938qium71ec)


## Roles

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


## User Stories

Below are all the user stories to be implemented:
### HU-01: Edit Profile (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/62)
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

### HU-02: User Login (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/63)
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

### HU-03: User Logout (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/64)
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

### HU-04: Create Game Session (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/65)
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

### HU-05: Join Game Session (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/66)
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

### HU-06: Choose Card Order (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/67)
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

### HU-07: Manage Turn Actions (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/68)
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

### HU-08: View Game State (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/69)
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

### HU-09: Spectator Mode (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/70)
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

### HU-10: Friend Management (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/71)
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

### HU-11: Game Invitations (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/72)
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

### HU-12: View Statistics (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/73)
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

### HU-13: View Global Rankings (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/74)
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

### HU-14: Achievements Display (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/75)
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

### HU-15: Admin: User Management (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/76)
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

### HU-16: Admin: Achievement Criteria Management (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/77)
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

### HU-17: Parallel Games Support (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/78)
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

### HU-18: Game End Detection (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/79)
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

### HU-19: Notifications (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/80)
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

### HU-20: Game History (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/81)
|Description|
|-----------|
|As a Player, I want to view past game sessions so that I can analyze my previous matches.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|The system lists previous games, results, points, and moves of all players in a readable format for review and analysis.|


---

### HU-21: User Registration (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/120)
|Description|
|-----------|
|As a Guest, I want to register a new account so that I can become a Player and participate in games.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|Guest navigates to the “Sign Up” page, enters valid details (username, password, name, etc.), and clicks "Register". The system validates the input, creates the account with "PLAYER" authority, and redirects the user to the login page or logs them in automatically.|

---

### HU-22: In-Game and Global Chat (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/121)
|Description|
|-----------|
|As a Player, I want to chat with other players globally or privately so that I can communicate strategies or socialize while playing.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|Player types a message in the chat interface. If "Global" is selected, the message is broadcast to all users. If a specific player or game lobby is selected, the message is sent privately to the target. The system stores the message with a timestamp and displays it in the chat window.|

---

### HU-23: Initial Ship Placement (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/122)
|Description|
|-----------|
|As a Player, I want to place my initial fleet on the board at the start of the game so that I can establish my starting territory according to the rules.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|Upon game start, the system highlights valid starting sectors (Level 1 systems). The player selects a system to deploy their initial ships. The system validates the placement (must be 2 ships, must be an unoccupied sector) and updates the board. The game advances to the Planning phase once all players have placed their fleets.|

---

### HU-24: Lobby Management (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/123)
|Description|
|-----------|
|As a Player, I want to leave a lobby I joined, and as a Game Master, I want to kick players from my lobby so that the game session can be managed effectively.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|**Leave:** Player clicks "Exit Lobby". The system removes them from the participant list and updates the view for others. **Kick:** Game Master clicks the "Kick" button next to a player's name. The system removes that player from the session and notifies the lobby.|

---

### HU-25: Exploit Phase (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/124)
|Description|
|-----------|
|As a Player, I want to sustain my fleets and select sectors to score during the Exploit Phase so that I can earn points and maintain a valid board state.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|The system calculates ship limits based on system levels (Sustain) and automatically removes excess ships. The system then highlights occupied sectors. The player selects which sectors to score. The system calculates points based on controlled systems and updates the global score.|

---

### HU-26: Expand Phase (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/125)
|Description|
|-----------|
|As a Player, I want to execute the Expand command so that I can deploy new ships to the systems I currently control.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|The system highlights all System Hexes currently controlled by the player. The player selects a number of system and for each one chooses the number of ships to add (limited by the value of the played Expand card). The system updates the board with the new ships.|

---

### HU-27: Explore Phase (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/126)
|Description|
|-----------|
|As a Player, I want to execute the Explore command so that I can move my fleets to new hexes according to movement rules.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|The system highlights the player's fleets on his occupied system hexes. The player selects a fleet to move and adds the amount of ships he wants to move. Then he can move in a path of up to three hexes, leaving or picking up ships along the way. When the player has 1-3 steps moving more than 0 ships he can decide to finish this explore move. This process repeats until all explore moves the player has according to the number of explore cards choosen in this round are exhausted.|

---

### HU-27: Exterminate Phase (https://github.com/gii-is-DP1/dp1-2025-2026-li-1/issues/127)
|Description|
|-----------|
|As a Player, I want to execute the Exterminate command so that I can invade systems controlled by other players or neutralize enemy fleets.|

|Mockups|
|--------|
|-|

|Interactions|
|------------|
|The system highlights valid invasion targets (systems or hexes occupied by opponents that are within range of the player's ships). The player selects their attacking fleet and the target enemy system. The system calculates the battle results based on the ship counts, removing destroyed ships from the board and updating control of the system if applicable.|

## Conceptual Systems Diagram


```mermaid

%%{init:{
  "theme":"base",
  "themeVariables":{
    "primaryColor":"#eef4ff",
    "tertiaryColor":"#f5f7fb",
    "fontFamily":"Inter,Segoe UI,Roboto,sans-serif",
    "lineColor":"#6b7280",
    "textColor":"#111827"
  }
}}%%

classDiagram
direction TB
hide methods
hide attributes

class Game{
    roundNumber
    currentPlayers
    currentGameMaster
}

class Player{
    username
    password
    achievements

}
class AIPlayer{
    difficulty
}
class GameMaster

class GameObject { <<interface>> }
class Map
class Hex{
    coordinate
    neighbours
}
class SystemHex{
    SystemLevel
    controlledBy
}
SystemHex --> Player
class Ship
class Card{
    type
}
class Exterminate
class Expand
class Explore
class Sector{
    Hexes
}

class NonSystemHex{
    
}


Player <|-- AIPlayer
Player <|-- GameMaster
Sector o-- Hex

Game --> Player : always 3
Game ..> Map : Unique
Player --> Player

GameObject <|-- Map
GameObject <|-- Card
GameObject <|-- Ship

Map <|-- Hex : always 40
Map <|-- Sector : always 9
Hex <|-- SystemHex : 25
Hex <|-- NonSystemHex : 15

Hex o-- Hex
Card <|-- Exterminate
Card <|-- Expand
Card <|-- Explore

Hex  "max HexLevel + 1" o-- " " Ship
Player "max 15"         o-- " " Ship
Player "always - or 3"  o-- " " Card
```
## Buisness Rules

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
