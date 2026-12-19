# Shader Zen

Hybride **Java-/Rust-Fabric-Cheat-Mod** für **Minecraft 26.3** und **Windows x64**, ausschließlich für Singleplayer-Welten.

## Funktionen

| Standardtaste | Funktion | Verhalten |
| --- | --- | --- |
| `R` | Fly | Aktiviert den kreativen Flug und stellt beim Ausschalten die vorherigen Flugrechte wieder her. |
| `V` | Speed | Vervielfacht Lauf- und Fluggeschwindigkeit mit Faktor 2,5 und stellt die ursprünglichen Werte beim Ausschalten wieder her. |
| `B` | Fullbright | Nutzt einen synchronisierten Nachtsicht-Effekt und stellt einen vorher vorhandenen Nachtsicht-Effekt beim Ausschalten wieder her. |

Die Tasten können unter **Optionen → Steuerungen → Shader Zen** geändert werden. Beim Verlassen oder Wechseln der Welt werden aktive Funktionen zurückgesetzt. Auf Multiplayer-Servern zeigt die Mod einen Hinweis an und aktiviert keine Funktionen.

## Java-/Rust-Aufteilung

Rust besitzt die Aktivierungszustände, Flug- und Speed-Snapshots, den Speed-Faktor sowie das Reapply-Timing. Java übernimmt die Fabric- und Minecraft-Aufrufe, die Nachtsicht-Objekte und die JNI-Bridge. Die Windows-DLL liegt unter `natives/windows-x86_64/shaderzen_native.dll` im JAR, wird beim Start in ein temporäres Verzeichnis entpackt und mit `System.load` geladen.

## Build

Voraussetzungen sind **Java 25** und ein stabiles **Rust-Toolchain**.

Unter Windows wird standardmäßig das Target `x86_64-pc-windows-msvc` verwendet; dafür werden die Visual Studio Build Tools mit C++-Unterstützung benötigt. Unter Linux wird standardmäßig `x86_64-pc-windows-gnu` verwendet:

```bash
rustup target add x86_64-pc-windows-gnu
sudo apt-get install gcc-mingw-w64-x86-64
./gradlew build
```

Der Build führt die Rust-Unit-Tests aus, kompiliert die Windows-DLL und packt sie in das Mod-JAR. Das Ergebnis liegt unter `build/libs/shader-zen-1.0.0.jar`. Für die Verwendung werden **Fabric Loader 0.20.1 oder neuer** und **Fabric API 0.170.0+26.3** benötigt.

## Lizenz

CC0-1.0, entsprechend der Fabric-Projektvorlage.
