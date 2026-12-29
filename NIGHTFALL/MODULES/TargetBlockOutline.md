# TargetBlockOutline

- **Aktuelle Registrierung:** `src/main/java/dev/nightfall/module/ModuleManager.java`
- **Modulklasse:** `src/main/java/dev/nightfall/modules/TargetBlockOutline.java`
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

- **Quelle:** `TargetBlockOutline.java`.
- Prüft Spieler/Welt, Raycast-Typ und gültige Projektion, bevor gezeichnet wird.
- Nutzt nur HUD-Projektion und `Draw.box`; keine eigene Welt-Vertex-Pipeline oder dauerhafte Ressource.
- Der Block wird nur markiert, wenn der Block direkt darunter eine nichtleere Kollisionsform besitzt.
- **Risiko / Testbedarf:** Diese Support-Block-Bedingung unterdrückt absichtlich(?) schwebende bzw. nicht abgestützte Treffer; das tatsächliche gewünschte Verhalten sollte mit Pflanzen, Stufen und nicht-soliden Blöcken geprüft werden.
- **Status:** Statische Prüfung der kleinen Modulklasse; Renderverhalten nicht verifiziert.

## Änderungsprotokoll

- 2026-12-29: Modulakte im Zuge der 120er-Inventur angelegt.
