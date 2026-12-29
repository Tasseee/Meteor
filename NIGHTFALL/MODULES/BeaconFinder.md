# BeaconFinder

- **Aktuelle Registrierung:** `src/main/java/dev/nightfall/module/ModuleManager.java`
- **Modulklasse:** `src/main/java/dev/nightfall/modules/BeaconFinder.java`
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

- **Quelle:** `BeaconFinder.java`.
- Die Klasse erbt die gemeinsame Block-Entity-ESP-Basis und beschränkt die Auswahl auf Beacon-Block-Entities.
- Die Koordinatenanzeige ist optional; es gibt in der Modulklasse keine eigenen Threads, Listener oder persistente Daten.
- Die Basisklasse `BlockEntityEsp` übernimmt Suche, Reichweitenbegrenzung und HUD-Zeichnung und ist im Rahmen dieser Einzelprüfung nicht vollständig neu auditiert.
- **Status:** Modul-spezifische Auswahl-/Label-Logik geprüft; Audit der Basisklasse und In-Game-Test offen.

## Änderungsprotokoll

- 2026-12-29: Modulakte im Zuge der 120er-Inventur angelegt.
