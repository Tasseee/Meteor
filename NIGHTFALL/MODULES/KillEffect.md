# KillEffect

- **Aktuelle Registrierung:** `src/main/java/dev/nightfall/module/ModuleManager.java`
- **Modulklasse:** `src/main/java/dev/nightfall/modules/KillEffect.java`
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

- **Quelle:** `KillEffect.java`; Kategorie und Beschreibung kennzeichnen das Feature als visuellen Effekt.
- Enable, Disable und Weltwechsel setzen Effektliste und Zielreferenz zurück.
- Effektlebensdauer und maximale Effektzahl sind begrenzt; die Liste wird nach Ablauf bereinigt.
- **Beobachtetes Risiko:** Die Erkennung behandelt sowohl Lebenspunkte <= 0 als auch `!isAlive()` als Tod. Ein Entity-Unload/Despawn kann daher unter Umständen einen visuellen Kill-Effekt auslösen, ohne dass ein Kill bestätigt wurde.
- **Nächster Test:** Target-Despawn, Chunk-Unload und Weltwechsel getrennt vom tatsächlichen Tod testen. Keine Änderung an Angriffs-/Zielausführung vorgenommen.
- **Status:** Statische Prüfung der Anzeige-/Effektklasse; In-Game-Verifikation offen.

## Änderungsprotokoll

- 2026-12-29: Modulakte im Zuge der 120er-Inventur angelegt.
