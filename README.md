# Outpost Meridian – Inventory System

Outpost Meridian er et konsolbaseret inventory-system udviklet i Java.
Spilleren kan vælge en karakter og administrere karakterens genstande.

## Funktioner

- Vælg en karakter, og se karakterens inventory.
- Tilføj og fjern genstande.
- Søg efter genstande, og sortér indholdet af dit inventory.
- Udstyr karakteren med våben.
- Lås flere pladser op, og hold øje med vægt og ledig plads.

## Teknologier

Java 26, MySQL, Maven og IntelliJ IDEA.

## Sådan starter du programmet

1. Klon projektet fra GitHub.
2. Åbn projektet i IntelliJ IDEA med JDK 26, og indlæs Maven-afhængighederne.
3. Kør først [Database.sql](src/Database.sql) og derefter [DatabaseInputs.sql](src/DatabaseInputs.sql) i MySQL.
4. Tilpas forbindelsen til din lokale MySQL-database i [DatabaseConnection.java](src/main/java/org/example/database/DatabaseConnection.java).
5. Kør [Main.java](src/main/java/org/example/Main.java) i IntelliJ IDEA.

## Udviklere

Gruppe 5 – Datamatiker, 1. semester.
