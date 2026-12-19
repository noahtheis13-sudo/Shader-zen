# Shader Zen

Hybride **Java-/Rust-Fabric-Cheat-Mod** für **Minecraft 26.3** und **Windows x64**, ausschließlich für Singleplayer-Welten.

## Funktionen

| Standardtaste | Funktion | Verhalten |
| --- | --- | --- |
| `R` | Fly | Aktiviert den kreativen Flug und stellt beim Ausschalten die vorherigen Flugrechte wieder her. |
| `V` | Speed | Schaltet Speed mit der gewählten Stufe ein oder aus und stellt die ursprünglichen Werte beim Ausschalten wieder her. |
| `N` | Speed-Stufe | Wechselt zwischen **1,5×, 2,5×, 5× und 10×**; bei aktivem Speed wird die neue Stufe sofort angewendet. |
| `B` | Fullbright | Nutzt einen synchronisierten Nachtsicht-Effekt und stellt einen vorher vorhandenen Nachtsicht-Effekt beim Ausschalten wieder her. |
| `J` | NoClip | Deaktiviert Kollisionen und aktiviert Flugbewegung; beim Ausschalten werden `noPhysics` und Flugrechte wiederhergestellt. Fly und NoClip lösen einander sauber ab. |
| `X` | XRay | Blendet alle Blöcke außer den konfigurierten Zielblöcken aus und kompiliert die Chunk-Darstellung beim Umschalten neu. |
| `K` | Reach | Vervielfacht Block- und Entitätsreichweite mit dem gewählten Faktor und stellt die Attribut-Basiswerte beim Ausschalten wieder her. |
| `Y` | Reach-Stufe | Wechselt zwischen **1,25×, 1,5×, 1,75× und 2,0×**; bei aktivem Reach wird der neue Faktor sofort angewendet. |
| `I` | NoFall | Setzt den Attribut-Basiswert für Fallschaden auf **0** und stellt den ursprünglichen Wert beim Ausschalten wieder her. |
| `Z` | FastBreak | Vervielfacht die Block-Abbaugeschwindigkeit mit **3×** und stellt den ursprünglichen Attribut-Basiswert beim Ausschalten wieder her. |
| `F6` | AutoSprint | Hält die vanilla Sprint-Taste gedrückt, pausiert bei geöffneten Screens und stellt ihren vorherigen Zustand wieder her. Vanilla-Bedingungen wie Vorwärtsbewegung und ausreichend Hunger bleiben bestehen. |
| `F7` | HighJump | Vervielfacht die Sprungkraft mit **1,5×** und stellt den ursprünglichen `JUMP_STRENGTH`-Basiswert beim Ausschalten wieder her. |
| `F8` | Step | Setzt die Schrittstufe auf **2 Blöcke** und stellt den ursprünglichen `STEP_HEIGHT`-Basiswert beim Ausschalten wieder her. |
| `F9` | FakeLag | Verzögert ausgehende Movement-Pakete um **10 Ticks**; andere Pakete bleiben unverändert. Beim Ausschalten oder Panik werden wartende Pakete in FIFO-Reihenfolge ausgegeben. |
| `F10` | Entity ESP | Zeigt Entitäten bis **32 Blöcke** als Overlay mit Name, Distanz und Markierung durch Wände. |
| `F12` | Block ESP | Zeigt Blöcke aus der XRay-Liste bis **12 Blöcke** als Overlay durch Wände; die Suche wird alle 10 Ticks aktualisiert und auf die 128 nächsten Ziele begrenzt. |
| `C` | AutoClick | Hält die vanilla Attack-Taste für Blöcke gedrückt und löst Entitätsangriffe im eingestellten CPS-Takt aus. Bei geöffneten Screens pausiert AutoClick. |
| `U` | AutoClick-CPS | Wechselt zwischen **4, 8, 12, 16 und 20 CPS**; die native Zeitsteuerung wird sofort angepasst. |
| `H` | HUD | Schaltet die Anzeige aktiver Cheats und ihrer aktuellen Werte ein oder aus. |
| `M` | Panik | Deaktiviert alle Cheats und blendet ESP aus; wartende FakeLag-Pakete werden ausgegeben. Anschließend werden Kollisionen, Flugrechte, Geschwindigkeiten, Reichweiten, Fallschaden, Abbaugeschwindigkeit, Sprungkraft, Schrittstufe, Attack-/Sprint-Taste, Nachtsicht und Blockdarstellung wiederhergestellt. |

