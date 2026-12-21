# RustPerf

Hybride **Java-/Rust-Fabric-Cheat-Mod** für **Minecraft 26.3** und **Windows x64**. Die clientseitigen Visuals **Entity ESP, Block ESP, XRay, Fullbright, Freecam, No Fog, HUD und das Menü** funktionieren auch im Multiplayer. Gameplay-Cheats, die Server-Zustände verändern, bleiben auf eine eigene Singleplayer-Welt mit integriertem Server beschränkt.

## Steuerung

Es gibt nur noch zwei registrierte Tasten:

- **`F6`** öffnet und schließt das zentrale **RustPerf-Menü**.
- **`M`** schaltet die aktiven Cheats aus und speichert genau diese Auswahl. Ein erneutes Drücken in derselben Welt stellt nur die zuvor mit `M` deaktivierten Funktionen wieder her, nicht pauschal alle verfügbaren Cheats. Im Menü gibt es zusätzlich einen **Panik-Button**, der alles ausschaltet und die gespeicherte Auswahl verwirft. Während eines der Textfelder fokussiert ist, kann `M` normal als Buchstabe eingegeben werden.

Das Menü pausiert eine Singleplayer-Welt nicht und lässt sich auch im Multiplayer öffnen. Beim erneuten Öffnen startet es auf dem zuletzt verwendeten Reiter (**`lastMenuPage`**). Es enthält fünf Reiter:

1. **Cheats:** allgemeine Funktionen einschließlich HUD und Coords-HUD einzeln ein- und ausschalten. Die Suche durchsucht alle **32 Cheats** über Reitergrenzen hinweg nach lokalisiertem Namen, interner ID oder Kategorie; **Enter** oder **Suchen** zeigt die nach Relevanz sortierten Ergebnisse; die Kategoriezeile begrenzt sie wahlweise auf **Alle, Favoriten, Cheats, ESP, XRay, Extras oder Combat** und zeigt die Trefferzahl; **Zurücksetzen** blendet Suchtext und Kategoriefilter aus. Über die Detailseite lassen sich Cheats als **Favoriten** markieren, die dann mit **★** gekennzeichnet sind. Bei niedrigen Fensterhöhen schalten Kopf-, Fuß- und Suchbereich auf eine kompakte Darstellung um, damit Ergebnisse und Einstellungen sofort sichtbar bleiben.
2. **ESP:** getrennte Bereiche für Entity ESP und Block ESP mit eigener Zielliste, Reichweite und Farbe. Ziele erhalten eine projizierte Rechteck-Umrandung. Neben sieben anklickbaren Palettefarben lässt sich pro Bereich eine eigene `#RRGGBB`-Farbe eingeben. Das beim Öffnen des Menüs angevisierte Entity beziehungsweise der Block lässt sich einzeln hinzufügen oder entfernen. Über **Entities/Blöcke in Tabelle suchen** öffnet sich eine durchsuchbare Tabelle aller registrierten Ziele mit Name, ID und Hinzufügen/Entfernen-Aktion; ein Zeilenklick speichert sofort, und die Liste lässt sich dort auch leeren. Über das zusätzliche Freitextfeld lassen sich eigene Block- beziehungsweise Entity-IDs direkt eingeben und mit **Hinzufügen** oder **Entfernen** übernehmen. Darunter verarbeitet ein mehrzeiliges Feld mehrere durch Zeilen, Kommas oder Leerzeichen getrennte IDs auf einmal; **Export** kopiert die aktuelle Liste in die Zwischenablage, **Import** ersetzt sie nach erfolgreicher Validierung durch den Feldinhalt. Über **Aktivliste (N)** öffnet sich eine separate Übersicht nur der aktivierten Ziele mit Gesamtanzahl und eigener Suche. Dort lassen sich Ziele einzeln oder als gefilterte Treffer entfernen, über **Bearbeiten** direkt anpassen und mit **Alle Ziele** zur vollständigen Tabelle zurückkehren. Aktivierte Ziele haben in der Tabelle zusätzlich **Bearbeiten**; dort lassen sich pro Ziel eine eigene `#RRGGBB`-Farbe und/oder Reichweite aktivieren. Deaktivierte Overrides verwenden weiter die Kategorie-Werte. Beide ESP-Bereiche haben einen eigenen **Through-Walls**-Schalter; bei deaktiviertem Through-Walls werden nur Ziele mit freier Sichtlinie angezeigt. Entity ESP bietet zusätzlich einen Gruppenfilter für **Alle, Spieler, Lebewesen, feindliche Mobs, andere Lebewesen und Nicht-Lebewesen**. Block ESP besitzt einen eigenen Filter für **Alle, Erze, Container, Baublöcke, natürliche Blöcke und Redstone**. In Übersicht und Detailseite besitzen beide ESP-Bereiche getrennte Einstellungen für **Scan-Intervall**, **Max. Ziele** und **Priorität** (**Nächste** oder **Blickzentrum**). Entity-ESP steht standardmäßig auf **Jedes Frame** und **Unbegrenzt**, Block-ESP auf **10 Ticks** und **128 Ziele**, wodurch das bisherige Standardverhalten erhalten bleibt. Zur **Darstellung** lassen sich pro Bereich **Namen**, **Distanz und deren Nachkommastellen**, **Rahmen** (**Vollständig, Ecken oder Aus**) samt **Rahmenstärke und -deckkraft**, **Tracers** samt **Tracer-Deckkraft**, **Flächenfüllung** samt **Fülldeckkraft**, **Textstil** (**Zielfarbe, Weiß oder ohne Hintergrund**), **Textschatten**, **Textdeckkraft**, **Text-Hintergrunddeckkraft und -Padding** sowie **max. Eckenlänge** getrennt einstellen. Standardmäßig bleiben Namen und Distanz sichtbar, der volle Rahmen und der bisherige Text mit Zielfarbe und dunklem Hintergrund erhalten sich, und die Füllung ist deaktiviert. Unter beiden Bereichen lassen sich unter **ESP-Ziel-Presets** die aktuelle Entity- und Block-Zielliste gemeinsam als benanntes Preset speichern. Ein Klick auf den Preset-Namen oder **Laden** wechselt beide Listen atomar; **Speichern** überschreibt ein Preset mit demselben Namen. Für **Umbenennen** wird der neue Name in das Namensfeld eingetragen, ohne ein vorhandenes Zielpreset zu überschreiben; **Löschen** entfernt die Preset-Datei sowie ihr Backup und verändert die aktive Auswahl nicht. Beim Überschreiben liegt die vorherige Version als **`name.json.bak`** bereit; **Backup wiederherstellen**, **Backup kopieren** und **Backup löschen** verwalten diese Sicherung, ohne die aktive ESP-Auswahl zu verändern. Die **Preset-Sortierung** wechselt zwischen **Name (A–Z)** und **Zuletzt geändert**, auch innerhalb der gefilterten Treffer. Die Zielseiten bieten zusätzlich **A–Z** zum alphabetischen Sortieren der jeweiligen ausgewählten Liste; die Karte **ESP-Schnellvorlagen** ergänzt im Standardmodus mit einem Klick Truhen/Shulker, Erze, Spieler oder gängige Gegner; im Entfernen-Modus werden stattdessen nur passende Ziele gelöscht.
3. **XRay:** separate XRay-Blockliste als komma- oder leerzeichengetrennte Minecraft-IDs bearbeiten, speichern oder auf die Standardliste zurücksetzen. **Export/Import** überträgt die Liste über die Zwischenablage wahlweise als **ID-Text** oder **JSON-Array** und ersetzend oder anhängend, **A–Z** sortiert und dedupliziert sie; die Schnellvorlagen **Erze hinzufügen** und **Wertvolle Blöcke hinzufügen** ergänzen nur fehlende IDs; **Vorlagen zum Entfernen verwenden** kehrt beide Aktionen um, ohne die XRay-Liste vollständig leeren zu dürfen.
4. **Extras:** AutoCrit, AutoBreachSwap, AutoMace, AutoEat, AutoGap, Anti Hunger, No Fog, AutoRespawn, AntiAFK, AutoTotem, InvMove, Hitbox Size, Kill Aura und AutoCraft sowie das AutoCraft-Zielrezept. **Rezept kopieren/einfügen** überträgt die normalisierte Rezept-ID über die Zwischenablage, **Standardrezept wiederherstellen** setzt `minecraft:crafting_table` zurück – jeweils auch in der AutoCraft-Detailseite. Der persistente **Rezeptverlauf** hält die letzten fünf normalisierten Rezept-IDs bereit; ein Verlaufseintrag füllt zunächst nur das Eingabefeld und wird mit **Rezept speichern** übernommen; **Verlauf löschen** entfernt alle älteren Einträge und behält das aktuelle Rezept.
5. **Combat:** Auto Stun Slam und Aim Assist sowie Aim-Reichweite, Aim-Stärke, Sichtfeld und maximalen Drehwinkel einstellen.

Das **RustPerf Control Center** verwendet ein modernisiertes dunkles Layout mit sanften Farbverläufen, abgerundeten Karten, Buttons und Eingabefeldern, dezentem Hintergrundraster, Statuspunkten und klareren Überschriften. Feste Sidebar, Kategorie-Karten, Aktiv-Zähler und farbige Ein-/Aus-Zustände bleiben erhalten. Ein Klick auf den **Namen eines Cheats** öffnet seine eigene Detailseite mit AN/AUS-Schalter und allen zugehörigen Einstellungen; über **Zurück** kehrt das Menü zur vorherigen Seite und Scrollposition zurück. Der kleine **AN/AUS-Button** direkt in der Cheat-Zeile schaltet weiterhin ohne Umweg um. Bei kleiner Fensterhöhe scrollt nur der Inhaltsbereich mit dem Mausrad; Navigation und Footer bleiben fix. Die beiden Tasten können unter **Optionen → Steuerungen → RustPerf** geändert werden.

Zum Master-Toggle gehören die exakte Flag-Maske, die Player-UUID, der integrierte Server beziehungsweise im Multiplayer die Client-Verbindung und die Client-Spielerinstanz. Ein Welt-, Server- oder Spielerwechsel, der Menü-Panik-Button und das Schließen der Mod verwerfen die gespeicherte Auswahl. Im Multiplayer werden nur die erlaubten Visual-Flags gespeichert und wiederhergestellt. Sind beim nächsten `M` manuell andere Funktionen aktiv, wird stattdessen diese neue aktuelle Auswahl gespeichert und deaktiviert. Ohne gespeicherte Auswahl zeigt `M` nur einen Hinweis an.

## Funktionen und einstellbare Werte

