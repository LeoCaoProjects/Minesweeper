# Minesweeper

A desktop minesweeper game I built for my program design and construction course in 2025. I used java and swing for the app, with an embedded apache derby database for player profiles, saved games and stats.

<br>

![Sign in and profile screens, with captions below each image](screenshots/signin-profile.png)

![Easy and hard boards, with captions below each image](screenshots/easy-hard.png)

Object oriented programming with inheritance, polymorphism, encapsulation, abstract classes and interfaces. Working with arrays, lists, maps and recursion.

Building desktop interfaces with swing, layout managers and event listeners, while keeping the interface, game logic and database code separate. Using sql and jdbc with an embedded apache derby database.

Input validation, exception handling and unit testing with junit. Building and running tests with maven, and using git and github for version control.

## Running locally

Install JDK 21 and Maven, then download or clone this project. From the project folder, run:

```bash
mvn compile exec:java "-Dexec.mainClass=minesweeper.MainGUI"
```

Choose a username to get started. Left-click to reveal a cell and right-click to flag it. The local database is created automatically in `MineDB`; no database server is needed.

Run the tests with:

```bash
mvn test
```
