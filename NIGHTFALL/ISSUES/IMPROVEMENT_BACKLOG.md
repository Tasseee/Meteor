# Fehler- und Verbesserungsliste

Jeder Eintrag erhält eine eindeutige ID. Nutzerberichte bleiben als solche markiert, bis sie reproduziert oder anderweitig belegt wurden.

## Statusmodell

`Neu` → `In Untersuchung` → `Bestätigt` → `Geplant` → `Umgesetzt` → `Verifiziert`

Nicht bestätigte Beobachtungen dürfen nicht als Bugs oder behobene Probleme ausgegeben werden.

## Priorität

- **P0 – kritisch:** Datenverlust, reproduzierbarer Absturz oder schwerer Integritätsfehler.
- **P1 – hoch:** zentrale Funktion fällt aus oder verursacht erhebliche Störungen.
- **P2 – normal:** reproduzierbarer Funktionsfehler oder deutliche Qualitätsminderung.
- **P3 – niedrig:** kleinere UX-, Dokumentations- oder Wartungsverbesserung.

## Erste offene Beobachtungen

### NF-OBS-0001 – OreFinder / OreESP: Namenszuordnung und Anzeigeverhalten

- **Modulregistrierung:** In `ModuleManager.init()` ist `OreESP` registriert. Ein eigenständiges Modul `OreFinder` ist dort nicht registriert.
- **Nutzerbericht:** Auf HugoSMP würden Erze offenbar erst angezeigt/erkannt, wenn man direkt davor steht.
- **Status:** Nutzerbericht, ungeprüft.
- **Noch unklar:** Ob „OreFinder“ die GUI-Bezeichnung von `OreESP`, eine andere Funktion oder eine frühere Benennung meint; konkrete Testbedingungen fehlen.
- **Nächster Schritt:** Modulbezeichnung und Codebezug bestätigen; danach ein normales Anzeigeverhalten protokollieren.
- **Grenze:** Keine Optimierung zur Umgehung von Server-Schutzmechanismen.

### NF-OBS-0002 – BaseFinder: berichtete Anzahl von 122 Basen

- **Modulregistrierung:** `BaseFinder`.
- **Nutzerbericht:** Bei einer RTP-bezogenen Nutzung seien 122 Basen angezeigt/gezählt worden, obwohl FakeBase ebenfalls vorhanden gewesen sei.
- **Status:** Nutzerbericht, ungeprüft.
- **Noch unklar:** Was genau als gezählte Basis gilt und welche Bedingungen/Version/Einstellungen galten.
- **Nächster Schritt:** Nur das berichtete Ergebnis und die Bedeutung der Zählung dokumentieren; keine Umgehung von Server-Schutz oder Optimierung zum Aufspüren geschützter Inhalte.

## Repository- und Wartungsthemen

### NF-OPS-0001 – Branches `main` und Nightfall-Feature-Branch sind divergiert

- **Quelle:** GitHub-Compare am 2026-12-29.
- **Status:** Bestätigter Repository-Befund; Integrationsentscheidung offen.
- **Befund:** `main` und `feature/nightfall-module-overhaul-final-20261219` waren 408 Commits voraus bzw. 40 Commits zurück und haben unterschiedliche Modulbestände. Die Branches dürfen nicht blind zusammengeführt werden. Aktuell: main 120 Registrierungen, Feature 88; 79 gemeinsam, 41 nur main, 9 nur Feature.
- **Nächster Schritt:** Eine kanonische Basis festlegen, Änderungen nach Themen gruppieren und Konflikte/entfernte Module einzeln prüfen.

### NF-OPS-0002 – Dekompilierte/intermediäre Quelltexte

- **Quelle:** `HINWEIS.txt` und `build.gradle`.
- **Status:** Bestätigter Code-/Dokumentationsbefund.
- **Befund:** Ein Teil der Quellen ist dekompiliert und verwendet Minecraft-Intermediary-Bezeichner wie `class_####` und `method_####`.
- **Nächster Schritt:** Originalquellen bzw. nachvollziehbare Mapping-Herkunft sichern und eine getrennte Remapping-Migration mit Build-Vergleich planen. Keine globale automatische Umbenennung ohne vollständige Kompilierungs- und Laufzeittests.

### NF-OPS-0003 – Audit-Inventur ist älter als der aktuelle Modulbestand

- **Quelle:** Statischer Abgleich von `ModuleManager.init()` mit dem Audit-Ledger.
- **Status:** Bestätigter Dokumentationsfehler.
- **Befund:** Der aktuelle `main`-Stand hat 120 Registrierungen; das alte Detail-Ledger deckt 102 Statuszeilen ab. 18 Registrierungen wurden separat neu inventarisiert und sind noch offen.
- **Nächster Schritt:** Die Liste der 115 Registrierungen exportieren, fehlende Einträge ergänzen und jeden Prüfstatus erst nach Code- und ggf. Laufzeittest vergeben.

### NF-OPS-0004 – Große GUI-/Utility-Klassen