| Funktion | Verhalten | Einstellbare Werte |
| --- | --- | --- |
| Fly | Aktiviert kreativen Flug und stellt beim Ausschalten die vorherigen Flugrechte wieder her. | an/aus |
| Speed | Vervielfacht die Laufgeschwindigkeit über den Basiswert von `Attributes.MOVEMENT_SPEED` und separat die Fluggeschwindigkeit über `Abilities`. Beim Ausschalten werden beide Ausgangswerte wiederhergestellt. | **1,5×, 2,5×, 5×, 10×** |
| Fullbright | Nutzt im Singleplayer synchronisierte Nachtsicht und im Multiplayer einen ausschließlich lokalen Client-Effekt; ein vorheriger Effekt wird beim Ausschalten wiederhergestellt. | an/aus |
| Freecam | Entkoppelt die Kamera clientseitig vom Spieler. WASD bewegt die Kamera, **Leertaste/Shift** oben/unten, **Sprint** vervielfacht die Geschwindigkeit konfigurierbar und die Maus steuert ihre Blickrichtung. Position und Blickwinkel werden weich interpoliert; **Kamera zum Spieler zurücksetzen** liegt ohne zusätzliche Taste in der Detailseite. Die vanilla Bewegungseingabe des Spielers wird währenddessen pausiert; Ausschalten, Panik und Sitzungswechsel stellen die vorherige Perspektive wieder her. | **1–40 Blöcke/s, Standard 10; 16–512 Blöcke Maximaldistanz, Standard 128; Sprint 1,5×/2×/3×/4×, Standard 2×; Mausempfindlichkeit 0,05/0,10/0,15/0,20/0,30, Standard 0,15; Spieler anzeigen an/aus; Kamera-Reset** |
| No Fog | Verwendet beim Rendern den vorhandenen leeren Fog-Buffer für Welt und Umgebung, ohne den globalen vanilla Fog-Schalter zu verändern. Deaktivierung und Panik stellen den normalen Buffer im nächsten Frame wieder her. | an/aus |
| AutoRespawn | Sendet auf dem Todesbildschirm `LocalPlayer.respawn()` und wiederholt den Versuch im konfigurierten Intervall, standardmäßig alle **20 Ticks**, falls der Bildschirm offen bleibt. Im Hardcore-Modus bleibt die Funktion inaktiv. | an/aus, **1–100 Ticks**, Standard 20 |
| AntiAFK | Sendet sofort und danach im konfigurierten Intervall, standardmäßig alle **200 Ticks**, den aktuellen `ServerboundPlayerInputPacket`, ohne Position, Blickrichtung oder Angriff-Cooldown zu verändern. | an/aus, **20–1000 Ticks**, Standard 200 |
| NoClip | Deaktiviert Kollisionen und aktiviert Flugbewegung; Fly und NoClip lösen einander sauber ab. | an/aus |
| XRay | Blendet alle Blöcke außer den konfigurierten Zielblöcken aus. | an/aus, Blockliste |
| Reach | Vervielfacht Block- und Entitätsreichweite. | **1,25×, 1,5×, 1,75×, 2×** |
| NoFall | Setzt den Fallschaden-Multiplikator auf **0**. | an/aus |
| FastBreak | Vervielfacht die Block-Abbaugeschwindigkeit. | **2×, 3×, 5×** |
| AutoSprint | Hält die vanilla Sprint-Taste gedrückt; bei geöffneten Screens pausiert die Funktion. | an/aus |
| HighJump | Vervielfacht die Sprungkraft. | **1,25×, 1,5×, 2×** |
| Step | Setzt die Schrittstufe. | **1, 2, 3, 4 Blöcke** |
| FakeLag | Verzögert ausgehende Movement-Pakete in einer FIFO-Queue. | **1–100 Ticks** über Slider |
| Entity ESP | Umrandet nur explizit ausgewählte Entity-Typen mit Name, Distanz und konfigurierbarer Farbe durch Wände. | **1–1000 Blöcke, Standard 1000; 7 anklickbare Palettefarben plus `#RRGGBB`; durchsuchbare Ziel-Tabelle, Pro-Ziel-Overrides, Through-Walls, Gruppenfilter, Scan-Intervall, Ziel-Limit, Priorität, Tracers, 1–4 px Rahmenstärke, 0–3 Distanz-Nachkommastellen, Fülldeckkraft und Darstellungsoptionen** |
| Block ESP | Umrandet nur explizit ausgewählte Blöcke aus einer eigenen, von XRay getrennten Liste mit konfigurierbarer Farbe durch Wände. | **1–1000 Blöcke, Standard 1000; 7 anklickbare Palettefarben plus `#RRGGBB`; durchsuchbare Ziel-Tabelle, Pro-Ziel-Overrides, Through-Walls, Block-Gruppenfilter, Scan-Intervall, Ziel-Limit, Priorität, Tracers, 1–4 px Rahmenstärke, 0–3 Distanz-Nachkommastellen, Fülldeckkraft und Darstellungsoptionen** |
| AutoClick | Hält die Attack-Taste für Blöcke gedrückt und taktet Angriffe auf das Fadenkreuz-Ziel über vanilla `startAttack`, einschließlich dessen Item-, Reichweiten- und Piercing-Prüfungen. Timer und Ausführung pausieren bei geöffneten Screens, Tod, Zuschauermodus und aktiver Kill Aura. | **1–20 CPS** über Slider |
| AutoCrit | Setzt vor manuellen und automatischen Angriffen kurzzeitig die vanilla Bedingungen für einen kritischen Treffer und stellt Sprint-/Fallzustand danach wieder her. Die künstlich erzeugten Crit-Partikel und der Crit-Sound werden unterdrückt; normale Treffereffekte, Verzauberungseffekte und Schaden bleiben unverändert. Client und integrierter Server arbeiten paarweise ohne zusätzliche Movement-Pakete; vorhandene Mace-Fallhöhe bleibt erhalten. | an/aus |
| AutoBreachSwap | Wählt vor einem Angriff die beste Mace mit **Breach** und wechselt danach zurück. Manuell aus der Hotbar, bei Kill Aura auch aus dem Hauptinventar. | an/aus |
| AutoMace | Wählt beim Fallen eine Mace für den Angriff; AutoBreachSwap hat Vorrang. Manuell aus der Hotbar, bei Kill Aura auch aus dem Hauptinventar. | an/aus |
| Auto Stun Slam | Führt gegen ein blockierendes Ziel während des Falls zuerst einen Axt- und danach einen Mace-Angriff aus. Voraussetzung ist die vanilla Mace-Bedingung (`fallDistance > 1,5`, kein Fall Flying), feste Reichweite **3,35 Blöcke** und vorhandene Axt plus Mace. Hat Vorrang vor AutoBreachSwap und AutoMace. Der Mace-Follow-up bricht bei Tod oder Zuschauermodus ab; Slot- und Sprint-Zustände werden trotzdem immer wiederhergestellt. AutoCrit wird auf beide Teilangriffe angewendet. | an/aus |
| Aim Assist | Dreht die Kamera mit konfigurierbar maximal **4° pro Tick** sanft zum sichtbaren, angreifbaren und nicht alliierten LivingEntity-Ziel im standardmäßig **90°-Sichtfeld**. Eine Totzone verhindert minimales Zittern und eine Ziel-Hysterese vermeidet ständiges Wechseln zwischen ähnlich ausgerichteten Zielen; Zuschauer werden ignoriert und bei geöffneten Screens pausiert die Funktion. | **3, 4, 6, 8, 12 Blöcke; 2, 4, 7, 12, 18 % Stärke; 30–180° FOV; 1–8° max. Drehung/Tick; 0/4/8/12/20 % Zielbindung** |
| AutoEat | Wählt das beste vorhandene Lebensmittel und isst automatisch unter der eingestellten Hungergrenze; der vorherige Stack wird danach zurückgetauscht. | **1–20 Hunger** über Slider |
| AutoGap | Isst bei niedriger Gesundheit bevorzugt verzauberte Golden Apples, sonst normale Golden Apples. Hat Vorrang vor AutoEat, pausiert nach dem Essen konfigurierbar für standardmäßig 100 Ticks und stellt den vorherigen Stack beim Reset wieder her. | **1–20 HP** und **20–200 Ticks Cooldown**, Standard 100, über Slider |
| Anti Hunger | Verhindert Erschöpfung und pausiert den Hunger-Tick nur für den Singleplayer-Besitzer, ohne Hungerwerte künstlich zu setzen. Natürliche hungerbasierte Heilung und Verhungern pausieren ebenfalls; Essen bleibt möglich. | an/aus |
| AutoTotem | Tauscht bei niedriger Gesundheit ein vorhandenes Totem in die Offhand und stellt den Ausgangszustand nach der Gefahr oder beim Reset wieder her. | **1–20 HP** über Slider |
| InvMove | Erlaubt Bewegungstasten in Inventar- und Container-Screens; fokussierte Textfelder bleiben davon ausgenommen. | an/aus |
| Hitbox Size | Vergrößert oder verkleinert ausschließlich die eigene Kollisionsbox um ihre horizontale Mitte und die Fußposition. **Höhe und Breite** lassen sich getrennt einstellen; alte uniforme Konfigurationen werden beim Laden auf beide Achsen übernommen. Spielermodell, sichtbare Größe und das vanilla `SCALE`-Attribut bleiben unverändert. | **Höhe und Breite jeweils 0,5×, 0,75×, 1×, 1,25×, 1,5×, 2×** |
| Kill Aura | Greift das nächstgelegene sichtbare, nicht alliierte LivingEntity-Ziel im eingestellten Bereich an; Zuschauer werden ignoriert. Reichweite, Sichtlinie, vanilla Angriffs-Cooldowns und Piercing-Waffen werden respektiert. | **3, 4, 5, 6, 8 Blöcke; 1–20 CPS** über Slider |
| AutoCraft | Platziert ein freigeschaltetes Zielrezept im aktuell geöffneten 2×2- oder 3×3-Crafting-Menü und verschiebt das Ergebnis ins Inventar. | **1–100 Ticks** über Slider; Rezept-ID, fünf Einträge Rezeptverlauf und Verlauf löschen |
| HUD | Zeigt aktive Cheats und ihre aktuellen Werte; Position, Überschrift mit optionaler Aktivzahl, Panik-Hinweis, optionale alphabetische Sortierung, Textschatten, Abstände und Zeilenlimit sind getrennt einstellbar. Bei einem Limit fasst die letzte Zeile die Zahl ausgelassener Einträge zusammen. | an/aus, Position, Titel und Aktivzahl, Panik-Zeile, alphabetische Sortierung und Richtung, Textschatten, Hintergrund, Deckkraft, 0–20 px Padding, 0–10 px Zeilenabstand, 0–64 Zeilen (0 = unbegrenzt) |
| Coords-HUD | Zeigt standardmäßig oben rechts Position, Blickrichtung, Dimension und FPS. Optional kommen **Biom**, **Weltzeit**, **Tageszahl**, **Chunk-Koordinaten**, **Blocklicht** und **Himmelslicht** hinzu; Position, Nachkommastellen, Farbe, Textschatten, Hintergrund und Abstände sind getrennt einstellbar. Funktioniert unabhängig aktiver Cheats auch im Multiplayer. | an/aus, Position, 0–3 Nachkommastellen, sieben Palettefarben, Textschatten, Richtung, Dimension, Biom, Zeit, Tag, Chunk, Blocklicht, Himmelslicht und FPS jeweils an/aus, eigener Hintergrund, Deckkraft, 0–20 px Innenabstand und 0–10 px Zeilenabstand |

