# Pocket Imperium
This is a small group project and the deliverable of the DP1 practical assignment. It's a web implementation of the board game Pocket Imperium, along with live service features such as accounts, friends lists, match history, achievements, and more.

The project uses React, Maven and Spring Boot.



### Quick Start

Start the backend with

```
./mvnw spring-boot:run
```
(or mvn spring-boot:run on linux).

Start the frontend with

```
cd frontend
npm start
```



## Working with React Pocket Imperium in your IDE

### Prerequisites
The following items should be installed in your system:
* Java 17 or newer.
* Node.js 18 or newer.
* git command line tool (https://help.github.com/articles/set-up-git)
* Your preferred IDE 
  * Eclipse with the m2e plugin. Note: when m2e is available, there is an m2 icon in `Help -> About` dialog. If m2e is
  not there, just follow the install process here: https://www.eclipse.org/m2e/
  * [Spring Tools Suite](https://spring.io/tools) (STS)
  * IntelliJ IDEA
  * [VS Code](https://code.visualstudio.com)

### Steps:

1) On the command line
```
git clone https://github.com/gii-is-DP1/dp1-2025-2026-li-1
```
2) Inside Eclipse or STS
```
File -> Import -> Maven -> Existing Maven project
```

Then either build on the command line `./mvnw generate-resources` or using the Eclipse launcher (right click on project and `Run As -> Maven install`) to generate the css. Run the application main method by right clicking on it and choosing `Run As -> Java Application`.

3) Inside IntelliJ IDEA

In the main menu, choose `File -> Open` and select the [pom.xml](pom.xml) file. Click on the `Open` button.

CSS files are generated from the Maven build. You can either build them on the command line `./mvnw generate-resources`
or right click on the `pocket-imperium` project then `Maven -> Generates sources and Update Folders`.

A run configuration named `PocketImperiumApplication` should have been created for you if you're using a recent Ultimate
version. Otherwise, run the application by right clicking on the `PetClinicApplication` main class and choosing
`Run 'PocketImperiumApplication'`.

4) Navigate to Petclinic
Visit [http://localhost:8080/](http://localhost:8080) in your browser.

## Controls

Currently, there are no keybinds in the game, but the full functionality is achieved only using the mouse.

## Credits

See pom.xml
