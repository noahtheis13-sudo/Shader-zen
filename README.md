# Shader Zen

Hybride **Java-/Rust-Fabric-Cheat-Mod** für **Minecraft 26.3** und **Windows x64**, ausschließlich für Singleplayer-Welten.

## Steuerung

Es gibt nur noch zwei registrierte Tasten:

- **`F6`** öffnet und schließt das zentrale **Shader-Zen-Menü**.
- **`M`** deaktiviert sofort alle Cheats (**Panik**) und stellt die ursprünglichen Spielwerte wieder her. Im Menü gibt es zusätzlich einen dauerhaften **Panik-Button**. Während das Blocklisten-Textfeld fokussiert ist, kann `M` normal als Buchstabe eingegeben werden.

Das Menü pausiert eine Singleplayer-Welt nicht. Es enthält drei Reiter:

1. **Cheats:** alle Funktionen einschließlich HUD einzeln ein- und ausschalten.
2. **Werte:** alle Stufen durch Klicken wechseln; aktive Funktionen übernehmen neue Werte sofort.
3. **Blöcke:** gemeinsame XRay-/Block-ESP-Liste als komma- oder leerzeichengetrennte Minecraft-IDs bearbeiten, speichern oder auf die Standardliste zurücksetzen.

Die beiden Tasten können unter **Optionen → Steuerungen → Shader Zen** geändert werden.

## Funktionen und einstellbare Werte

| Funktion | Verhalten | Einstellbare Stufen |
| --- | --- | --- |
| Fly | Aktiviert kreativen Flug und stellt beim Ausschalten die vorherigen Flugrechte wieder her. | an/aus |
| Speed | Vervielfacht Lauf- und Fluggeschwindigkeit. | **1,5×, 2,5×, 5×, 10×** |
| Fullbright | Nutzt synchronisierte Nachtsicht und stellt einen vorherigen Effekt wieder her. | an/aus |
| NoClip | Deaktiviert Kollisionen und aktiviert Flugbewegung; Fly und NoClip lösen einander sauber ab. | an/aus |
| XRay | Blendet alle Blöcke außer den konfigurierten Zielblöcken aus. | an/aus, Blockliste |
| Reach | Vervielfacht Block- und Entitätsreichweite. | **1,25×, 1,5×, 1,75×, 2×** |
| NoFall | Setzt den Fallschaden-Multiplikator auf **0**. | an/aus |
| FastBreak | Vervielfacht die Block-Abbaugeschwindigkeit. | **2×, 3×, 5×** |
| AutoSprint | Hält die vanilla Sprint-Taste gedrückt; bei geöffneten Screens pausiert die Funktion. | an/aus |
| HighJump | Vervielfacht die Sprungkraft. | **1,25×, 1,5×, 2×** |
| Step | Setzt die Schrittstufe. | **1, 2, 3, 4 Blöcke** |
| FakeLag | Verzögert ausgehende Movement-Pakete in einer FIFO-Queue. | **5, 10, 20, 40 Ticks** |
| Entity ESP | Zeigt Entitäten mit Name, Distanz und Markierung durch Wände. | **16, 32, 64 Blöcke** |
| Block ESP | Zeigt Zielblöcke aus der XRay-Liste durch Wände. | **8, 12, 16, 24 Blöcke** |
| AutoClick | Hält die Attack-Taste für Blöcke gedrückt und taktet Entitätsangriffe. | **4, 8, 12, 16, 20 CPS** |
| HUD | Zeigt aktive Cheats und ihre aktuellen Werte. | an/aus |

Aktive Attribut- und Flugwerte werden alle **5 Ticks** geprüft und bei Bedarf korrigiert. Beim Verlassen oder Wechseln der Welt werden aktive Funktionen zurückgesetzt. Auf Multiplayer-Servern zeigt die Mod einen Hinweis an und aktiviert keine Funktionen.

## Konfiguration

**`config/shaderzen.json`** speichert alle Menüstufen, die HUD-Sichtbarkeit und die Blockliste über Neustarts hinweg. Aktive Cheats werden nicht gespeichert. Ungültige Indizes werden begrenzt; defekte Konfigurationen fallen auf Standardwerte zurück.

```json
{
  "speedLevelIndex": 1,
  "reachLevelIndex": 1,
  "fastBreakLevelIndex": 1,
  "highJumpLevelIndex": 1,
  "stepHeightLevelIndex": 1,
  "autoClickCpsIndex": 1,
  "fakeLagTickLevelIndex": 1,
  "entityEspRangeLevelIndex": 1,
  "blockEspRangeLevelIndex": 1,
  "hudEnabled": true,
  "xrayBlocks": [
    "minecraft:diamond_ore",
    "minecraft:deepslate_diamond_ore",
    "minecraft:ancient_debris"
  ]
}
```

## FakeLag, ESP und Panik

FakeLag fängt ausschließlich `ServerboundMovePlayerPacket` über einen Client-Packet-Mixin ab. Beim normalen Ausschalten und bei Panik werden wartende Pakete an dieselbe Verbindung ausgegeben; beim Weltwechsel oder Schließen werden sie verworfen.

Entity ESP und Block ESP sind **Overlay-Tracker**, keine 3D-Boxen. Ziele werden mit `GameRenderer.projectPointToScreen` projiziert und ohne Okklusionsprüfung gezeichnet. Bei geöffneten Screens werden die Overlays ausgeblendet. Block ESP durchsucht die Umgebung alle 10 Ticks sowie nach jeder Konfigurationsänderung und begrenzt die Ausgabe auf die 128 nächsten Ziele.

Panik deaktiviert alle nativen Flags, blendet beide ESP-Overlays aus, gibt wartende FakeLag-Pakete aus und stellt Kollisionen, Flugrechte, Geschwindigkeiten, Reichweiten, Fallschaden, Abbaugeschwindigkeit, Sprungkraft, Schrittstufe, Attack-/Sprint-Taste, Nachtsicht und Blockdarstellung wieder her.

## Java-/Rust-Aufteilung

Rust besitzt die Aktivierungszustände einschließlich erweiterter 64-Bit-Flags, Snapshots, Speed-Stufen, Reapply-Timing und CPS-genaue AutoClick-Zeitsteuerung. Java übernimmt Fabric- und Minecraft-Aufrufe, Attribut- und Input-Steuerung, das Menü, die FakeLag-Queue, ESP-Projektion und Blocksuche, HUD, JSON-Konfiguration, XRay-Render-Mixin und JNI-Bridge. Die Windows-DLL liegt unter `natives/windows-x86_64/shaderzen_native.dll` im JAR, wird beim Start entpackt und mit `System.load` geladen.

## Build

Voraussetzungen sind **Java 25** und eine stabile **Rust-Toolchain**. Unter Linux wird standardmäßig das Windows-Ziel `x86_64-pc-windows-gnu` gebaut:

```bash
rustup target add x86_64-pc-windows-gnu
sudo apt-get install gcc-mingw-w64-x86-64
./gradlew build
```

Der Build führt die Rust-Unit-Tests sowie Konfigurations-, FakeLag- und ESP-Mathematik-Smoke-Tests aus, kompiliert die Windows-DLL und packt sie in das Mod-JAR. Unter Windows läuft zusätzlich der native JNI-Smoke-Test. Das Ergebnis liegt unter `build/libs/shader-zen-1.0.0.jar`. Benötigt werden **Fabric Loader 0.20.1 oder neuer** und **Fabric API 0.170.0+26.3**.

## Lizenz

CC0-1.0, entsprechend der Fabric-Projektvorlage.