**Kill Aura** ist die bisherige **AutoAttack**-Funktion. Intern bleiben die Config-Schlüssel `autoAttack…` und das native Flag `AUTO_ATTACK_ENABLED` erhalten; es gibt keine zweite Angriffslogik.

Aktive Attribut- und Flugwerte werden alle **5 Ticks** geprüft und bei Bedarf korrigiert. Beim Verlassen oder Wechseln der Welt, der Client-Verbindung oder der Spielerinstanz werden aktive Funktionen zurückgesetzt. **Im Multiplayer sind nur Entity ESP, Block ESP, XRay, Fullbright, Freecam, No Fog, HUD und das Menü freigeschaltet.** Fly, Speed, NoClip, Reach, AutoClick, Kill Aura, AutoCraft, AutoEat, AutoTotem, Anti Hunger, FakeLag und die übrigen Gameplay-Funktionen bleiben gesperrt; ihr Schalter zeigt einen entsprechenden Hinweis. Eine Freigabe serverseitiger Funktionen auf einem fremden Server ist mit dieser reinen Client-Mod nicht möglich.

## Konfiguration

**`config/shaderzen.json`** speichert alle Menüstufen, die HUD-Sichtbarkeit, die Positionsanzeige (**`coordsHudEnabled`**, standardmäßig aus), die optionalen Richtungs-, Dimensions- und FPS-Zeilen (**`coordsHudShowDirection`**, **`coordsHudShowDimension`** und **`coordsHudShowFps`**, jeweils standardmäßig an), die HUD-Positionen (**`hudPosition`** und **`coordsHudPosition`**, je eine der vier Bildschirmecken; Standard oben links beziehungsweise oben rechts), die HUD-Hintergründe (**`hudBackgroundEnabled`**, standardmäßig an, und **`hudBackgroundOpacity`**, **0–100 %**, Standard 50), die XRay-Liste sowie die getrennten ESP-Ziellisten und -Farben über Neustarts hinweg. Die Slider speichern ihre Direktwerte als **`fakeLagTicks`**, **`autoClickCps`**, **`autoAttackCps`**, **`autoEatFoodLevel`**, **`autoGapHealth`**, **`autoTotemHealth`**, **`autoCraftIntervalTicks`**, **`entityEspRange`**, **`blockEspRange`**, **`freecamSpeed`** und **`freecamDistance`** sowie **`freecamShowPlayer`**; die alten Index-Schlüssel der anderen Slider bleiben lesbar und werden weiterhin mitgeschrieben. Beide ESP-Reichweiten beginnen bei **1000 Blöcken**; reine alte ESP-Index-Konfigurationen ohne Direktwerte werden beim Update auf 1000 migriert, während die Index-Schlüssel zur Kompatibilität weiter ausgegeben werden. Aktive Cheats werden nicht gespeichert. Ungültige Indizes und Werte werden begrenzt. Beim Speichern wird zuerst eine temporäre Datei geschrieben und diese anschließend möglichst atomar über die bestehende Config verschoben; die vorherige gültige Version liegt als **`shaderzen.json.bak`** bereit. Ist die Hauptdatei defekt oder fehlt sie, wird dieses Backup geladen, erst wenn auch es unlesbar ist fallen alle Werte auf Defaults zurück. Eine ungültige Hauptdatei überschreibt kein intaktes Backup, und temporäre Dateien werden nach Fehlern aufgeräumt. Unveränderte Slider-Werte lösen keinen erneuten Schreibzugriff aus. Die optionalen Pro-Ziel-Overrides liegen in **`entityEspTargetOverrides`** und **`blockEspTargetOverrides`** als Objekt nach Ziel-ID; `color` ist ein RGB-Integer und `range` eine Zahl von 1 bis 1000. Fehlende oder `null`-Felder verwenden die Kategorie-Werte. Overrides werden zusammen mit Profilen exportiert und importiert sowie beim Entfernen des zugehörigen Ziels automatisch gelöscht. **Through-Walls** wird über **`entityEspThroughWalls`** und **`blockEspThroughWalls`** gespeichert und ist standardmäßig aktiviert. Der Entity-Filter heißt **`entityEspGroup`** und akzeptiert `ALL`, `PLAYERS`, `LIVING`, `HOSTILE`, `OTHER_LIVING` oder `NON_LIVING`; fehlende oder ungültige Werte fallen auf `ALL` zurück. Der Block-Filter heißt **`blockEspGroup`** und akzeptiert `ALL`, `ORES`, `CONTAINERS`, `BUILDING`, `NATURAL` oder `REDSTONE`; fehlende oder ungültige Werte fallen ebenfalls auf `ALL` zurück. Die Darstellung wird über **`entityEspShowNames`**, **`blockEspShowNames`**, **`entityEspShowDistance`**, **`blockEspShowDistance`**, **`entityEspOutlineMode`**, **`blockEspOutlineMode`**, **`entityEspFill`**, **`blockEspFill`**, **`entityEspTextStyle`** und **`blockEspTextStyle`** gespeichert. Namen und Distanz sind standardmäßig aktiviert, die Füllung deaktiviert. Rahmenmodi akzeptieren `FULL`, `CORNERS` und `OFF` mit Fallback `FULL`; Textstile akzeptieren `TARGET`, `WHITE` und `PLAIN` mit Fallback `TARGET`. Die Performance-Einstellungen heißen **`entityEspScanInterval`**, **`blockEspScanInterval`**, **`entityEspMaxTargets`**, **`blockEspMaxTargets`**, **`entityEspPriority`** und **`blockEspPriority`**. Scan-Intervalle sind auf **0–100 Ticks** für Entities beziehungsweise **1–100 Ticks** für Blöcke begrenzt, Ziel-Limits auf **0–512** für Entities beziehungsweise **1–512** für Blöcke; `0` bedeutet hier **Jedes Frame** beziehungsweise **Unbegrenzt**. Prioritäten akzeptieren `NEAREST` und `LOOK_CENTER`, ungültige Werte fallen auf `NEAREST` zurück. Zusätzlich lassen sich im Reiter **Cheats** unter **Profile** alle Einstellungen als benannte Profile speichern, laden und löschen; die Profile liegen als einzelne JSON-Dateien unter **`config/shaderzen-profiles/`**. Die Profil-Suche filtert nur die Anzeige; **Profil-Sortierung** wechselt zwischen Name und zuletzt geändert. **Duplizieren** und **Umbenennen** verwenden den validierten Namen aus dem Namensfeld, ohne die aktive Config zu verändern oder vorhandene Ziele zu überschreiben. **JSON exportieren/importieren** überträgt das Profil über die Zwischenablage; der Import validiert das vollständige JSON vor dem Speichern und lädt es nicht in die aktive Config. Die Coords-Textfarbe wird als **`coordsHudColorIndex`** in derselben sieben Farben umfassenden Palette wie ESP gespeichert; Standard ist Index 0 beziehungsweise `0xFF55FFFF`. **AutoCraft-Rezeptverlauf** speichert die letzten fünf IDs unter **`autoCraftRecipeHistory`**, neueste zuerst und ohne Duplikate; ältere Configs ohne Verlauf werden mit dem aktuellen Rezept ergänzt. Beim Überschreiben eines Profils liegt dessen vorherige Version als **`name.json.bak`** bereit und erscheint nicht in Profillisten. **Backup wiederherstellen** validiert diese Datei, überschreibt das Profil über den normalen Speicherpfad und sichert dadurch den bisher aktuellen Stand als neues Backup, ohne die aktive Config zu laden. Umbenennen und Löschen berücksichtigen die zugehörige Backup-Datei ebenfalls. **Backup kopieren** validiert und überträgt die Sicherungsdatei über die Zwischenablage, **Backup löschen** entfernt nur diese Datei und erhält das Profil. **Aktive Config kopieren/einfügen** überträgt dagegen die aktuelle **`shaderzen.json`** direkt; ein Import wird vollständig validiert und erst danach über den Controller übernommen.

Die **Favoriten** stehen normalisiert und dedupliziert unter **`favoriteFeatures`**. **`hudShowTitle`** und **`hudTextShadow`** steuern Überschrift und Textschatten des Cheat-HUD; **`coordsHudDecimalPlaces`** (**0–3**, Standard 1) und **`coordsHudTextShadow`** steuern die Positionsanzeige. Für Entity und Block ESP existieren getrennte Schlüssel **`entityEspTracers`**/`**blockEspTracers`** (Standard aus), **`entityEspOutlineThickness`**/`**blockEspOutlineThickness`** (**1–4 px**, Standard 2), **`entityEspDistanceDecimals`**/`**blockEspDistanceDecimals`** (**0–3**, Standard 1) und **`entityEspFillOpacity`**/`**blockEspFillOpacity`** (**0–100 %**, Standard 19). Letzterer entspricht weiterhin genau dem bisherigen Alpha `0x30`; alle neuen Werte werden begrenzt und mit Profilen exportiert beziehungsweise importiert.

