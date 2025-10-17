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

![Descomposición en componentes de la interfaz de estadísticas](https://github.com/gii-is-DP1/react-petclinic/assets/756431/12b36c37-39ed-422e-b8d9-56c94753cbdc)

 App – Main component of the application

$\color{orange}{\textsf{NavBar – Side navigation bar}}$

$\color{darkred}{\textsf{[ NavButton ]. Displays a navigation button with an associated icon.}}$

$\color{darkblue}{\textsf{UserNotificationArea – Area for notifications and identification of the current user}}$

$\color{blue}{\textsf{MetricsBar – In this component the main game metrics are displayed. 4 metrics will be shown: games played, points earned, total time, and cards played.}}$

$\color{darkgreen}{\textsf{[ MetricWell ] – Provides the value and the weekly increment of a specific metric. }}$

$\color{purple}{\textsf{GamesEvolutionChart – Shows the trend of evolution in the last 4 months regarding games played, won, lost, and abandoned.}}$

$\color{yellow}{\textsf{PopularCardsChart – Shows the proportion of the N (configuration parameter) most played cards in the game by the player.}}$

$\color{red}{\textsf{FrequentCoPlayersTable – Shows the players with whom most games have been played (in groups of M, where M is a parameter defined by the component’s configuration). Specifically, the name, date of the last game, player’s location, percentage of games played by both in which the user has won, and whether the player is a friend of the user will be displayed.}}$ 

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
