# Fog

- **Aktuelle Registrierung:** `src/main/java/dev/nightfall/module/ModuleManager.java`
- **Modulklasse:** `src/main/java/dev/nightfall/modules/Fog.java`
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

- **Quelle:** `Fog.java`.
- Render-/Umgebungsparameter und Farbanpassung sind über begrenzte Settings konfigurierbar.
- Die Kamera-/Submersion-Abfrage ist gegen frühe Initialisierungsphasen abgesichert: Renderer und Kamera werden auf `null` geprüft.
- **Risiko:** `fixedStart` und `fixedEnd` sind getrennt begrenzt, aber die Klasse erzwingt nicht, dass Start kleiner als Ende bleibt. Ungünstige Kombinationen können einen ungültigen Fog-Bereich an den Renderpfad geben.
- **Nächster Schritt:** Eingaben im UI gegenseitig validieren oder den effektiven Endwert beim Rendern auf mindestens Start plus Mindestabstand begrenzen.
- **Status:** Statische Prüfung der Modulklasse; Mixin-/Renderverhalten und Dimensionen nicht im Spiel verifiziert.

## Änderungsprotokoll

- 2026-12-29: Modulakte im Zuge der 120er-Inventur angelegt.
