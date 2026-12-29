# EntityEsp2D

- **Aktuelle Registrierung:** `src/main/java/dev/nightfall/module/ModuleManager.java`
- **Modulklasse:** `src/main/java/dev/nightfall/modules/EntityEsp2D.java`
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

- **Quelle:** `EntityEsp2D.java`.
- Entitäten werden über eine konfigurierbare Registry-Liste gefiltert; Reichweite ist auf 8–256 Blöcke begrenzt.
- Die HUD-Projektion prüft die acht AABB-Ecken, verwirft vollständig außerhalb liegende Bounds und begrenzt die resultierende Box auf den Bildschirm.
- Fehler bei Registry-Lookups führen zu einem sicheren Fallback (kein Match bzw. weiße Standardfarbe).
- **Risiko / Testbedarf:** Die Bounds werden aus den erfolgreich projizierten Ecken berechnet. Teilweise hinter der Kamera liegende AABBs und sehr große Entity-Mengen benötigen In-Game-/Performance-Tests. Pro Entity entstehen temporäre AABB-Objekte.
- **Status:** Statische Prüfung der Modulklasse; Projektion und Rendering nicht im Spiel verifiziert.

## Änderungsprotokoll

- 2026-12-29: Modulakte im Zuge der 120er-Inventur angelegt.
