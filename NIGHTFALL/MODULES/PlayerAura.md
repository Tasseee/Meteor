# PlayerAura

- **Aktuelle Registrierung:** `src/main/java/dev/nightfall/module/ModuleManager.java`
- **Modulklasse:** `src/main/java/dev/nightfall/modules/PlayerAura.java`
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

- **Quelle:** `PlayerAura.java`; Kommentar, Kategorie und Renderer-Verknüpfung kennzeichnen die Funktion als kosmetische Aura.
- Enable/Disable/Weltwechsel setzen den Ground-Status zurück; die Bodensuche prüft maximal sieben Blockpositionen unter dem Spieler pro Tick.
- Palettenwerte werden über `refreshPalette()` einmal je Frame aufgelöst; die Farbinterpolation selbst ist eine kleine reine Berechnung.
- Die Klasse enthält keine Zielauswahl- oder Angriffsausführung.
- **Offen:** Der große `PlayerAuraRenderer` ist separat auf Render-State-Restoration, Partikel-/Geometriebudget und First-Person-Verhalten zu prüfen.
- **Status:** Statische Prüfung der Modulklasse; Renderer und In-Game-Performance offen.

## Änderungsprotokoll

- 2026-12-29: Modulakte im Zuge der 120er-Inventur angelegt.
