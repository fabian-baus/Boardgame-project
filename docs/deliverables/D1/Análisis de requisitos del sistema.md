# Documento de análisis de requisitos del sistema
**Asignatura:** Diseño y Pruebas (Grado en Ingeniería del Software, Universidad de Sevilla)  
**Curso académico:** <!-- p.ej., 2025/2026 -->  
**Grupo/Equipo:** <!-- p.ej., L4-03 Equipo 33 -->  
**Nombre del proyecto:** <!-- p. ej. Petris -->  
**Repositorio:** <!-- URL del repo -->  
**Integrantes (máx. 6):** <!-- Nombre Apellidos (US-Id / correo @us.es) -->

_Esta es una plantilla que sirve como guía para realizar este entregable. Por favor, mantén las mismas secciones y los contenidos que se indican para poder hacer su revisión más ágil._ 

## Introducción

_En esta sección debes describir de manera general cual es la funcionalidad del proyecto a rasgos generales. ¿Qué valor puede aportar? ¿Qué objetivos pretendemos alcanzar con su implementación? ¿Cuántos jugadores pueden intervenir en una partida como máximo y como mínimo? ¿Cómo se desarrolla normalmente una partida?¿Cuánto suelen durar?¿Cuando termina la partida?¿Cuantos puntos gana cada jugador o cual es el criterio para elegir al vencedor?_

[Enlace al vídeo de explicación de las reglas del juego / partida jugada por el grupo](http://youtube.com)

## Tipos de Usuarios / Roles

< Nombre Rol >: < Breve descripción del rol >

_Ej1: Propietario: Dueño de una o varias mascota que viene a la clínica para mantenerla sana y cuidar de su salud._

_Ej2: Veterinario: Profesional de la salud animal con titulación universitaria homologada, está registrado en la clínica y se encarga de realizar diagnósticos y recetar tratamientos. Además mantiene actualizado el vademécum._

_Ej3: Administrador: Dueño de la clínica que se encarga de dar de alta veterinarios y gestionar la información registrada en la aplicación de la clínica._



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
### R-< X > < Nombre Regla de negocio >
_< Descripción de la restricción a imponer >_

_Ej:_ 
### R1 – Diagnósticos imposibles
El diagnóstico debe estar asociado a una enfermedad que es compatible con el tipo de mascota de su visita relacionada. Por ejemplo, no podemos establecer como enfermedad diagnosticada una otitis cuando la visita está asociada a una mascota que es un pez, porque éstos no tienen orejas ni oídos (y por tanto no será uno de los tipos de mascota asociados a la enfermedad otitis en el vademecum).

…

_Muchas de las reglas del juego se transformarán en nuestro caso en reglas de negocio, por ejemplo, “la carta X solo podrá jugarse en la ronda Y si en la ronda anterior se jugó la carta Z”, o “en caso de que un jugador quede eliminado el turno cambia de sentido”_

