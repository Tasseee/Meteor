# GlassChams

- **Aktuelle Registrierung:** `src/main/java/dev/nightfall/module/ModuleManager.java`
- **Modulklasse:** `src/main/java/dev/nightfall/modules/GlassChams.java`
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

- **Quelle:** `GlassChams.java`.
- Spieler-/Item-Anzeige, eigener Spieler, Unsichtbarkeit, Reichweite, Alpha und Glow-Schichten werden separat über begrenzte Settings gesteuert.
- Die lokale Spielerreferenz und Welt werden in `shouldRenderPlayer` geprüft; der eigene Spieler wird zusätzlich an die First-Person-Kameraeinstellung gebunden.
- **Wartungsrisiko:** `shouldRenderPlayer(entityId)` durchsucht die gesamte Player-Liste bei jedem Aufruf. Falls der Renderer die Methode pro gerendertem Modell mehrfach abfragt, kann das bei vielen Spielern unnötige lineare Suchen verursachen. Erst mit Profiler-Messung bewerten.
- **Offen:** Mixin-/Renderer-State-Restoration, Items und lokale First-Person-Sonderfälle sind hier noch nicht geprüft.
- **Status:** Statische Modulklassen-Prüfung; In-Game- und Renderpfadtest offen.

## Änderungsprotokoll

- 2026-12-29: Modulakte im Zuge der 120er-Inventur angelegt.
