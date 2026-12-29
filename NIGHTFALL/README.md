# Nightfall – Qualitäts- und Verbesserungsprojekt

Nightfall ist die zentrale, langfristige Wissens-, Fehler- und Verbesserungsdatenbank für den Client. Sie hält den belegten Zustand jedes registrierten Moduls fest und unterstützt dabei, bestätigte, zulässige Probleme nachvollziehbar zu beheben.

## Grundregeln

- Vor jeder Arbeit den aktuellen Stand von `main`, diese Anleitung, den Modulindex, den Fortschritt und die betreffende Modulakte lesen.
- Nutzerberichte, Code-Funde und reproduzierte Testergebnisse klar voneinander trennen.
- Nichts als getestet oder behoben markieren, wenn kein passender Nachweis vorliegt.
- Ursache und Auswirkungen untersuchen, dann eine kleine, isolierte Änderung durchführen.
- Nach einer Änderung passende Tests/Builds ausführen und Commit sowie Ergebnis dokumentieren.
- Screenshots und Logs nur mit bereinigten, nicht vertraulichen Informationen ablegen. Keine Tokens, Passwörter, Sitzungsdaten oder privaten Kontoinformationen speichern.
- Es gibt keine automatische Telemetrie: Beobachtungen kommen aus Code, Tests und Dateien, die der Nutzer bereitstellt.

## Aktueller Inventur- und Prüfstatus

Der aktuelle `main`-Stand `2ea57db76db7ee161fe5aefeb22e12cd0241f38a` (2026-12-19) enthält **120 eindeutige Modulregistrierungen** in `ModuleManager.init()`.

Die folgenden Detailakten und Prüfstatus stammen jedoch aus älteren Inventuren (101/102 Einträge aus November 2026). Sie wurden noch nicht vollständig mit den 120 aktuellen Registrierungen abgeglichen. Deshalb sind die alten Anzahlen und Prozentwerte **historische Angaben**, keine aktuelle Audit-Abdeckung. Neu hinzugekommene Module gelten nicht automatisch als geprüft.

Das Fortschritts-Ledger zählt historisch 32 vollständig, 6 teilweise und 64 offene Einträge. Der alte Modulindex zählt abweichend 27/6/69 für dieselben 102 Einträge; fünf Statuszuordnungen müssen noch einzeln abgeglichen werden. Weitere 18 Registrierungen hatten im alten Ledger noch keinen Prüfstatus. Die [vollständige Inventur](INVENTORY/2026-12-29.md) listet alle 120 und kennzeichnet historische Statuswerte ausdrücklich. Für 17 der 18 Module ohne alten Status liegt inzwischen eine statische Modulklassen-Prüfung vor; vollständige Renderer-/Mixin- und Laufzeittests stehen noch aus.

## Projektgrenzen

Nightfall dokumentiert und verbessert allgemeine Codequalität, Stabilität, Bedienoberfläche, Einstellungen, Ressourcenverwaltung, Fehlerbehandlung und legitime Kompatibilität. Es wird nicht verwendet, um Anti-Cheat, Server-Schutzmaßnahmen oder Kicks zu umgehen. Automatisierte Angriffe, Zielauswahl, Aim-, Klick-/Tap-Timing, Kampfsequenzen und entsprechende Ausführungslogik werden nicht optimiert oder zuverlässiger gemacht. Bei solchen Modulen beschränken sich zulässige Arbeiten auf Dokumentation und nicht-kampfrelevante Anzeige- oder Qualitätsfragen.

## Schnellzugriff

- [Modulindex](MODULE_INDEX.md) – historische Modulliste; Abgleich mit den 115 aktuellen Registrierungen offen.
- [Fortschritt](PROGRESS.md) – übernommener Prüfstand; Zählung muss mit der aktuellen Inventur abgeglichen werden.
- [Fehler- und Verbesserungsliste](ISSUES/IMPROVEMENT_BACKLOG.md) – zentrale Sammlung mit IDs, Priorität und Status.
- [Testbereich](TESTING/README.md) – Ablauf und [Testbericht-Vorlage](TESTING/TEST_REPORT_TEMPLATE.md).
- [Belegablage](EVIDENCE/README.md) – Screenshots und Logs.
- [Modulakten](MODULES/) – eine Seite je registriertem Modul.

## Arbeitsablauf

```mermaid
flowchart TD
    A["Quellcode / Registrierung"] --> B["Modulakte prüfen"]
    C["Nutzerbericht / Test / Screenshot / Log"] --> D["Testbericht mit Bedingungen"]
    B --> E["Fehler oder Verbesserung erfassen"]
    D --> E
    E --> F["Ursache und Auswirkung prüfen"]
    F --> G["Kleine, zulässige Änderung"]
    G --> H["Build und passende Tests"]
    H --> I["Ergebnis, Commit und Beleg speichern"]
    I --> B
```

## Beleg- und Statussprache

- **Nutzerbericht, ungeprüft:** vom Nutzer beschrieben, noch nicht unabhängig reproduziert.
- **Code-Fund:** aus dem aktuellen Quellcode abgeleitet; kein Beweis für Verhalten im Spiel.
- **Reproduziert:** unter dokumentierten Bedingungen wiederholt beobachtet.
- **Bestätigter Fehler:** Ursache und tatsächlicher Fehler sind ausreichend belegt.
- **Behoben:** Änderung vorhanden und mit passendem Test/Build überprüft.
- **Offen:** wichtige Bedingungen oder Nachweise fehlen.

Die Modulprüfstände werden aus dem bestehenden `MODULE_AUDIT_PROGRESS.md` übernommen. Die neuen Modulakten sind zunächst strukturierte Dokumentationsgerüste; dadurch wird kein neues In-Game-Testing behauptet.
