# ShaderZen

Eine moderne Click-GUI für Minecraft 26.3 auf Basis von Fabric.

## Bedienung

- **Right Shift** öffnet und schließt die GUI, auch aus dem Hauptmenü.
- **Linksklick** schaltet ein Modul um.
- **Rechtsklick** öffnet die Modul-Details.
- **/** oder **Strg + F** fokussiert die Suche.
- In den Details lassen sich Slider ziehen, Modi wechseln und globale Tasten belegen.
- Mausrad scrollt durch Module und Einstellungen; am oberen Fensterbalken lässt sich die GUI verschieben.

## Oberfläche

- Responsive Desktop-, Dense- und Tiny-Layouts
- Kategorien, Suche und Aktiv-/Inaktiv-Filter
- Animierte Karten, Toggles, Slider und Hinweise
- Eigene Vektor-Icons ohne externe Texturen
- Lokale JSON-Persistenz unter `config/shaderzen-modules.json`

## Modul-Logik

Die enthaltenen Module sind derzeit UI-Beispiele mit Zustand, Einstellungen, Tastenbelegung und Persistenz. Gameplay-Effekte sind noch nicht implementiert. Die Klasse `Module` stellt dafür die Hooks `onEnable`, `onDisable` und `tick` bereit.

## Build

```bash
./gradlew build
```

Voraussetzung ist JDK 25.

## License

CC0-1.0
