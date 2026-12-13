# Fusspfleger Styles (Fabric, Minecraft 1.21.11)

Client-seitige Mod. Menü öffnen: **Right Shift** (Standard).
Die Taste änderst du in Minecraft unter **Optionen → Steuerung → Tastenbelegung → "Fusspfleger Styles"**.

## Features
- **Drop Protection**: geschützte Items können nicht gedroppt werden, Inventory Lock, Hotbar Lock
- **Dropped Loot**: Darstellungsstil für gedroppte Items (global oder pro Item)
- **Effects**: Kill / Mace / Totem Pop, 4 Effekt-Arten, Farbe (Hue/Saturation/Brightness), Size, Density, Speed
- **Handheld Items Size**: Größe und Position pro Item, links/rechts getrennt
- **Dropped Item Scale**: Größe gedroppter Items pro Item
- **Totem Pop Size**: Größe der Totem-Animation, Replay, Test in game

Einstellungen werden in `config/fusspfleger_styles.json` gespeichert.

## Mod bauen (ohne lokale Installation, empfohlen)
1. Auf github.com ein neues Repository erstellen.
2. Den kompletten Inhalt dieses Ordners hochladen (inkl. dem versteckten Ordner `.github`).
3. Im Repository auf **Actions** gehen, der Workflow "build" läuft automatisch.
4. Nach dem Durchlauf unter **Artifacts → fusspfleger-styles** die `.jar` herunterladen.
5. Die `.jar` in den `mods`-Ordner legen. Zusätzlich wird die **Fabric API** benötigt.

## Mod lokal bauen
Java 21 und Gradle 9.2.1 installieren, dann im Projektordner: `gradle build`.
Die Mod liegt danach in `build/libs/`.

## Falls etwas nicht funktioniert
- Build-Fehler: die Fehlermeldung aus dem Actions-Log kopieren.
- Spiel startet, aber ein Feature fehlt: `logs/latest.log` nach "Fusspfleger" und "Mixin" durchsuchen.
  Jedes Rendering-Feature ist in einer eigenen Mixin-Datei gekapselt (required=false),
  ein Fehler in einem Feature legt die anderen nicht lahm.
