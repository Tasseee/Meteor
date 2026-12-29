# AncientDepri

- **Aktuelle Registrierung:** `src/main/java/dev/nightfall/module/ModuleManager.java`
- **Modulklasse:** `src/main/java/dev/nightfall/modules/AncientDepri.java`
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

- **Quelle:** `AncientDepri.java`.
- Die Beschreibung und die Implementierung begrenzen die Suche auf geladene Chunks; es werden keine Chunks erzwungen oder nachgeladen.
- Reichweite ist auf 8–64 Blöcke begrenzt; der Scan läuft zeitgesteuert, die Trefferliste ist auf 600 Einträge begrenzt und Veins über acht Blöcke werden verworfen.
- Weltwechsel und Disable leeren die Trefferliste; Weltgrenzen werden bei der Y-Suche berücksichtigt.
- **Wichtiges Performance-Risiko:** Das 600er-Limit begrenzt nur die Anzahl gespeicherter Treffer, nicht die Anzahl geprüfter Blockpositionen. Bei maximaler Reichweite kann die verschachtelte X/Z/Y-Schleife einen großen Teil des geladenen Volumens in einem Tick-Durchlauf abfragen. Ein striktes Arbeitsbudget pro Tick bzw. ein inkrementeller Scan wäre für Stabilität sinnvoll; Reichweite oder Erkennung sollen dafür nicht erweitert werden.
- **Status:** Statische Prüfung der Modulklasse; Messung bei maximaler Reichweite und großen geladenen Bereichen offen.

## Änderungsprotokoll

- 2026-12-29: Modulakte im Zuge der 120er-Inventur angelegt.
