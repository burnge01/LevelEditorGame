# LevelEditorGame

Project Title: Level Editor Game

A simple level editor platform for users to design and play levels. Our application includes the Editor Mode, Play Mode, and the ability to save/load designed levels.

- Gabe Burns - burnge01@pfw.edu
  - Roles: Developer, Project Coordinator
- Gabe Martinez - martgw01@pfw.edu
  - Roles: Developer, Asset Designer
- Lucas Wilson - wilslc01@pfw.edu
  - Roles: Developer, Gameplay Designer

## Prerequisites

- `JDK`: 21 (Language Level 17)
- `IDE`: IntelliJ IDEA
- `libGDX`: 1.14.2

## Installation/configuration

- Either download and unzip the zip file version repository, or clone the repository from GitHub.
- In IntelliJ IDEA, open the project (File > Open) and select the repository folder.
- Let sync and Gradle load.

## Instructions (Build, execution, test, sample use)

Controls

- `Pause Menu`: Esc or P during Editor Mode or Play Mode
- `Place/Drag/Move Already-Placed Object`: Left Mouse (+drag)
- `Delete Object`: Right Mouse
- `Pan Editor`: Middle Mouse drag
- `Control Player`: WASD or Arrow Keys, and Space Bar

Build/Execution

- In IntelliJ IDEA, project loaded.
- Open lwjgl3 > src > main > java > io.github.burnge01.lwjgl3 > Lwjgl3Launcher.java
- Press 'Run' above or use shortcut Shift+F10.

Test

- Use testing package document (Deliverable 5). Manual testing required. FPS automatically logged during Play Mode in console.

Sample Use

- Open level editor
- Build a floor, place player, hazards, and goal
- Save the level, enter a name
- Play and complete the level
