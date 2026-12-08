
Player Progress Tracker

Course project for Programming Principles (UNWE).

Author: Sumaya Alkaf, student ID 24180283, group 1364

A Java Swing desktop application that connects to a Microsoft SQL Server database through JDBC and manages a table of players' game progress.

Features
Show all records (SELECT): the PlayerProgress table is displayed in a sortable table when the app starts and can be reloaded from the menu.
Add player record (INSERT): a form for entering a new record (Play ID, Player, Game, Level, Highest Score).
Delete selected record (DELETE): deletes the row selected in the table.
Menu bar with File → Exit and a data menu for the options above.
Input and database errors are shown in dialog windows.


The script PlayerProgress.sql creates the table and adds three sample rows.


How to run

1-In SQL Server Management Studio, select your database and run PlayerProgress.sql.

2-Open PlayerProgressApp.java and set the connectionUrl field to your own server, database name, user and password:
java

String connectionUrl =
    "jdbc:sqlserver://localhost:1433;"
    + "DatabaseName=YOUR_DATABASE;encrypt=true;"
    + "trustServerCertificate=true;user=YOUR_USER;password=YOUR_PASSWORD";
    
3-Add mssql-jdbc-13.6.0.jre11.jar to the project classpath (in VS Code: Java Projects → Referenced Libraries → +).

4-Run PlayerProgressApp.java.

Files:
PlayerProgressApp.java – the application

PlayerProgress.sql – table creation script with sample data

mssql-jdbc-13.6.0.jre11.jar – Microsoft JDBC driver
