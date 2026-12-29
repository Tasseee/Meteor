# ItemTimer

- **Aktuelle Registrierung:** `src/main/java/dev/nightfall/module/ModuleManager.java`
- **Modulklasse:** `src/main/java/dev/nightfall/modules/ItemTimer.java`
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

- **Quelle:** `ItemTimer.java`.
- Cache wird alle fünf Ticks erneuert; Reichweite, Despawn-Alter und maximale Anzeigezahl sind begrenzt.
- Cache-Obergrenze liegt bei höchstens 600 Einträgen; die HUD-Ausgabe wird zusätzlich auf den eingestellten Maximalwert (höchstens 150) begrenzt.
- Disable, Weltwechsel und fehlende Spieler-/Weltreferenzen leeren den Cache.
- **Kleiner Aktualitätsrandfall:** Zwischen zwei Cache-Erneuerungen kann ein aufgesammeltes oder verschwundenes Item noch bis zu vier Ticks als alter Cache-Eintrag bestehen. Der Renderer prüft Alter und Reichweite erneut, aber nicht explizit, ob das Entity noch in der Welt enthalten ist.
- **Status:** Statische Prüfung der Modulklasse; In-Game-Profiling mit vielen Items offen.

## Änderungsprotokoll

- 2026-12-29: Modulakte im Zuge der 120er-Inventur angelegt.
