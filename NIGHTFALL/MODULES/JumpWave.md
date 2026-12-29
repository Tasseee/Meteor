# JumpWave

- **Aktuelle Registrierung:** `src/main/java/dev/nightfall/module/ModuleManager.java`
- **Modulklasse:** `src/main/java/dev/nightfall/modules/JumpWave.java`
- **Inventur-Commit:** `2ea57db76db7ee161fe5aefeb22e12cd0241f38a` (main, 2026-12-19)
- **Auditstatus:** Neu in die aktuelle Inventur aufgenommen; vollständige Codeprüfung steht aus.
- **Laufzeittests:** Nicht durchgeführt bzw. nicht durch diese Akte nachgewiesen.

## Prüfprotokoll

Diese Akte ist zunächst ein Dokumentationsgerüst. Sie enthält noch keine bestätigten Aussagen über das Laufzeitverhalten des Moduls.

- [ ] Registrierung, Kategorie, Beschreibung und Konstruktor geprüft
- [ ] Einstellungen, Standardwerte, Grenzen und Konfigurationsschlüssel geprüft
- [ ] Enable-/Disable- und Weltwechsel-Lifecycle geprüft
- [ ] Tick-, HUD-, Render-, Event- und Mixin-Anbindungen geprüft
- [ ] Nullwerte, Grenzen, ungültige Daten und Fehlerpfade geprüft
- [ ] Ressourcenfreigabe, Listener und Threads geprüft
- [ ] Performance im relevanten Ausführungspfad bewertet
- [ ] Kompatibilität mit Minecraft/Fabric-Version geprüft
- [ ] Passende Unit-/Regressionstests ergänzt
- [ ] In-Game-Test mit Version, Commit und Bedingungen dokumentiert
- [ ] Modulindex und Audit-Ledger aktualisiert

## Statische Codeprüfung (2026-12-29)

- **Quelle:** `JumpWave.java`; ausdrücklich rein visuelles Modul.
- Weltwechsel, Disable und fehlende Welt/Spielerreferenzen setzen Wellen, Scan-Jobs und Tracking-Zustand zurück.
- Wellenzahl ist begrenzt; pro Tick werden maximal 256 Spalten verarbeitet. Radius, Dauer, Höhe und maximale Wellenzahl haben begrenzte Settings.
- Terrain-Abfragen verwenden nur den aktuellen Weltzustand und begrenzte vertikale Suchbereiche.
- **Risiko / Testbedarf:** Das Offset-Array wird bei jeder neuen Welle synchron aufgebaut; mehrere schnelle Sprung-/Landeevents können gleichzeitig mehrere Scan-Jobs erzeugen. Maximalfall in einem In-Game-Profiler prüfen.
- **Status:** Statische Modulklassen-Prüfung; Renderer und tatsächliche Tick-Last nicht verifiziert.

## Änderungsprotokoll

- 2026-12-29: Modulakte im Zuge der 120er-Inventur angelegt.
