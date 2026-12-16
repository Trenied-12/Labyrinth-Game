# Labyrinth-Game

Ein 2D-Rätselspiel in Java: Man sucht sich den Weg durch Labyrinthe, sammelt Schlüssel und Münzen, weicht Fallen aus und erreicht den Ausgang. Dazu gibt es einen eigenen Level-Editor.

**Selbst entwickelt · Java (Swing) · Juli bis November 2024 · aktuelle Version 2.2**

## Funktionen

- **Zwei Spielmodi:** fertig gestaltete Level und zufällig erzeugte Labyrinthe, die mit jedem geschafften Level größer werden
- **Eigener Labyrinth-Generator** (`src/system/MazeGenerator.java`)
- **Viele Spielelemente:** Schlüssel und Schlösser, Türen, Münzen, Druckplatten (auch senkrecht und waagerecht), Fallen, Teleporter, zerstörbare Kisten, Scheinwände und Barrieren
- **Level-Editor:** eigene Level bauen, mit Rückgängig/Wiederholen, Zoom und Ziehen; Level lassen sich exportieren und per Drag & Drop wieder importieren
- **Soundeffekte**, Spielfortschritt wird gespeichert
- **Automatische Updates:** das Spiel prüft beim Start, ob es eine neue Version gibt, und lädt sie von diesem Repository

## Starten

Voraussetzung: Java 16 oder neuer.

1. [`LabyrinthGame-2.2.jar`](LabyrinthGame-2.2.jar) herunterladen
2. Doppelklick auf die Datei oder in der Konsole:

```
java -jar LabyrinthGame-2.2.jar
```

## Aufbau des Codes

| Ordner | Inhalt |
|---|---|
| `src/system/` | Programmstart, Labyrinth-Generator, Sounds |
| `src/gui/` | Hauptmenü, Spiel, zufälliger Modus, Level-Editor, Block-Grafiken |
| `src/data/` | Speichern und Laden, Update-Funktion |

## Hinweis zu den Dateien im Hauptordner

Die JAR-Dateien aller Versionen sowie `BlockData.zip`, `LevelData.zip` und `Versions` werden von der Update-Funktion des Spiels direkt aus diesem Repository geladen. Sie bleiben deshalb an ihrem Platz. Die Versionshistorie mit allen Änderungen steht in [`Versions`](Versions).
