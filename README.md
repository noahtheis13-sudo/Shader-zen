# Shader Zen

Fabric-Cheat-Mod für **Minecraft 26.3**, ausschließlich für Singleplayer-Welten.

## Funktionen

| Standardtaste | Funktion | Verhalten |
| --- | --- | --- |
| `R` | Fly | Aktiviert den kreativen Flug und stellt beim Ausschalten die vorherigen Flugrechte wieder her. |
| `V` | Speed | Vervielfacht Lauf- und Fluggeschwindigkeit mit Faktor 2,5 und stellt die ursprünglichen Werte beim Ausschalten wieder her. |
| `B` | Fullbright | Nutzt einen synchronisierten Nachtsicht-Effekt und stellt einen vorher vorhandenen Nachtsicht-Effekt beim Ausschalten wieder her. |

Die Tasten können unter **Optionen → Steuerungen → Shader Zen** geändert werden. Beim Verlassen oder Wechseln der Welt werden aktive Funktionen zurückgesetzt. Auf Multiplayer-Servern zeigt die Mod einen Hinweis an und aktiviert keine Funktionen.

## Build

Voraussetzung ist **Java 25**.

```bash
./gradlew build
```

Das Mod-JAR wird unter `build/libs/shader-zen-1.0.0.jar` erzeugt. Für die Verwendung werden **Fabric Loader 0.20.1 oder neuer** und **Fabric API 0.170.0+26.3** benötigt.

## Lizenz

CC0-1.0, entsprechend der Fabric-Projektvorlage.
