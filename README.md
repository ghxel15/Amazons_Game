# Game of the Amazons – 2.5D Strategy Game

## 1. Project Overview

Game of the Amazons is a turn-based strategy game developed in Java. The project uses Object-Oriented Programming principles, Java Swing, and Graphics2D to create a 2.5D isometric game environment.

The game supports two-player mode and single-player mode against artificial intelligence.

This project was developed for the CS2001 Object-Oriented Programming course.

## 2. System Requirements

- Java Development Kit OpenJDK 26.0.1
- IntelliJ IDEA (recommended)
- Java Swing
- Windows, Linux, or macOS
- No external Java libraries are required.

## 3. Installation and Running

### Running with IntelliJ IDEA

1. Open IntelliJ IDEA.
2. Open the AmazonsGame project folder.
3. Configure JDK 21 as the Project SDK.
4. Mark the src folder as Sources Root.
5. Mark the resource folder as Resources Root.
6. Mark the test folder as Test Sources Root.
7. Open Main.java.
8. Run the main method.

### Running with a JAR File

After building the executable JAR file, open a terminal in its directory and use:

`java -jar AmazonsGame.jar`

## 4. Game Rules

- The game is played on a 10 × 10 board.
- Each player starts with four Amazons.
- White plays first.
- Amazons can move horizontally, vertically, or diagonally.
- Amazons cannot move through occupied or blocked cells.
- After moving an Amazon, the player must shoot an arrow.
- The arrow permanently blocks its target cell.
- A player loses when no legal movement is available.

## 5. Game Modes

### Player vs Player

Two human players play against each other on the same computer.

### Player vs AI

The human player controls the white Amazons, and the AI controls the black Amazons.

Three difficulty levels are available:

- Easy: Random legal move selection.
- Medium: Heuristic board evaluation.
- Hard: Limited-depth Minimax with Alpha-Beta pruning.

## 6. Game Features

- 2.5D isometric board rendering
- Amazon movement animations
- Arrow shooting animations
- Legal move highlighting
- Move history
- Undo and Redo
- Player vs Player mode
- Player vs AI mode
- Three AI difficulty levels
- Territory analysis
- Save and Load system
- Input validation
- Automatic winner detection
- Unsaved changes warning

## 7. User Guide

| Control | Description |
|---|---|
| New Game | Starts a new game. |
| Save Game | Saves the current game. |
| Save As | Saves the game to a different file. |
| Load Game | Loads a saved game. |
| Undo | Returns to a previous game state. |
| Redo | Restores an undone move. |
| Cancel Selection | Cancels the current incomplete action. |
| Show Legal Moves | Displays available target cells. |
| Show Territory | Displays territory analysis. |
| Exit | Closes the application. |

## 8. Artificial Intelligence

The project uses the Strategy Design Pattern for artificial intelligence.

The AIStrategy interface has three main implementations:

- RandomAI
- HeuristicAI
- MinimaxAI

The AI evaluates territory control, available movements, and trapped Amazons.

The Hard AI uses a limited search depth, candidate selection, Alpha-Beta pruning, and a target search time to reduce calculation costs.

AI calculations run in a background thread using SwingWorker to keep the graphical interface responsive.

## 9. Object-Oriented Programming

The project uses the following OOP principles:

- Encapsulation: Private fields and controlled access to game data.
- Abstraction: The abstract TurnPhase class.
- Inheritance: MoveAmazonPhase and ShootArrowPhase.
- Polymorphism: AIStrategy, RayValidator, and TurnPhase.
- Composition: Game contains Board, MoveHistory, and MoveExecutor objects.
- Interfaces: AIStrategy and RayValidator.

The project also uses Strategy, Factory, State, and Memento design patterns.

## 10. Project Structure

- src/model: Board, positions, players, moves, and game data.
- src/logic: Game rules, movement validation, turn management, and move history.
- src/gui: Swing windows, panels, and user interactions.
- src/rendering: Isometric graphics, assets, and animations.
- src/ai: Artificial intelligence strategies and board evaluation.
- src/analysis: Territory and mobility analysis.
- src/persistence: Save and Load operations.
- resource: Game images and graphical resources.
- test: Automated test classes.
- documentation: UML diagrams and project documentation.

## 11. Save File Format

Saved games use the .amazons file extension and UTF-8 text encoding.

The file contains:

1. Save format version.
2. Game mode.
3. AI difficulty.
4. Number of completed moves.
5. Move history.

Example:

    AMAZONS_SAVE_V1
    PLAYER_VS_AI
    HARD
    2
    WHITE,6,0,6,4,2,4
    BLACK,0,3,4,3,5,3

The application validates saved moves before replacing the current game state.

Temporary files and atomic file replacement are used to reduce the risk of damaged save files.

## 12. Testing

The project includes 12 automated test suites:

1. BoardTest
2. ValidatorTest
3. TurnPhaseTest
4. MoveHistoryTest
5. TerritoryAnalyzerTest
6. RandomAITest
7. HeuristicAITest
8. MinimaxAITest
9. SaveLoadTest
10. GamePersistenceTest
11. GameOverTest
12. DesignEvaluationTest

To run all automated tests, open AllTests.java and run its main method.

Expected final output:

    ALL 12 TEST SUITES PASSED

Manual GUI tests cover game controls, animations, AI behavior, file handling, and input validation.

## 13. Design Evaluation

An additional AI strategy named FirstLegalAI was created for design evaluation.

This strategy implements the existing AIStrategy interface without changing the main game classes.

DesignEvaluationTest checks its compatibility with the existing movement and arrow systems.

## 14. Known Limitations

- The game supports local gameplay only.
- Online multiplayer is not available.
- The Hard AI does not search every possible move.
- AI difficulty levels do not guarantee a specific winning rate.
- Incomplete turns cannot be saved.
- The Redo stack is not stored in save files.
- Some file systems may not support atomic file replacement.
- AI performance may depend on computer hardware.

## 15. UML Class Diagram

The UML diagram is available in the documentation folder.

- ClassDiagram.puml
- UML_Class_Diagram.png
- UML_Class_Diagram.svg

## 16. Development Tools

- Java
- IntelliJ IDEA
- Java Swing
- Graphics2D
- PlantUML
- Git
- ChatGPT

## 17. AI Tool Usage

ChatGPT was used during the development process to assist with project planning, code generation, debugging, testing, and documentation.

AI-assisted code and documentation must be reviewed and verified by the project team.

## 18. References

- Oracle Java Documentation: https://docs.oracle.com/en/java/
- Java Swing Documentation: https://docs.oracle.com/javase/tutorial/uiswing/
- PlantUML Documentation: https://plantuml.com/
- Game of the Amazons: https://en.wikipedia.org/wiki/Game_of_the_Amazons

## 19. Project Team

- Student 1: [Full Name – Student ID]
- Student 2: [Full Name – Student ID]

Course: CS2001 – Object-Oriented Programming

University: Antalya Bilim University

Academic Year: 2026–2027