**`hudMaxLines`** begrenzt das Cheat-HUD auf **0–64 Zeilen**; Standard 0 bedeutet unbegrenzt, und bei einem positiven Limit weist die letzte Zeile mit **+N weitere Einträge** auf ausgelassene Einträge hin. Das Coords-HUD besitzt mit **`coordsHudBackgroundEnabled`**, **`coordsHudBackgroundOpacity`** (**0–100 %**, Standard 50) und **`coordsHudPadding`** (**0–20 px**, Standard 3) eigene Hintergrundeinstellungen. Fehlen die beiden Hintergrund-Schlüssel in einer alten Config, erbt das Coords-HUD einmalig **`hudBackgroundEnabled`** und **`hudBackgroundOpacity`**, damit bestehende Anpassung erhalten bleibt. Für Entity und Block ESP steuern **`entityEspTextShadow`**/**`blockEspTextShadow`** (Standard an), **`entityEspTextBackgroundOpacity`**/**`blockEspTextBackgroundOpacity`** (**0–100 %**, Standard 50) und **`entityEspCornerLength`**/**`blockEspCornerLength`** (**1–32 px**, Standard 8) die neuen Darstellungsdetails getrennt. **`xrayClipboardJson`** wählt zwischen ID-Text (`false`, Standard) und JSON-Array (`true`) für XRay-Export und -Import.

Die optionalen Coords-Zeilen heißen **`coordsHudShowBiome`**, **`coordsHudShowTime`** und **`coordsHudShowChunk`** und sind standardmäßig deaktiviert. **`coordsHudLineSpacing`** und **`hudLineSpacing`** akzeptieren **0–10 px** zusätzliche Distanz zwischen den Zeilen, Standard 0. **`hudPadding`** stellt den Cheat-HUD-Innenabstand auf **0–20 px** ein, Standard 3. **`hudShowTitleCount`** ergänzt die Zahl aktiver Features im Titel und ist standardmäßig aus; **`hudShowPanic`** blendet den Panik-Hinweis getrennt ein oder aus und ist standardmäßig an. **`entityEspTracerOpacity`**/**`blockEspTracerOpacity`** und **`entityEspOutlineOpacity`**/**`blockEspOutlineOpacity`** regeln die Deckkraft getrennt auf **0–100 %**, Standard 100 für das bisherige Rendering. **Freecam-Einstellungen zurücksetzen** stellt Geschwindigkeit 10, Distanz 128, Sprintfaktor 2×, Mausempfindlichkeit 0,15 und **Spieler anzeigen** mit genau einem Speichervorgang wieder her, ohne die Kameraposition zu verändern.

```json
{
  "speedLevelIndex": 1,
  "reachLevelIndex": 1,
  "fastBreakLevelIndex": 1,
  "highJumpLevelIndex": 1,
  "stepHeightLevelIndex": 1,
  "autoClickCps": 8,
  "autoClickCpsIndex": 1,
  "fakeLagTicks": 10,
  "fakeLagTickLevelIndex": 1,
  "entityEspRange": 1000,
  "entityEspRangeLevelIndex": 2,
  "blockEspRange": 1000,
  "blockEspRangeLevelIndex": 3,
  "entityEspThroughWalls": true,
  "blockEspThroughWalls": true,
  "entityEspGroup": "ALL",
  "blockEspGroup": "ALL",
  "entityEspShowNames": true,
  "blockEspShowNames": true,
  "entityEspShowDistance": true,
  "blockEspShowDistance": true,
  "entityEspOutlineMode": "FULL",
  "blockEspOutlineMode": "FULL",
  "entityEspFill": false,
  "blockEspFill": false,
  "entityEspTracers": false,
  "blockEspTracers": false,
  "entityEspTracerOpacity": 100,
  "blockEspTracerOpacity": 100,
  "entityEspOutlineThickness": 2,
  "blockEspOutlineThickness": 2,
  "entityEspOutlineOpacity": 100,
  "blockEspOutlineOpacity": 100,
  "entityEspDistanceDecimals": 1,
  "blockEspDistanceDecimals": 1,
  "entityEspFillOpacity": 19,
  "blockEspFillOpacity": 19,
  "entityEspTextStyle": "TARGET",
  "blockEspTextStyle": "TARGET",
  "entityEspTextShadow": true,
  "blockEspTextShadow": true,
  "entityEspTextOpacity": 100,
  "blockEspTextOpacity": 100,
  "entityEspTextBackgroundOpacity": 50,
  "blockEspTextBackgroundOpacity": 50,
  "entityEspTextBackgroundPadding": 2,
  "blockEspTextBackgroundPadding": 2,
  "entityEspCornerLength": 8,
  "blockEspCornerLength": 8,
  "entityEspScanInterval": 0,
  "blockEspScanInterval": 10,
  "entityEspMaxTargets": 0,
  "blockEspMaxTargets": 128,
  "entityEspPriority": "NEAREST",
  "blockEspPriority": "NEAREST",
  "entityEspColorIndex": 0,
  "blockEspColorIndex": 1,
  "entityEspCustomColor": -1,
  "blockEspCustomColor": -1,
  "autoAttackRangeLevelIndex": 1,
  "autoAttackCps": 8,
  "autoAttackCpsIndex": 3,
  "autoEatFoodLevel": 16,
  "autoEatFoodLevelIndex": 2,
  "autoTotemHealth": 8,
  "autoTotemHealthLevelIndex": 1,
  "hitboxHeightScaleLevelIndex": 3,
  "hitboxWidthScaleLevelIndex": 3,
  "autoCraftIntervalTicks": 20,
  "autoCraftIntervalLevelIndex": 2,
  "antiAfkIntervalTicks": 200,
  "antiAfkIntervalLevelIndex": 2,
  "autoRespawnIntervalTicks": 20,
  "autoRespawnIntervalLevelIndex": 3,
  "autoGapHealth": 8,
  "autoGapCooldownTicks": 100,
  "aimAssistRangeLevelIndex": 2,
  "aimAssistStrengthLevelIndex": 2,
  "aimAssistFovLevelIndex": 2,
  "aimAssistMaxStepLevelIndex": 2,
  "aimAssistTargetMarginLevelIndex": 2,
  "freecamSprintLevelIndex": 1,
  "freecamTurnSensitivityLevelIndex": 2,
  "freecamSpeed": 10,
  "freecamDistance": 128,
  "freecamShowPlayer": true,
  "autoCraftRecipe": "minecraft:crafting_table",
  "autoCraftRecipeHistory": [
    "minecraft:crafting_table"
  ],
  "hudEnabled": true,
  "hudShowTitle": true,
  "hudShowTitleCount": false,
  "hudShowPanic": true,
  "hudSortAlphabetically": false,
  "hudSortDescending": false,
  "hudTextShadow": true,
  "hudMaxLines": 0,
  "hudPadding": 3,
  "hudLineSpacing": 0,
  "coordsHudEnabled": false,
  "coordsHudShowDirection": true,
  "coordsHudShowFps": true,
  "coordsHudShowDimension": true,
  "coordsHudShowBiome": false,
  "coordsHudShowTime": false,
  "coordsHudShowDay": false,
  "coordsHudShowChunk": false,
  "coordsHudShowBlockLight": false,
  "coordsHudShowSkyLight": false,
  "coordsHudDecimalPlaces": 1,
  "coordsHudTextShadow": true,
  "coordsHudBackgroundEnabled": true,
  "coordsHudBackgroundOpacity": 50,
  "coordsHudPadding": 3,
  "coordsHudLineSpacing": 0,
  "hudBackgroundEnabled": true,
  "hudBackgroundOpacity": 50,
  "hudPosition": 0,
  "coordsHudPosition": 1,
  "coordsHudColorIndex": 0,
  "lastMenuPage": "features",
  "favoriteFeatures": [],
  "xrayClipboardJson": false,
  "xrayBlocks": [
    "minecraft:diamond_ore",
    "minecraft:deepslate_diamond_ore",
    "minecraft:ancient_debris"
  ],
  "entityEspEntities": [],
  "blockEspBlocks": [],
  "entityEspTargetOverrides": {},
  "blockEspTargetOverrides": {}
}
```

### ESP-Ziel-Presets

ESP-Ziel-Presets sind von den vollständigen Profilen unter **`config/shaderzen-profiles/`** getrennt und liegen als einzelne JSON-Dateien unter **`config/shaderzen-esp-presets/`**. Ein Preset enthält immer beide Listen **`entityEspEntities`** und **`blockEspBlocks`**; beide dürfen leer sein. Der Dateiname ohne `.json` muss exakt dem Feld **`name`** entsprechen. Namen verwenden 1–32 ASCII-Buchstaben, Ziffern, Leerzeichen, `-` oder `_`. IDs werden beim Speichern und Laden normalisiert und unter Beibehaltung ihrer Reihenfolge dedupliziert. Fehlende Listen, ungültige IDs oder Namen sowie fehlerhaftes JSON werden abgelehnt.

Beim Überschreiben über **Speichern** oder **JSON importieren** wird die bisherige Preset-Datei als **`name.json.bak`** gesichert. Backup-Dateien erscheinen nicht in der Preset-Liste. **Backup wiederherstellen** validiert die Sicherung, stellt sie unter dem aktuellen normalisierten Dateinamen wieder her und sichert den ersetzten Stand dabei als neues Backup. **Backup kopieren** validiert und kopiert das Backup-JSON, **Backup löschen** entfernt nur die Sicherung. Alle drei Buttons sind ohne Backup deaktiviert. Umbenennen verschiebt ein vorhandenes Backup mit und berücksichtigt Namenskonflikte; das Löschen eines Presets entfernt auch dessen Backup. Keine dieser Dateiaktionen lädt die aktive ESP-Auswahl. Die **Preset-Sortierung** wechselt zwischen aufsteigendem Namen und absteigender Änderungszeit mit Namens-Tiebreaker. Die Suche filtert anschließend nur die Anzeige und übernimmt die gewählte Reihenfolge; Backup-Dateien bleiben ausgeschlossen.

```json
{
  "name": "Farm",
  "entityEspEntities": [
    "minecraft:player",
    "minecraft:zombie"
  ],
  "blockEspBlocks": [
    "minecraft:chest",
    "minecraft:diamond_ore"
  ]
}
```

Dieses Beispiel liegt beispielsweise in **`config/shaderzen-esp-presets/Farm.json`**. Das Laden validiert zuerst das vollständige Preset und beide Ziellisten, ersetzt dann beide Listen gemeinsam, bei einer Änderung mit genau einem Speichervorgang, und übernimmt die Änderung sofort in den ESP-Controller. Schlägt die Validierung fehl, bleiben aktive Listen, Overrides und Config-Datei unverändert. Overrides nicht mehr ausgewählter Ziele werden beim erfolgreichen Laden entfernt; Overrides weiterhin ausgewählter Ziele bleiben erhalten. Das Speichern, Umbenennen und Löschen von Presets verändert dagegen weder die aktive Konfiguration noch die laufenden ESP-Einstellungen.

### Vier weitere ESP-Werkzeuge

1. **Schnellvorlagen:** Die vier Buttons **Truhen & Shulker**, **Erze**, **Spieler** und **Gegner** ergänzen im Hinzufügen-Modus nur fehlende, normalisierte IDs in den jeweiligen aktiven Listen. Vorhandene Ziele und ihre Reihenfolge bleiben erhalten; eine erneute Anwendung ohne neue IDs speichert nicht erneut. Die Statusmeldung nennt die tatsächlich hinzugefügten Entity- und Blockzahlen.
2. **Preset-Import/-Export:** **JSON exportieren** lädt den im Namensfeld genannten Preset, prüft Dateiname und Inhalt und kopiert sein JSON in die Zwischenablage. **JSON importieren** validiert das Clipboard vollständig und speichert es unter dem eingebetteten Preset-Namen. Ein gleichnamiger Preset wird erst nach erfolgreicher Validierung überschrieben; fehlerhafte Importe lassen vorhandene Dateien unverändert. Beide Aktionen verändern die aktive ESP-Auswahl nicht.
3. **Presets duplizieren:** Der Button **Duplizieren** an einem Preset kopiert beide Ziellisten in den im Namensfeld eingetragenen Zielnamen. Quelle und aktive Konfiguration bleiben unverändert, und ein bereits vorhandener Zielname wird nicht überschrieben.
4. **Alphabetische Sortierung:** **A–Z** auf der Entity- beziehungsweise Block-Zielseite normalisiert, dedupliziert und sortiert nur die aktuell ausgewählte Liste aufsteigend nach ihrer vollständigen ID. Die registrierte Suchtabelle und die andere ESP-Kategorie bleiben unverändert; eine bereits sortierte Liste löst keinen Speichervorgang aus.

### Fünf weitere Werkzeuge

1. **Preset-Suche:** Das Suchfeld in der Preset-Karte filtert Namen bei **Enter** oder **Suchen** ohne Berücksichtigung der Groß-/Kleinschreibung nach Teilstrings. **Zurücksetzen** zeigt wieder alle Presets; eine leere Trefferliste meldet dies ausdrücklich. Die Suche verändert keine Preset-Dateien oder die aktive ESP-Auswahl.
2. **Vorlagen zum Entfernen:** Der Schalter **Vorlagen zum Entfernen verwenden** kehrt die Schnellvorlagen um. Im Entfernen-Modus werden nur die zur Vorlage gehörenden, tatsächlich aktiven IDs gelöscht; andere Ziele und ihre Reihenfolge bleiben erhalten. Verwaiste Pro-Ziel-Overrides werden wie bei anderen Listenänderungen aufgeräumt, und eine erneute Anwendung ohne Treffer speichert nicht erneut.
3. **XRay-Clipboard-Transfer:** **Export** kopiert die XRay-IDs im Standardformat **ID-Text** mit einer ID pro Zeile in die Zwischenablage. **Import** akzeptiert in diesem Modus Zeilen, Kommas und Leerzeichen, normalisiert und dedupliziert alle IDs vor der Übernahme und aktualisiert XRay anschließend über den Controller. Leere oder ungültige Eingaben lassen die bestehende Liste unverändert.
4. **HUD-Hintergrund schalten:** **HUD-Hintergrund** auf der Cheats-Seite blendet den Hintergrund des Cheat-HUD ein oder aus, ohne Text, Positionen oder die HUD-Aktivierungen zu verändern. Das Coords-HUD verwendet seinen eigenen Hintergrund-Schalter. Der Schalter ist standardmäßig aktiviert und wird persistent gespeichert.
5. **HUD-Deckkraft:** Der Slider **HUD-Deckkraft (%)** stellt den Cheat-HUD-Hintergrund auf **0–100 %** ein; 0 ist unsichtbar und 100 vollständig deckend. Standard sind **50 %**, was exakt dem bisherigen Alphawert `0x80` beziehungsweise der Farbe `0x80000000` entspricht. Der Wert heißt **`hudBackgroundOpacity`**, wird beim Laden begrenzt und zusammen mit **`hudBackgroundEnabled`** in Configs und Profilen gespeichert.

### Fünf zusätzliche Werkzeuge

1. **Profil-Suche:** Das eigene Suchfeld der Profil-Karte filtert Namen bei **Enter** oder **Suchen** getrimmt und ohne Berücksichtigung der Groß-/Kleinschreibung nach Teilstrings. **Zurücksetzen** zeigt wieder alle Profile; ohne Treffer erscheint ein eigener Hinweis. Dateien und aktive Config bleiben unverändert.
2. **Profile duplizieren:** **Duplizieren** kopiert das vollständige rohe JSON des gewählten Profils in den im Namensfeld eingetragenen Zielnamen. Die Quelle und die aktive Konfiguration bleiben erhalten; ungültige Namen werden abgelehnt und vorhandene Zieldateien nicht überschrieben.
3. **XRay-Schnellvorlagen:** **Erze hinzufügen** und **Wertvolle Blöcke hinzufügen** ergänzen auf der XRay-Seite nur fehlende, normalisierte IDs. Vorhandene Einträge und ihre Reihenfolge bleiben erhalten; eine Vorlage ohne neue IDs löst keinen Speichervorgang aus. Ein Registry-Smoke-Test prüft jede hinterlegte Block-ID.
4. **AutoCraft-Rezept-Clipboard:** **Rezept kopieren** legt die aktuelle normalisierte ID in der Zwischenablage ab, **Rezept einfügen** validiert und übernimmt sie. Beide Buttons gibt es auf der Extras-Seite und in der AutoCraft-Detailseite. Leere oder ungültige Eingaben lassen das Rezept unverändert; eine unveränderte ID wird nicht erneut gespeichert.
5. **Coords-HUD-Richtung:** **Coords-Richtung anzeigen** blendet nur die Richtungszeile aus oder ein; Position, Dimension, FPS, HUD-Position und Hintergrund bleiben unabhängig. Der Schalter ist standardmäßig aktiviert, damit alte Configs ihr bisheriges Verhalten behalten, und wird als **`coordsHudShowDirection`** zusammen mit den übrigen Einstellungen in Configs und Profilen gespeichert.

### Noch fünf weitere Werkzeuge

1. **Profile umbenennen:** **Umbenennen** überträgt das rohe JSON eines Profils in den validierten Namen aus dem Namensfeld und entfernt danach die alte Datei. Ein identischer normalisierter Name ist ein No-op; vorhandene Zielnamen werden nicht überschrieben und die aktive Config bleibt unverändert.
2. **Profil-JSON-Clipboard-Transfer:** **JSON exportieren** validiert das im Namensfeld genannte Profil und kopiert sein rohes JSON. **JSON importieren** validiert das Clipboard vollständig, bevor es unter dem eingegebenen Namen gespeichert beziehungsweise überschrieben wird. Fehlerhafte JSON-Werte lassen Zieldatei und aktive Config unverändert.
3. **XRay sortieren und deduplizieren:** **A–Z** neben Export/Import normalisiert, dedupliziert und sortiert die XRay-Liste alphabetisch. Eine bereits sortierte Liste meldet einen No-op und löst keinen Speichervorgang aus.
4. **Coords-FPS schalten:** **Coords-FPS anzeigen** blendet nur die FPS-Zeile aus oder ein. **`coordsHudShowFps`** ist standardmäßig `true`, bleibt bei Legacy-Configs kompatibel und wird zusammen mit **`coordsHudShowDirection`** in Configs und Profilen gespeichert.
5. **ESP-Overrides kategorieweise zurücksetzen:** **Alle Overrides zurücksetzen** in den Entity- beziehungsweise Block-ESP-Details leert nur die jeweilige Override-Map. Ziellisten, Kategorie-Farben, Reichweiten und die andere ESP-Kategorie bleiben erhalten; die Statusmeldung nennt die Zahl entfernter Overrides, und ein leerer Reset speichert nicht erneut.

### Weitere fünf Werkzeuge

1. **Profile nach Änderungsdatum sortieren:** **Profil-Sortierung** wechselt zwischen **Name (A–Z)** und **Zuletzt geändert**. Der Datumsmodus sortiert absteigend nach Dateiänderungszeit mit Name als Tiebreaker; die Suche erhält jeweils die gewählte Reihenfolge und verändert keine Dateien.
2. **ESP-Overrides per Clipboard übertragen:** **Override kopieren/einfügen** auf der Pro-Ziel-Seite verwendet JSON mit optionaler **`color`** als `#RRGGBB` und optionaler **`range`**. `{}` überträgt einen leeren Override und setzt das Ziel damit zurück; unbekannte Felder, ungültige Farben oder Reichweiten werden vor jeder Config-Änderung abgelehnt.
3. **XRay-Import anhängen oder ersetzen:** **Import anhängen statt ersetzen** schaltet den Clipboard-Modus um. Ersetzen bleibt der Standard; Anhängen ergänzt nur fehlende IDs atomar, erhält Bestand und Reihenfolge und speichert bei keinen neuen IDs nicht erneut.
4. **AutoCraft-Standardrezept wiederherstellen:** **Standardrezept wiederherstellen** setzt auf der Extras-Seite und in der Detailseite `minecraft:crafting_table` zurück und aktualisiert das Eingabefeld. **`AUTO_CRAFT_RECIPE_DEFAULT`** zentralisiert den Wert; ein bereits aktives Standardrezept löst keinen Speichervorgang aus.
5. **Coords-Dimension schalten:** **Coords-Dimension anzeigen** blendet nur die Dimensionszeile aus oder ein. **`coordsHudShowDimension`** ist standardmäßig `true`, bleibt bei Legacy-Configs kompatibel und wird zusammen mit Richtung und FPS in Configs und Profilen gespeichert.

### Die nächsten fünf Werkzeuge

1. **Cheat-Suche nach Kategorie filtern:** Die Kategoriezeile über den Suchergebnissen wechselt zwischen **Alle Kategorien**, **Cheats**, **ESP**, **XRay**, **Extras** und **Combat**. Der Textfilter und die Relevanzsortierung bleiben erhalten; **Zurücksetzen** löscht beide Filter gemeinsam.
2. **XRay-Vorlagen zum Entfernen:** Der neue Schalter kehrt **Erze** und **Wertvolle Blöcke** von Hinzufügen zu Entfernen um. Nur tatsächlich aktive Vorlagen-IDs werden gelöscht, andere Einträge und ihre Reihenfolge bleiben erhalten. Eine Aktion, die sämtliche XRay-Blöcke entfernen würde, wird mit einem Hinweis abgelehnt.
3. **Persistenter AutoCraft-Rezeptverlauf:** **`autoCraftRecipeHistory`** bewahrt die letzten fünf normalisierten Rezept-IDs, neueste zuerst, und dedupliziert sie. Ein Klick auf einen Verlaufseintrag ändert nur das Eingabefeld; erst **Rezept speichern** übernimmt und persistiert das Rezept. Beim Laden wird der Verlauf auf fünf Einträge begrenzt und das aktuelle Rezept bei Bedarf ergänzt.
4. **Automatische Profil-Backups:** Jedes Überschreiben über Speichern, Import oder Wiederherstellen kopiert die vorherige **`name.json`** nach **`name.json.bak`**. Die Wiederherstellung validiert das Backup vollständig, sichert den ersetzten aktuellen Stand als neues Backup und verändert nicht die aktive Config. Backup-Dateien werden nicht als Profile gelistet; Umbenennen verschiebt und Löschen entfernt sie zusammen mit dem Profil.
5. **Umschaltbare Coords-HUD-Farbpalette:** Die Cheats-Seite bietet dieselben sieben anklickbaren Farben wie ESP auch für sämtliche Coords-HUD-Zeilen. **`coordsHudColorIndex`** wird begrenzt, persistent gespeichert und mit Profilen exportiert beziehungsweise importiert; Index 0 erhält das bisherige Cyan `0xFF55FFFF`.

### 14 weitere Werkzeuge und Darstellungsoptionen

1. **Cheat-Favoriten:** Die Detailseite bietet **Zu Favoriten hinzufügen** beziehungsweise **Aus Favoriten entfernen**. **`favoriteFeatures`** speichert die IDs normalisiert, dedupliziert und persistent; Favoriten sind in Suchergebnissen mit **★** markiert und als eigene Kategorie filterbar.
2. **Trefferzahl in der Cheat-Suche:** Die Kategoriezeile zeigt hinter der aktuellen Kategorie die Zahl der gefilterten Treffer, einschließlich null Treffer bei leerem Ergebnis.
3. **AutoCraft-Verlauf löschen:** **Verlauf löschen** entfernt auf Extras- und Detailseite alle älteren Rezepte, behält das aktuelle und speichert nur bei einer tatsächlichen Änderung.
4. **Profil-Backup kopieren:** **Backup kopieren** validiert **`name.json.bak`** vollständig und kopiert das rohe JSON in die Zwischenablage, ohne Profil oder aktive Config zu verändern.
5. **Profil-Backup löschen:** **Backup löschen** entfernt nur die Sicherungsdatei; das aktuelle Profil bleibt erhalten. Beide Backup-Aktionen sind ohne vorhandenes Backup deaktiviert.
6. **Aktive Config per Clipboard übertragen:** **Aktive Config kopieren/einfügen** überträgt die aktuelle Config direkt. Der Import validiert das vollständige JSON, lädt es erst nach Erfolg über `CheatConfig.importJson`, benachrichtigt den Controller und lässt bei Fehlern die vorherige Config bestehen.
7. **Coords-Nachkommastellen:** **`coordsHudDecimalPlaces`** wählt **0–3 Nachkommastellen** für X/Y/Z; Standard 1 erhält das bisherige Format, die Formatierung bleibt locale-unabhängig.
8. **Coords-Textschatten:** **`coordsHudTextShadow`** schaltet den Schatten aller Coords-Zeilen um, standardmäßig aktiviert und unabhängig von Farbe und Hintergrund.
9. **Cheat-HUD-Textschatten:** **`hudTextShadow`** schaltet den Schatten der Cheat-HUD-Zeilen getrennt vom Coords-HUD um, ebenfalls standardmäßig aktiviert.
10. **Cheat-HUD-Titel:** **`hudShowTitle`** blendet nur die Überschrift des Cheat-HUD aus oder ein; aktive Features, Panik-Hinweis, Position und übrige Zeilen bleiben erhalten.
11. **ESP-Tracers:** **`entityEspTracers`** und **`blockEspTracers`** zeichnen optional eine Linie von der unteren Bildschirmmitte zum projizierten Zielzentrum. Die getestete Bresenham-Linie liegt hinter Füllung und Rahmen und ist standardmäßig deaktiviert.
12. **ESP-Rahmenstärke:** **`entityEspOutlineThickness`** und **`blockEspOutlineThickness`** wählen **1–4 Pixel** für volle Rahmen und Eckmarkierungen; Standard 2 entspricht dem bisherigen Rendering.
13. **ESP-Distanzgenauigkeit:** **`entityEspDistanceDecimals`** und **`blockEspDistanceDecimals`** wählen **0–3 Nachkommastellen** für Distanztexte; Standard 1 erhält die bisherige Anzeige.
14. **ESP-Fülldeckkraft:** **`entityEspFillOpacity`** und **`blockEspFillOpacity`** stellen die Füllung auf **0–100 %** ein. Standard 19 erzeugt weiterhin exakt Alpha `0x30`; 0 ist transparent und 100 vollständig deckend.

### 12 weitere Preset-, HUD-, ESP- und XRay-Werkzeuge

1. **Automatische ESP-Preset-Backups:** Das Überschreiben eines Presets legt die vorherige gültige Datei als **`name.json.bak`** an. Backups werden nicht als eigene Presets angezeigt und bei Namenskonflikten ebenfalls berücksichtigt.
2. **ESP-Preset-Backup wiederherstellen:** **Backup laden** validiert die Sicherung und stellt sie unter dem aktuellen Dateinamen wieder her. Der ersetzte aktuelle Stand wird über den normalen Speicherpfad als neues Backup gesichert; die aktive ESP-Auswahl bleibt unverändert.
3. **ESP-Preset-Backup kopieren:** **Backup kopieren** validiert das Backup vollständig und überträgt sein JSON in die Zwischenablage, ohne Preset oder aktive Auswahl zu verändern.
4. **ESP-Preset-Backup löschen:** **Backup löschen** entfernt nur **`name.json.bak`**. Das aktuelle Preset bleibt erhalten; alle drei Backup-Buttons sind ohne vorhandene Sicherung deaktiviert.
5. **Eigener Coords-HUD-Hintergrund:** **`coordsHudBackgroundEnabled`** schaltet nur den Coords-Hintergrund um. Alte Configs ohne diesen Schlüssel erben die bisherige gemeinsame Hintergrundeinstellung einmalig.
6. **Eigene Coords-HUD-Deckkraft:** **`coordsHudBackgroundOpacity`** stellt **0–100 %** ein, Standard 50 entspricht weiterhin `0x80000000`. Fehlende alte Werte erben **`hudBackgroundOpacity`**.
7. **Konfigurierbares Coords-Padding:** **`coordsHudPadding`** verändert Innenabstand und Hintergrundgröße um **0–20 px**; Standard 3 erhält das bisherige Layout.
8. **Maximale Cheat-HUD-Zeilenzahl:** **`hudMaxLines`** akzeptiert **0–64**, Standard 0 für unbegrenzt. Bei einem positiven Limit bleibt die Gesamtzahl einschließlich der Zusammenfassung **+N weitere Einträge** auf dem Limit.
9. **Getrennter ESP-Textschatten:** **`entityEspTextShadow`** und **`blockEspTextShadow`** schalten den Schatten unabhängig um und sind standardmäßig aktiviert.
10. **Getrennte ESP-Text-Hintergrunddeckkraft:** **`entityEspTextBackgroundOpacity`** und **`blockEspTextBackgroundOpacity`** akzeptieren **0–100 %**, Standard 50. Der Stil **Ohne Hintergrund** bleibt unabhängig davon ohne Fläche.
11. **Getrennte ESP-Eckenlänge:** **`entityEspCornerLength`** und **`blockEspCornerLength`** begrenzen die automatische Eckenlänge auf **1–32 px**. Standard 8 erhält das bisherige Rendering kleiner Boxen und die bisherige Obergrenze.
12. **XRay-Clipboard als ID-Text oder JSON:** **`xrayClipboardJson`** schaltet Export und Import zwischen zeilenbasiertem ID-Text und einem JSON-Array um. Der JSON-Import verlangt nichtleere Arrays aus einzelnen ID-Strings, normalisiert und dedupliziert sie und funktioniert auch im Anhänge-Modus; fehlerhafte Eingaben lassen die Liste unverändert.

### 12 weitere Coords-, HUD-, ESP-, Preset- und Freecam-Werkzeuge

1. **Coords-Biom:** **`coordsHudShowBiome`** blendet die Registry-ID des Biom am aktuellen Block optional ein; standardmäßig bleibt die Zeile aus.
2. **Coords-Weltzeit:** **`coordsHudShowTime`** zeigt die Dimensionszeit als `HH:mm` an. Die Formatierung berücksichtigt den Minecraft-Tagesbeginn um 06:00 Uhr, Minuten und den Tageswechsel und ist standardmäßig aus.
3. **Coords-Chunk:** **`coordsHudShowChunk`** zeigt die aus der Blockposition berechneten Chunk-X/Z-Koordinaten und ist standardmäßig aus.
4. **Coords-Zeilenabstand:** **`coordsHudLineSpacing`** ergänzt **0–10 px** zwischen den Coords-Zeilen und vergrößert den Hintergrund entsprechend; Standard 0 erhält das bisherige Layout.
5. **HUD-Panik-Zeile:** **`hudShowPanic`** blendet nur den Hinweis `F6`/`M` aus oder ein, Standard bleibt aktiviert.
6. **HUD-Titelzähler:** **`hudShowTitleCount`** zeigt optional die Zahl der aktiven Feature-Zeilen im Titel an, ohne Titel oder Zählung standardmäßig zu verändern.
7. **HUD-Innenabstand:** **`hudPadding`** stellt Textabstand und Hintergrundgröße auf **0–20 px** ein, Standard 3.
8. **HUD-Zeilenabstand:** **`hudLineSpacing`** ergänzt **0–10 px** zwischen den Cheat-HUD-Zeilen; Standard 0 erhält die bisherige Höhe.
9. **ESP-Tracer-Deckkraft:** **`entityEspTracerOpacity`** und **`blockEspTracerOpacity`** steuern die Alpha-Darstellung getrennt auf **0–100 %**, Standard 100.
10. **ESP-Rahmen-Deckkraft:** **`entityEspOutlineOpacity`** und **`blockEspOutlineOpacity`** gelten getrennt für volle Rahmen und Ecken auf **0–100 %**, Standard 100.
11. **ESP-Preset-Sortierung:** Die Preset-Karte wechselt zwischen **Name (A–Z)** und **Zuletzt geändert** mit Namens-Tiebreaker. Suche und Backup-Ausschluss funktionieren in beiden Modi.
12. **Freecam-Einstellungsreset:** Der Detail-Button stellt **10 Blöcke/s**, **128 Blöcke**, **2× Sprint**, **0,15 Mausempfindlichkeit** und **Spieler anzeigen** mit einem Speichervorgang wieder her; ein No-op speichert nicht und die Kameraposition bleibt unangetastet.

### 10 weitere HUD-, ESP-, Preset- und Automation-Werkzeuge

1. **Coords-Block- und Sky-Light:** **`coordsHudShowBlockLight`** und **`coordsHudShowSkyLight`** blenden die Lichtstärke an der aktuellen Blockposition mit `LightLayer.BLOCK` beziehungsweise `LightLayer.SKY` ein. Beide Zeilen sind standardmäßig aus und verwenden die vorhandene Coords-Farbe, Nachkommastellen-unabhängige Ganzzahlformatierung, Abstände und Hintergründe.
2. **Cheat-HUD alphabetisch sortieren:** **`hudSortAlphabetically`** sortiert nur die aktiven Feature-Zeilen case-insensitiv mit natürlichem Tiebreaker. Titel und Panik-Hinweis bleiben an ihren Positionen; Standard ist die bisherige Reihenfolge.
3. **ESP-Textdeckkraft:** **`entityEspTextOpacity`** und **`blockEspTextOpacity`** stellen den Text getrennt auf **0–100 %** ein, Standard 100. Die Hintergrunddeckkraft bleibt ein eigener Wert.
4. **ESP-Texthintergrund-Padding:** **`entityEspTextBackgroundPadding`** und **`blockEspTextBackgroundPadding`** verändern den Abstand um den Text getrennt auf **0–10 px**, Standard 2 für das bisherige Layout.
5. **ESP-Preset-Import anhängen:** **Preset-Import anhängen statt ersetzen** führt vorhandene und importierte IDs in Bestehend-dann-Neu-Reihenfolge zusammen und dedupliziert sie. Das Überschreiben sichert weiterhin ein Backup; neue Presets werden ohne Backup angelegt, ungültige Importe verändern keine Datei. Ersetzen bleibt der Standard.
6. **Freecam-Sprintfaktor:** **`freecamSprintLevelIndex`** wählt **1,5×, 2×, 3× oder 4×** für die Sprint-Bewegung, Standard 2×. Der Einstellungsreset stellt auch diesen Faktor mit genau einem Speichervorgang wieder her.
7. **Aim-Assist-Sichtfeld:** **`aimAssistFovLevelIndex`** wählt **30°, 60°, 90°, 120°, 150° oder 180°**, Standard 90°. Die Zielsuche verwendet den aktuellen Wert bei jedem Tick.
8. **Aim-Assist-Drehwinkel:** **`aimAssistMaxStepLevelIndex`** begrenzt Yaw und Pitch getrennt auf **1°, 2°, 4°, 6° oder 8° pro Tick**, Standard 4°.
9. **Anti-AFK-Intervall:** **`antiAfkIntervalTicks`** stellt das Sendeintervall per Slider auf **20–1000 Ticks** ein, Standard 200. Die Stufen **20, 100, 200, 400, 1000** und **`antiAfkIntervalLevelIndex`** bleiben ebenfalls persistent und werden beim zyklischen Wechsel verwendet.
10. **Auto-Respawn-Intervall:** **`autoRespawnIntervalTicks`** stellt die Wiederholrate per Slider auf **1–100 Ticks** ein, Standard 20. Die Stufen **1, 5, 10, 20, 40, 100** und **`autoRespawnIntervalLevelIndex`** werden ebenso gespeichert; ein neuer Todesbildschirm reagiert weiterhin sofort.

### 5 weitere Coords-, HUD-, Aim-, Freecam- und AutoGap-Werkzeuge

1. **Coords-Tagesanzeige:** **`coordsHudShowDay`** blendet die aktuelle Minecraft-Tageszahl optional ein. Der Tag beginnt bei 1 und wechselt alle 24000 Ticks; Standard ist aus.
2. **HUD-Sortierrichtung:** **`hudSortDescending`** schaltet die alphabetische Feature-Sortierung zwischen **A–Z** und **Z–A** um, einschließlich des deterministischen Tiebreakers. Standard ist aufsteigend; Titel und Panik-Hinweis bleiben unverändert an ihren Positionen.
3. **Aim-Zielbindung:** **`aimAssistTargetMarginLevelIndex`** wählt den Alignment-Vorteil für das bisherige Ziel mit **0, 4, 8, 12 oder 20 %**, Standard 8 %. Ein deutlich besseres Ziel wird weiterhin übernommen.
4. **Freecam-Mausempfindlichkeit:** **`freecamTurnSensitivityLevelIndex`** wählt **0,05, 0,10, 0,15, 0,20 oder 0,30**, Standard 0,15 für das bisherige Mausverhalten. Der Einstellungsreset stellt auch diesen Wert wieder her.
5. **AutoGap-Cooldown:** **`autoGapCooldownTicks`** stellt die Pause nach einem erfolgreich beendeten Gap-Essen per Slider auf **20–200 Ticks** ein, Standard 100. Die kurze Pause von 20 Ticks nach einem fehlgeschlagenen Verwendungversuch bleibt unverändert.

## Automation

Kill Aura und die Inventar-Automationen laufen serverseitig im integrierten Singleplayer und werden im Multiplayer nicht aktiviert. Bei toten oder zuschauenden Spielern pausieren sie und räumen aktive Swaps und Cooldowns ab. Hitbox Size skaliert dagegen nur die von `Entity.makeBoundingBox` erzeugte `AABB` auf Client und integriertem Server, mit unabhängigen Faktoren für Y-Höhe und X/Z-Breite; beim Deaktivieren oder Reset wird die normale Kollisionsbox durch `refreshDimensions` wiederhergestellt. AutoEat und AutoTotem verändern keine Item-Anzahl außer durch das normale Essen beziehungsweise Aktivieren des Totems. AutoCraft erstellt keine Rezepte frei: Das Rezept muss bekannt sein, die Zutaten müssen vorhanden sein und ein passendes Crafting-Menü muss geöffnet sein. Das Standardrezept ist `minecraft:crafting_table` und funktioniert im 2×2-Inventarmenü.

Manuelle Mace-, Breach- und Stun-Slam-Wechsel verwenden Hotbar-Slots, damit die vanilla Held-Item-Paketreihenfolge erhalten bleibt. Der Ziel-Stack wird vor jedem Wechsel auf Reichweite geprüft, der Mace-Follow-up erneut; bei einem Fehlschlag bleibt das ursprüngliche Item ausgewählt. Kill Aura darf zusätzlich Stacks zwischen Hotbar und Hauptinventar tauschen und stellt sie unmittelbar nach dem Angriff wieder her. Beim Zurücktauschen werden die aktuellen Stacks verwendet, damit vanilla Verbrauch und Haltbarkeit erhalten bleiben und keine alten Stack-Referenzen dupliziert werden. Bei Kill Aura führt Auto Stun Slam den Mace-Schlag nur aus, wenn der vorangehende Axt-Angriff die Item- und Reichweitenprüfung passiert hat; vanilla Schaden, Cooldowns und Invulnerability-Zeiten bleiben unverändert. AutoClick und Kill Aura besitzen getrennte CPS-Einstellungen und Timer; beide Slider wählen **1–20 CPS**, und AutoClick aktualisiert die native Zeitsteuerung sofort. AutoEat, AutoGap, AutoTotem und AutoCraft lesen ihre neuen Slider-Werte ebenfalls bei der nächsten Automation aus. AutoGap bevorzugt verzauberte Golden Apples, hat während seines Swaps und Cooldowns Vorrang vor AutoEat und stellt den aktuellen Stack beim Zurücktauschen wieder her. Unveränderte CPS- oder Speed-Werte setzen die nativen Timer nicht zurück, und unveränderte Slider-Werte werden nicht erneut gespeichert. Ist Kill Aura aktiv, wird AutoClick unterdrückt, damit kein Ziel doppelt angegriffen wird.

Aim Assist verändert nur die clientseitige Kamera und keine Angriffsreichweite oder Schadenswerte. Ziele werden nach bester Blickausrichtung und danach nach Distanz selektiert; ein zuvor gültiges Ziel bleibt bei höchstens **0,08 Alignment-Unterschied** ausgewählt, bevor ein deutlich besseres Ziel übernommen wird; dieser Zielbindungswert ist mit **`aimAssistTargetMarginLevelIndex`** auf **0, 4, 8, 12 oder 20 %** einstellbar. Sichtlinie, Lebensstatus, Angreifbarkeit und Allianzprüfung werden bei jeder Zielsuche erneut geprüft. Rotationsschritte unter **0,05°** werden verworfen.

Freecam speichert eine eigene Kameraposition und Blickrichtung. Position und Blickwinkel werden zwischen Client-Ticks interpoliert; bei der Yaw-Interpolation wird der kürzeste Weg über die 0/360°-Grenze gewählt. Die Position wird auf die konfigurierte Maximaldistanz zum aktuellen Spieler-Augenpunkt begrenzt. Der Button **Kamera zum Spieler zurücksetzen** setzt Position und Blickrichtung sofort auf den aktuellen Spieler, ohne Freecam umzuschalten oder eine neue Taste zu registrieren. **Freecam-Einstellungen zurücksetzen** stellt dagegen nur Geschwindigkeit, Maximaldistanz, Sprintfaktor, Mausempfindlichkeit und Spielersicht auf ihre Standardwerte zurück und verändert die aktuelle Kameraposition nicht. Ein Kamera-Mixin überschreibt erst nach der vanilla Kamera-Berechnung Position und Rotation; dadurch verwenden Chunk-Culling, Rendering und ESP-Projektion denselben Freecam-Standpunkt. Mausrotation wird über `Entity.turn` nur für den lokalen Spieler auf die Freecam umgeleitet, und ein Input-Mixin pausiert die vanilla Bewegungs-Eingabe. Die Kamera-Koordinaten werden nicht als neue Spielerposition an den Server gesendet. Beim Aktivieren wird die bisherige Perspektive gesichert und für die Dauer der Freecam auf Third-Person gesetzt; **Spieler anzeigen** steuert getrennt, ob der eigene Körper gerendert wird. Deaktivierung, `M`, Panik, Spieler-/Serverwechsel und Schließen stellen die gesicherte Perspektive wieder her. Aim Assist pausiert während aktiver Freecam.

Anti Hunger fängt `Player.causeFoodExhaustion` und `FoodData.tick` über zwei Mixins ab. Die Sperre gilt nur, wenn der integrierte Server den Spieler über `isSingleplayerOwner` als Besitzer erkennt; andere Spieler bleiben unverändert. Vorhandene Hunger-, Sättigungs- und Erschöpfungswerte werden nicht überschrieben. Da der gesamte Hunger-Tick pausiert, pausieren auch die darin enthaltene natürliche Heilung und das Verhungern. Das direkte Essen über `FoodData.eat` bleibt möglich. Ausschalten, Weltwechsel und Panik setzen das volatile Java-Flag zurück, wodurch vanilla sofort wieder normal weiterläuft; der Server-Thread ruft dabei kein JNI auf.

No Fog fängt ausschließlich `FogRenderer.getBuffer` ab und funktioniert daher auch im Multiplayer. Bei aktiviertem Flag liefert der Mixin für `NONE` und `WORLD` denselben leeren Buffer wie der eingebaute deaktivierte Fog-Zustand (`emptyBuffer.slice(0, FOG_UBO_SIZE)`). Der statische vanilla `fogEnabled`-Wert wird nicht umgeschaltet, daher ist kein Snapshot und keine spätere Wiederherstellung dieses Werts nötig. Sobald das volatile Java-Flag durch Ausschalten, Weltwechsel oder Panik auf `false` steht, verwendet der nächste Buffer-Aufruf wieder die normale vanilla-Auswahl.

AutoRespawn und AntiAFK verwenden den clientseitigen `ClientActivityState`. AutoRespawn reagiert nur auf einen vorhandenen `DeathScreen` außerhalb des Hardcore-Modus; ein neuer Todesbildschirm löst sofort aus, weitere Versuche verwenden das konfigurierte Intervall von 1–100 Ticks (Standard 20). AntiAFK sendet den aktuellen Input über den normalen Client-Packet-Listener und verwendet sein konfiguriertes Intervall von 20–1000 Ticks (Standard 200). Dadurch wird die vanilla Server-Aktivitätszeit aktualisiert, ohne eine Movement-Queue zu betreten, die Position zu verändern oder wie ein Punch-Paket den Angriff-Cooldown zurückzusetzen. Beim Ausschalten, Weltwechsel und Panik werden beide Timer zurückgesetzt.

## FakeLag, ESP und Panik

FakeLag fängt ausschließlich `ServerboundMovePlayerPacket` über einen Client-Packet-Mixin ab. Der Slider im Reiter **Werte** wählt **1–100 Ticks**; bereits wartende Pakete behalten ihre ursprüngliche Freigabezeit, neue Pakete verwenden den aktuellen Wert. Pro `gameTime` wird höchstens ein fälliges Paket in FIFO-Reihenfolge ausgegeben, auch bei einem Backlog. AutoCrit verändert Fall-, Boden- und Sprintzustand direkt und paarweise auf Client und integriertem Server, ohne eigene Movement-Pakete. Vor einem Crit-Angriff darf FakeLag stattdessen höchstens den neuesten wartenden Positionspunkt freigeben und verwirft ältere Restpakete; war bereits einer gesendet, folgt kein zweiter. Beim Ausschalten, bei Panik, beim Weltwechsel und beim Schließen werden Restpakete verworfen, statt sie als unzulässigen Burst zu senden; die nächste normale Movement-Nachricht synchronisiert die Position wieder.

Entity ESP und Block ESP sind **Overlay-Tracker mit projizierter Rechteck-Umrandung** und verwenden im Singleplayer wie im Multiplayer nur die bereits clientseitig bekannten Entities und geladenen Blöcke. Beide Ziellisten sind standardmäßig leer; es wird nichts angezeigt, bis im Reiter **ESP** ein Entity-Typ oder Block einzeln hinzugefügt wird. Die Buttons verwenden das beim Öffnen des Menüs angevisierte Ziel. Die separate Zielseite enthält ein Freitextfeld für eigene IDs, ein Suchfeld und eine scrollbare Tabelle aller registrierten Blöcke beziehungsweise Entities mit lokalisiertem Namen, ID und Aktion. Eigene IDs werden beim Hinzufügen oder Entfernen syntaktisch validiert und normalisiert; leere oder ungültige Eingaben werden abgelehnt, ohne die vorhandene Liste zu verändern. Der mehrzeilige Bulk-Bereich akzeptiert Zeilen, Kommas und Leerzeichen als Trennzeichen, entfernt Duplikate und ändert die Liste erst, nachdem sämtliche IDs validiert wurden. **+ IDs** und **− IDs** fügen mehrere Ziele hinzu beziehungsweise entfernen sie; die Statusmeldung nennt tatsächliche und angefragte Änderungen. **Export** kopiert die aktuelle Liste mit einer ID pro Zeile in die Zwischenablage und in das Bulk-Feld. **Import** validiert den Feldinhalt vollständig und ersetzt danach die bisherige Liste; eine leere oder fehlerhafte Eingabe lässt sie unverändert. Die Suche ignoriert Groß-/Kleinschreibung und durchsucht Namen sowie IDs; ein Zeilenklick fügt das Ziel hinzu oder entfernt es sofort. Duplikate werden verhindert, die Suche bleibt beim Seitenwechsel erhalten und **Liste leeren** entfernt alle Ziele des jeweiligen ESP-Bereichs. Die separate **Aktivliste** zeigt inklusive eigener, nicht registrierter IDs nur ausgewählte Ziele, deren Anzahl und Trefferzahl; **Gefilterte entfernen** löscht genau die aktuell sichtbaren Treffer, während die übrigen Ziele und ihre Reihenfolge erhalten bleiben. Beim Zurückkehren aus den Pro-Ziel-Einstellungen wird automatisch die Aktivliste oder die Gesamtliste wieder geöffnet, aus der die Bearbeitung gestartet wurde. Entity- und Block-ESP besitzen getrennte Reichweiten von **1 bis 1000 Blöcken**, jeweils sieben anklickbare Palettefarben und ein eigenes `#RRGGBB`-Feld für beliebige RGB-Farben. Jedes aktivierte Ziel kann über **Bearbeiten** eine eigene Farbe und/oder Reichweite erhalten; nicht gesetzte Werte fallen auf die Kategorie zurück. Die Blocksuche verwendet für ihr Suchvolumen die größte benötigte Reichweite, filtert jeden Treffer aber mit dessen eigenem Wert, damit die konfigurierte Zahl nächster sichtbarer Ziele (**Standard 128**) erhalten bleibt. **Through-Walls** ist für beide Bereiche standardmäßig aktiviert. Bei deaktiviertem Entity-Through-Walls entscheidet `LocalPlayer.hasLineOfSight` über die Sichtbarkeit. Die Blockprüfung castet Sichtlinien zum Zentrum sowie zu zwei gegenüberliegenden Bounding-Ecken; ein Treffer am eigenen Zielblock zählt als sichtbar, andere Blöcke verdecken das Ziel. Die Sichtprüfung läuft auch bereits bei der Auswahl der nächsten Block-Ziele innerhalb des konfigurierten Limits, damit verdeckte Treffer keine sichtbaren verdrängen. Der Entity-Gruppenfilter wird vor Distanz- und Sichtprüfung angewendet. Der Block-Gruppenfilter verändert nur die Anzeige und nicht die ausgewählte `blockEspBlocks`-Liste. **Erze** verwendet den Vanilla-Tag `ORES` zusätzlich zu `ancient_debris`; **Container** prüft positionsgenau, ob die BlockEntity ein `Container`-Inventar besitzt; **Baublöcke** umfasst solide Renderblöcke und typische Bauelemente; **Natürliche Blöcke** verwendet Tags für Holz, Pflanzen, Erde, Sand, Eis, Schnee und natürliche Steinarten; **Redstone** erfasst Signalquellen, Schienen, Knöpfe, Druckplatten und typische Redstone-Komponenten. Nicht containerbezogene Gruppen filtern bereits die Blocktypen vor der Sektionssuche, bevor der konkrete Blockstate erneut geprüft wird. Die Gruppen können sich überschneiden, beispielsweise sind Trichter sowohl Container als auch Redstone und solide Erze auch Baublöcke. Für die Umrandung werden die acht Ecken der Entity- beziehungsweise Block-`AABB` mit `GameRenderer.projectPointToScreen` projiziert und zu einem auf den Bildschirm begrenzten Rechteck kombiniert; teilweise sichtbare Boxen werden am Rand abgeschnitten. **Vollständig** zeichnet den bisherigen Rahmen, **Ecken** nur vier L-förmige Eckmarkierungen mit konfigurierbarer, standardmäßig auf acht Pixel begrenzter Länge und **Aus** keinen Rahmen. Die optionale Füllung verwendet denselben RGB-Farbton standardmäßig mit Alpha `0x30`, einstellbar über die jeweilige Fülldeckkraft, und wird nach optionalen Tracers vor dem Rahmen gezeichnet. Namen und Distanz werden unabhängig aus- und eingeblendet; ohne beide Bestandteile entfällt der Text vollständig. **Zielfarbe** entspricht dem bisherigen Text mit dunklem Hintergrund, **Weiß** verwendet weißen Text mit Hintergrund und **Ohne Hintergrund** behält die Zielfarbe, lässt aber die Hintergrundfläche weg. Textschatten und Text-Hintergrunddeckkraft lassen sich für Entity und Block ESP getrennt einstellen; Standard sind aktivierter Schatten und 50 % Deckkraft. Bei aktiviertem Through-Walls gibt es keine Okklusionsprüfung. Bei geöffneten Screens werden die Overlays ausgeblendet. Block ESP durchsucht nur die eigene `blockEspBlocks`-Liste standardmäßig alle **10 Ticks** sowie nach jeder Konfigurationsänderung; das Intervall ist auf **1–100 Ticks** einstellbar. Dabei werden ausschließlich geladene Chunks innerhalb von Reichweite und effektivem Sichtradius mittels vanilla Palettenprüfung durchsucht; Sektionen ohne Zielblock werden übersprungen und höchstens das konfigurierte Ziel-Limit (**Standard 128**, einstellbar **1–512**) behalten. Bei Priorität **Nächste** werden die Sektionen nach ihrer minimalen Distanz sortiert und die Suche stoppt frühzeitig, sobald keine näheren Treffer mehr möglich sind. So wird auch bei 1000 Blöcken kein Würfel mit über acht Milliarden Positionen iteriert. **Blickzentrum** priorisiert stattdessen das Skalarprodukt mit der Blickrichtung und nutzt Distanz als Tiebreaker; dafür müssen zusätzliche Sektionen geprüft werden. Entity-Kandidaten werden standardmäßig **jedes Frame** neu gesammelt. Bei einem größeren Entity-Scan-Intervall werden nur neue Kandidaten verzögert aufgenommen, während Position, Distanz, Reichweite und Sichtlinie bestehender Ziele weiterhin jeden Frame geprüft werden. Das Entity-Limit **0** bedeutet **Unbegrenzt** und erhält zusammen mit **Jedes Frame** den bisherigen direkten Rendering-Pfad; positive Limits wählen nach Distanz oder Blickzentrum aus. Nicht geladene Blöcke können nicht angezeigt werden; die XRay-Liste bleibt unabhängig.

Der Reset für `M` und den Menü-Panik-Button deaktiviert alle nativen Flags einschließlich Anti Hunger, No Fog, AutoRespawn, AntiAFK und AutoGap, setzt die Client-Timer zurück, blendet beide ESP-Overlays aus, verwirft wartende FakeLag-Pakete und stellt Kollisionen, Flugrechte, Geschwindigkeiten, Reichweiten, Fallschaden, Abbaugeschwindigkeit, Sprungkraft, Schrittstufe, die vergrößerte Kollisionsbox, Attack-/Sprint-Taste, Nachtsicht und Blockdarstellung wieder her. Laufende Essens-, Gap-, Totem- und manuelle Kampf-Wechsel werden ebenfalls zurückgenommen. `M` speichert die vorherige Auswahl erst nach diesem Reset für die spätere Wiederherstellung; der Menü-Panik-Button verwirft sie stattdessen.

## Java-/Rust-Aufteilung

Rust besitzt die Aktivierungszustände einschließlich erweiterter 64-Bit-Flags, Snapshots, Speed-Stufen, Reapply-Timing und CPS-genaue AutoClick-Zeitsteuerung. Java übernimmt Fabric- und Minecraft-Aufrufe, Attribut- und Input-Steuerung, Kampf- und Inventar-Automationen, das Menü, die FakeLag-Queue, ESP-Projektion und Blocksuche, HUD, JSON-Konfiguration, Mixins und JNI-Bridge. Die Windows-DLL liegt unter `natives/windows-x86_64/shaderzen_native.dll` im JAR, wird beim Start entpackt und mit `System.load` geladen.

## Build

Voraussetzungen sind **Java 25** und eine stabile **Rust-Toolchain**. Unter Linux wird standardmäßig das Windows-Ziel `x86_64-pc-windows-gnu` gebaut:

```bash
rustup target add x86_64-pc-windows-gnu
sudo apt-get install gcc-mingw-w64-x86-64
./gradlew build
```

Der Build führt die Rust-Unit-Tests sowie Konfigurations-, Master-Toggle-, Multiplayer-Policy-, Aim-Assist-Mathematik-, Freecam-Mathematik-, FakeLag-, Client-Activity-, Menü-Input-, Cheat-Such-, UI-Zeichnungs-, ESP-Mathematik-, ESP-Zieltabellen-, ESP-Bulk-, ESP-Override-, ESP-Gruppen-, ESP-Blockgruppen-, ESP-Aktivlisten-, ESP-Performance-, ESP-Darstellung-, ESP-Preset-, ESP-Vorlagen-, Profil-, Rezept-Transfer-, XRay-Vorlagen-, HUD-Einstellungs-, XRay-Transfer-, Inventory- und Server-Automation-Smoke-Tests aus, kompiliert die Windows-DLL und packt sie in das Mod-JAR. Unter Windows läuft zusätzlich der native JNI-Smoke-Test. Das Ergebnis liegt unter `build/libs/rustperf-1.0.0.jar`. Benötigt werden **Fabric Loader 0.20.1 oder neuer** und **Fabric API 0.170.0+26.3**.

## Lizenz

CC0-1.0, entsprechend der Fabric-Projektvorlage.