Die Tasten können unter **Optionen → Steuerungen → Shader Zen** geändert werden. Aktive Werte werden alle **5 Ticks** geprüft und bei Bedarf korrigiert. Beim Verlassen oder Wechseln der Welt werden aktive Funktionen zurückgesetzt. Auf Multiplayer-Servern zeigt die Mod einen Hinweis an und aktiviert keine Funktionen.

## Konfiguration

Die Datei **`config/shaderzen.json`** speichert Speed-Stufe, Reach-Stufe, AutoClick-CPS, HUD-Sichtbarkeit und die XRay-Blockliste über Neustarts hinweg. Aktive Cheats werden aus Sicherheitsgründen nicht gespeichert. Defekte oder ungültige Konfigurationen fallen auf die Standardwerte zurück.

Die XRay-Liste steht im Array **`xrayBlocks`** und verwendet Minecraft-Block-IDs. Standardmäßig sind alle gängigen Erze einschließlich Deepslate-Varianten, Nether-Quarz, Nether-Gold und Ancient Debris enthalten. Eigene Liste vor dem Start bearbeiten, zum Beispiel:

```json
{
  "speedLevelIndex": 1,
  "reachLevelIndex": 1,
  "autoClickCpsIndex": 1,
  "hudEnabled": true,
  "xrayBlocks": [
    "minecraft:diamond_ore",
    "minecraft:deepslate_diamond_ore",
    "minecraft:ancient_debris"
  ]
}
```

## FakeLag und ESP

FakeLag fängt ausschließlich `ServerboundMovePlayerPacket` über einen Client-Packet-Mixin ab und legt sie für 10 Ticks in eine FIFO-Queue. Beim normalen Ausschalten und bei Panik werden die wartenden Pakete an dieselbe Verbindung ausgegeben; beim Weltwechsel oder Schließen werden sie verworfen, damit keine alten Bewegungspakete an eine neue Verbindung gelangen.

Entity ESP und Block ESP sind **Overlay-Tracker**, keine 3D-Boxen: Die vanilla Methode `GameRenderer.projectPointToScreen` projiziert das Ziel auf den Bildschirm. Name, Distanz und eine farbige Markierung werden ohne Okklusionsprüfung gezeichnet und sind daher auch durch Wände sichtbar. Bei geöffneten Screens wird das Overlay ausgeblendet; die separate HUD-Taste `H` schaltet nur die Cheat-Statusliste um. Block ESP verwendet dieselbe `xrayBlocks`-Liste wie XRay.

## Java-/Rust-Aufteilung

Rust besitzt die Aktivierungszustände einschließlich erweiterter 64-Bit-Flags, Flug-, Speed-, NoClip-, Reach-, NoFall-, FastBreak-, HighJump- und Step-Snapshots, die Speed-Stufen, das Reapply-Timing und die CPS-genaue AutoClick-Zeitsteuerung. Java übernimmt die Fabric- und Minecraft-Aufrufe, Attribut-, Angriffs- und Input-Steuerung, die FakeLag-Queue und den Packet-Mixin, die ESP-Projektion und Blocksuche, das HUD, die JSON-Konfiguration, den XRay-Render-Mixin, die Nachtsicht-Objekte und die JNI-Bridge. Die Windows-DLL liegt unter `natives/windows-x86_64/shaderzen_native.dll` im JAR, wird beim Start in ein temporäres Verzeichnis entpackt und mit `System.load` geladen.

## Build

Voraussetzungen sind **Java 25** und ein stabiles **Rust-Toolchain**.

Unter Windows wird standardmäßig das Target `x86_64-pc-windows-msvc` verwendet; dafür werden die Visual Studio Build Tools mit C++-Unterstützung benötigt. Unter Linux wird standardmäßig `x86_64-pc-windows-gnu` verwendet:

```bash
rustup target add x86_64-pc-windows-gnu
sudo apt-get install gcc-mingw-w64-x86-64
./gradlew build
```

Der Build führt die Rust-Unit-Tests sowie Konfigurations-, FakeLag- und ESP-Mathematik-Smoke-Tests aus, kompiliert die Windows-DLL und packt sie in das Mod-JAR. Unter Windows läuft zusätzlich der native JNI-Smoke-Test. Das Ergebnis liegt unter `build/libs/shader-zen-1.0.0.jar`. Für die Verwendung werden **Fabric Loader 0.20.1 oder neuer** und **Fabric API 0.170.0+26.3** benötigt.

## Lizenz

CC0-1.0, entsprechend der Fabric-Projektvorlage.
