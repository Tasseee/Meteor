# LogoutSpots

- **Aktuelle Registrierung:** `src/main/java/dev/nightfall/module/ModuleManager.java`
- **Modulklasse:** `src/main/java/dev/nightfall/modules/LogoutSpots.java`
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

- **Quelle:** `LogoutSpots.java`, aktuelle main-Inventur.
- Nullprüfungen für Spieler, Welt, Netzwerkverbindung, Player-List-Einträge und Profile sind vorhanden.
- Die Player-List-Entfernung wartet 400 ms; der Fallback für lokal geladene, nicht gelistete Spieler wartet 1.200 ms und begrenzt die Reichweite auf höchstens den kleineren konfigurierten Wert.
- Markerzahl ist konfigurierbar und begrenzt (maximal 128); alte Positionsdaten und Marker werden zeitbasiert entfernt.
- Disable und Weltwechsel leeren die Tracking-Maps und Marker.
- **Risiko / Testbedarf:** Entity-Unload oder Tracking-Verlust kann weiterhin wie ein Logout aussehen. Der Fallback reduziert, eliminiert diese Verwechslung aber nicht. In-Game-Test für Chunk-/Entity-Unloads fehlt.
- **Status:** Statische Prüfung der Modulklasse; Renderer-/Serververhalten nicht verifiziert.

## Änderungsprotokoll

- 2026-12-29: Modulakte im Zuge der 120er-Inventur angelegt.