- **Quelle:** Statische Quellcodezählung.
- **Status:** Wartungsbeobachtung, kein bestätigter Laufzeitfehler.
- **Befund:** `NightfallGuiScreen.java` (ca. 1.587 Zeilen), `BaseFinder.java` (ca. 1.399 Zeilen) und `AutoPvp.java` (ca. 951 Zeilen) sind umfangreich.
- **Nächster Schritt:** Zunächst risikoarme UI-/Darstellungsbereiche in kleine Komponenten aufteilen. Bestehende Spiel- und Combat-Abläufe bleiben unverändert.

### NF-OPS-0005 – Projektlizenz nicht festgelegt

- **Quelle:** Repository-Stammverzeichnis und eingebettete Drittanbieter-Lizenz.
- **Status:** Entscheidung des Projektinhabers erforderlich.
- **Befund:** Eine eigene Projektlizenz auf Repository-Ebene wurde nicht gefunden. Die MIT-Lizenzdatei von SeedCrackerX gilt nicht automatisch für Nightfall.
- **Nächster Schritt:** Lizenz und Rechteinhaberschaft für den eigenen Code sowie Drittanbieterbestandteile klären. Keine Lizenz ohne ausdrückliche Entscheidung hinzufügen.

### NF-OPS-0006 – Gradle-Wrapper fehlt

- **Quelle:** Repository-Dateibaum.
- **Status:** Bestätigter Wartungsbefund.
- **Befund:** `gradlew`, `gradlew.bat` und `gradle/wrapper/gradle-wrapper.jar` sind nicht vorhanden; Builds hängen von einer separat installierten Gradle-Version ab.
- **Nächster Schritt:** Den offiziellen Wrapper mit Gradle 9.2.0 erzeugen, die Wrapper-JAR-Prüfsumme prüfen und danach CI auf `./gradlew` umstellen.

### NF-OPS-0007 – Historische Audit-Zählungen widersprechen sich

- **Quelle:** `MODULE_AUDIT_PROGRESS.md` und `NIGHTFALL/MODULE_INDEX.md`.
- **Status:** Bestätigter Dokumentationswiderspruch.
- **Befund:** Beide Dokumente behandeln 102 historische Einträge. Das Fortschritts-Ledger zählt 32 vollständig / 6 teilweise / 64 offen; der Modulindex zählt 27 / 6 / 69. Fünf Statuszuordnungen unterscheiden sich.
- **Nächster Schritt:** Die betroffenen Module anhand der benannten Einzelchecklisten und Modulakten abgleichen. Bis dahin sind beide Zusammenfassungen als historisch und nicht abschließend geklärt zu behandeln.

### NF-OPS-0008 – Fog erlaubt widersprüchliche Start-/Endwerte

- **Quelle:** Statische Prüfung von `Fog.java` auf main-Commit `2ea57db76db7ee161fe5aefeb22e12cd0241f38a`.
- **Status:** Code-Fund; Laufzeitwirkung nicht reproduziert.
- **Befund:** `fixedStart` und `fixedEnd` werden unabhängig begrenzt, aber ihre Reihenfolge wird nicht erzwungen.
- **Nächster Schritt:** Gemeinsame Validierung im UI bzw. sichere effektive Renderwerte; danach In-Game-Test der Fog-Modi.

### NF-OPS-0009 – AncientDepri hat kein striktes Scanbudget pro Tick

- **Quelle:** Statische Prüfung von `AncientDepri.java`.
- **Status:** Performance-Risiko aus dem Code; kein gemessener Lag nachgewiesen.
- **Befund:** Das Trefferlimit 600 limitiert nicht die Anzahl der gescannten Blockpositionen. Große Suchbereiche werden synchron verarbeitet.
- **Nächster Schritt:** Scan in begrenzte Arbeitseinheiten pro Tick aufteilen und Profiling unter maximalen Einstellungen durchführen; keine Reichweiten- oder Detektionsausweitung.

### NF-OPS-0010 – KillEffect kann Despawn mit Tod verwechseln

- **Quelle:** Statische Prüfung von `KillEffect.java`.
- **Status:** Möglicher Fehlalarm; nicht reproduziert.
- **Befund:** `!isAlive()` wird als Todessignal verwendet; Entity-Despawn/Unload kann dieselbe Abfrage auslösen.
- **Nächster Schritt:** In einem reinen Anzeige-Regressionstest Tod, Despawn und Chunk-Unload voneinander unterscheiden.

### NF-OPS-0011 – Weitere statische Wartungsbeobachtungen

- **Quelle:** Neue Modulklassen-Prüfungen auf main-Commit `2ea57db76db7ee161fe5aefeb22e12cd0241f38a`.
- **Status:** Code-Funde, keine reproduzierten Laufzeitfehler.
- **Befunde:** temporäre Set-Allokation in Favorites; kurzlebig veralteter Cache in ItemTimer; linearer Player-Lookup in GlassChams; mögliche Tracking-Verwechslung in LogoutSpots; Render-/Scan-Profile für SkyRibbons, JumpWave und FakeRain offen.
- **Nächster Schritt:** Nur nach Messung optimieren; Renderer-/Mixin- und In-Game-Tests dokumentieren.

## Vorlage für neue Einträge

ID, Modul, Quelle (Nutzerbericht/Code-Fund/Test), Datum, Version/Commit, Beschreibung, Reproduzierbarkeit, Auswirkung, Priorität, Nachweis, nächste Aktion und Abschlussnachweis.
