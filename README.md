# Sayo's Crystal Optimizer 1.1.0
Client-Mod für Minecraft Java 1.21.11 (Fabric + Fabric API). Keine Serverinstallation.

**Stand:** Noch nicht gegen das echte Minecraft gebaut und noch nicht im Spiel getestet.
Schlägt der Build fehl oder stürzt das Spiel ab, schick das Log.

## Bauen
**GitHub (ohne lokale Tools):** neues Repository, `sayos-crystal-optimizer.zip` hochladen,
Datei `.github/workflows/build.yml` anlegen (Inhalt aus der mitgelieferten build.yml).
Unter *Actions* das Artefakt `sayos-crystal-optimizer-jar` herunterladen und entpacken.

**Lokal:** JDK 21 oder neuer und Gradle 9.9.4, dann `gradle build`. Die JAR liegt in `build/libs/`.

## Installieren
1. Instanz mit Fabric für 1.21.11 anlegen.
2. `sayos-crystal-optimizer-1.1.0.jar` und die Fabric API in deren `mods`-Ordner legen.
3. Im Spiel **K** drücken (änderbar unter Steuerung).

## Bedienung
Suchen: im Menü lostippen. Auswahlfelder schalten per Klick weiter. HUD-Elemente verschiebst du
im HUD-Editor. In **Input** kannst du „Rechtsklick halten: Crystals platzieren“ aktivieren
und die Wiederholrate von **5 bis 10 CPS** einstellen. Halte danach mit einem Endkristall
in der Hand die rechte Maustaste. Profile: Default, Performance, High Ping, Custom.
Export/Import läuft über die Zwischenablage. Profile speichern die PvP-Werte,
Menü- und HUD-Einstellungen gelten überall.
Dateien: `config/sayoscrystaloptimizer/`.

## Was die Mod nicht kann
- **Ping senken.** "Zero Ping" blendet den getroffenen Crystal nur optisch aus. Du kannst dadurch
  nicht früher neu platzieren: dafür müsste die Entity samt Hitbox entfernt werden.
- **Server-Ping senken oder serverseitige Aktionen beschleunigen.** Die Haltefunktion erzeugt
  nur normale clientseitige Rechtsklick-Eingaben im gewählten Intervall; sie umgeht weder
  Server-Tickrate noch Serverregeln.
- **Lautstärke über 100 %.** Minecraft begrenzt sie. Crystals haben nur den Explosionssound,
  deshalb gibt es einen Regler. Er wirkt auch auf TNT, Betten und Anker.
- **Explosions-Transparenz und Explosions-Flash.** Nicht umgesetzt: die Wolke wird undurchsichtig
  gerendert, einen separaten Blitz haben Explosionen nicht.
- **Getrennte Regler** für Drehung und Auf-und-ab: beide laufen über denselben Zeitwert.

## Gut zu wissen
- "Bestätigt" heißt: der Server hat den Crystal entfernt bzw. erzeugt. Ob durch dich, lässt sich
  nicht sicher unterscheiden.
- Glow leuchtet nur bei Sichtkontakt, damit er nicht als ESP wirkt.
- Partikel-Einstellungen gelten für alle Explosionen.
- Sodium: keine Eingriffe in Sodium-Code, die Kombination ist aber ungetestet.
- **Serverregeln prüfen.** Manche Server verbieten Crystal-Optimizer, auch rein optische.
  Vorhersage und Doppelangriff-Sperre lassen sich abschalten.
