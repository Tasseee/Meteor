# Modulindex

> **Inventurwarnung (2026-12-29):** Der aktuelle `main`-Commit `2ea57db76db7ee161fe5aefeb22e12cd0241f38a` enthält 120 eindeutige Registrierungen in `ModuleManager.init()`. Die nachfolgende Liste und ihre Prüfstatus basieren auf einer älteren 102-Einträge-Inventur. Sie ist deshalb nicht vollständig aktuell; fehlende/neue Registrierungen müssen ergänzt und einzeln geprüft werden. Die historischen Statuszahlen sind keine aktuelle Audit-Abdeckung.


**Aktueller main-Commit:** `2ea57db76db7ee161fe5aefeb22e12cd0241f38a`  
**Nutzungsanzeige:** Aktivierungen und aktive Zeit stehen bei jedem Modul im ClickGUI; Details in [`MODULE_USAGE.md`](MODULE_USAGE.md).  
**Historisch dokumentierte Code-Prüfungen (nicht erneut am aktuellen Commit bestätigt):** `BaseFinder`, `AdvancedWorldOverlay`, `AutoCraftPlanner`, `AutoSmelter`, `DroppedItemNotifier`, `LowHealthWarning`, `CustomCrosshair`, `DebugHud`, `AutoBreed`, `BlockNotifier`, `FavoriteChunk`, `FirstPersonStyle`, `Hats`, `MovementParticles`, `ParticleTrail`, `SkyVisuals`, `BlockESP`, `ChunkEsp`, `ItemEsp`, `StorageEsp`, `EntityEsp`, `PlayerEsp`, `SpawnerEsp`, `AutoFish` und `AutoSign`, `GUITheme`, `FriendManager`, `HitParticles`, `JumpCircles`, `Minimap`, `ModuleList` und `ScannerHud`, `FakeStats`, `GlowESP`, `SafeWalk`, `Step`, `WeaponAnimations`, `WorldLyrics`, `SpotifyLyricsHud`, `AutoFarm` und `LootDropFinder`, `FreeLook`, `Freecam`, `TargetMarker`, `StructureESP`, `OreESP`, `StaffWatch`, `AntiVanishHints` und `SpawnerProtect`, `BoatFly`, `ElytraFly`, `Fly`, `Jesus`, `LongJump`, `NoFall`, `Speed`, `Sprint` und `WaterWalk`, `GhostSkin`, `ItemGlow` (Rendererpfade geprüft; In-Game-Tests offen) (Build-/In-Game-Tests offen)  
**Quelle:** `src/main/java/dev/nightfall/module/ModuleManager.java`  
**SHA der ModuleManager-Datei:** `${mmMain.result.sha}`  
**Aktuelle Registrierungen:** **120**. Vollständige Liste: [Inventur 2026-12-29](INVENTORY/2026-12-29.md).

## Historischer Prüfstatus (102-Einträge-Snapshot)

> **Zählabweichung:** Diese Index-Zusammenfassung zählt 27 vollständig / 6 teilweise / 69 offen. Das detaillierte `MODULE_AUDIT_PROGRESS.md` führt 32 vollständig / 6 teilweise / 64 offen auf. Beide summieren sich auf 102; die fünf abweichenden Statusfälle sind noch nicht einzeln abgeglichen. Die aktuellen 120 Registrierungen und die historische Abweichung sind in [Inventur 2026-12-29](INVENTORY/2026-12-29.md) dokumentiert.


| Auditstatus | Anzahl | Anteil |
|---|---:|---:|
| Vollständig geprüft | 27 | 26,5 % |
| Teilweise geprüft | 6 | 5,9 % |
| Offen | 69 | 67,6 % |
| **Gesamt** | **102** | **100 %** |

Maßgeblich ist `MODULE_AUDIT_PROGRESS.md`. Ein Code-Review mit offenem Laufzeittest zählt nicht automatisch als vollständiger Audit.

## Historische Modulliste (102-Einträge-Snapshot)

Die folgende alphabetische Tabelle stammt aus dem früheren 102-Einträge-Audit. Die zusätzlichen 18 Einträge des aktuellen `main` sind im Abschnitt „Neu inventarisierte Registrierungen“ und in der [aktuellen 120er-Inventur](INVENTORY/2026-12-29.md) aufgeführt.

## Alle registrierten Module

| Modul | Quellcode | Prüfstatus |
|---|---|---|
| [`AdvancedWorldOverlay`](MODULES/AdvancedWorldOverlay.md) | `src/main/java/dev/nightfall/modules/AdvancedWorldOverlay.java` | Code geprüft; Laufzeittest offen |
| [`AntiCheatMonitor`](MODULES/AntiCheatMonitor.md) | `src/main/java/dev/nightfall/modules/AntiCheatMonitor.java` | Vollständig geprüft |
| [`AntiVanishHints`](MODULES/AntiVanishHints.md) | `src/main/java/dev/nightfall/modules/AntiVanishHints.java` | HUD überarbeitet; Build-/Laufzeittest offen |
| [`ArmorHud`](MODULES/ArmorHud.md) | `src/main/java/dev/nightfall/modules/ArmorHud.java` | Vollständig geprüft |
| [`Atmosphere`](MODULES/Atmosphere.md) | `src/main/java/dev/nightfall/modules/Atmosphere.java` | Vollständig geprüft |
| [`AutoAnchor`](MODULES/AutoAnchor.md) | `src/main/java/dev/nightfall/modules/AutoAnchor.java` | Offen |
| [`AutoBreed`](MODULES/AutoBreed.md) | `src/main/java/dev/nightfall/modules/AutoBreed.java` | Code geprüft; Laufzeittest offen |
| [`AutoCraftPlanner`](MODULES/AutoCraftPlanner.md) | `src/main/java/dev/nightfall/modules/AutoCraftPlanner.java` | Code geprüft; Laufzeittest offen |
| [`AutoFarm`](MODULES/AutoFarm.md) | `src/main/java/dev/nightfall/modules/AutoFarm.java` | Code geprüft; Laufzeittest offen |
| [`AutoFish`](MODULES/AutoFish.md) | `src/main/java/dev/nightfall/modules/AutoFish.java` | Code geprüft; Laufzeittest offen |
| [`AutoGap`](MODULES/AutoGap.md) | `src/main/java/dev/nightfall/modules/AutoGap.java` | Offen |
| [`AutoPvp`](MODULES/AutoPvp.md) | `src/main/java/dev/nightfall/modules/AutoPvp.java` | Teilweise geprüft |
| [`AutoReconnect`](MODULES/AutoReconnect.md) | `src/main/java/dev/nightfall/modules/AutoReconnect.java` | Vollständig geprüft |
| [`AutoRespawn`](MODULES/AutoRespawn.md) | `src/main/java/dev/nightfall/modules/AutoRespawn.java` | Vollständig geprüft |
| [`AutoRtp`](MODULES/AutoRtp.md) | `src/main/java/dev/nightfall/modules/AutoRtp.java` | Vollständig geprüft |
| [`AutoShield`](MODULES/AutoShield.md) | `src/main/java/dev/nightfall/modules/AutoShield.java` | Offen |
| [`AutoSign`](MODULES/AutoSign.md) | `src/main/java/dev/nightfall/modules/AutoSign.java` | Code geprüft; Laufzeittest offen |
| [`AutoSmelter`](MODULES/AutoSmelter.md) | `src/main/java/dev/nightfall/modules/AutoSmelter.java` | Code geprüft; Laufzeittest offen |
| [`AutoText`](MODULES/AutoText.md) | `src/main/java/dev/nightfall/modules/AutoText.java` | Vollständig geprüft |
| [`AutoTotem`](MODULES/AutoTotem.md) | `src/main/java/dev/nightfall/modules/AutoTotem.java` | Offen |
| [`AutoTpa`](MODULES/AutoTpa.md) | `src/main/java/dev/nightfall/modules/AutoTpa.java` | Vollständig geprüft |
| [`BaseFinder`](MODULES/BaseFinder.md) | `src/main/java/dev/nightfall/modules/BaseFinder.java` | Code geprüft; Laufzeittest offen |
| [`BlockESP`](MODULES/BlockESP.md) | `src/main/java/dev/nightfall/modules/BlockESP.java` | Code geprüft; Laufzeittest offen |
| [`BlockNotifier`](MODULES/BlockNotifier.md) | `src/main/java/dev/nightfall/modules/BlockNotifier.java` | Code geprüft; Laufzeittest offen |
| [`BoatFly`](MODULES/BoatFly.md) | `src/main/java/dev/nightfall/modules/BoatFly.java` | Code geprüft; Laufzeittest offen |
| [`ChunkEsp`](MODULES/ChunkEsp.md) | `src/main/java/dev/nightfall/modules/ChunkEsp.java` | Code geprüft; Laufzeittest offen |
| [`CombatStatusHud`](MODULES/CombatStatusHud.md) | `src/main/java/dev/nightfall/modules/CombatStatusHud.java` | Teilweise geprüft |
| [`CooldownHud`](MODULES/CooldownHud.md) | `src/main/java/dev/nightfall/modules/CooldownHud.java` | Vollständig geprüft |
| [`Coordinates`](MODULES/Coordinates.md) | `src/main/java/dev/nightfall/modules/Coordinates.java` | Vollständig geprüft |
| [`CrystalAura`](MODULES/CrystalAura.md) | `src/main/java/dev/nightfall/modules/CrystalAura.java` | Offen |
| [`CrystalTest`](MODULES/CrystalTest.md) | `src/main/java/dev/nightfall/modules/CrystalTest.java` | Offen |
| [`CustomCrosshair`](MODULES/CustomCrosshair.md) | `src/main/java/dev/nightfall/modules/CustomCrosshair.java` | Vollständig geprüft; In-Game-Test offen |
| [`DebugHud`](MODULES/DebugHud.md) | `src/main/java/dev/nightfall/modules/DebugHud.java` | Vollständig geprüft; In-Game-Test offen |
| [`DroppedItemNotifier`](MODULES/DroppedItemNotifier.md) | `src/main/java/dev/nightfall/modules/DroppedItemNotifier.java` | Code geprüft; Laufzeittest offen |
| [`DTap`](MODULES/DTap.md) | `src/main/java/dev/nightfall/modules/DTap.java` | Teilweise geprüft |
| [`ElytraFly`](MODULES/ElytraFly.md) | `src/main/java/dev/nightfall/modules/ElytraFly.java` | Code geprüft; Laufzeittest offen |
| [`EntityEsp`](MODULES/EntityEsp.md) | `src/main/java/dev/nightfall/modules/EntityEsp.java` | Code geprüft; Laufzeittest offen |
| [`FakeBases`](MODULES/FakeBases.md) | `src/main/java/dev/nightfall/modules/FakeBases.java` | Vollständig geprüft |
| [`FakeLag`](MODULES/FakeLag.md) | `src/main/java/dev/nightfall/modules/FakeLag.java` | Teilweise geprüft |
| [`FakeRain`](MODULES/FakeRain.md) | `src/main/java/dev/nightfall/modules/FakeRain.java` | Code erstellt; Build-/In-Game-Test offen |
| [`FakeStats`](MODULES/FakeStats.md) | `src/main/java/dev/nightfall/modules/FakeStats.java` | Code geprüft; Laufzeittest offen |
| [`FavoriteChunk`](MODULES/FavoriteChunk.md) | `src/main/java/dev/nightfall/modules/FavoriteChunk.java` | Code geprüft; Laufzeittest offen |
| [`FirstPersonStyle`](MODULES/FirstPersonStyle.md) | `src/main/java/dev/nightfall/modules/FirstPersonStyle.java` | Code geprüft; Laufzeittest offen |
| [`Fly`](MODULES/Fly.md) | `src/main/java/dev/nightfall/modules/Fly.java` | Code geprüft; Laufzeittest offen |
| [`Freecam`](MODULES/Freecam.md) | `src/main/java/dev/nightfall/modules/FreecamController.java` | Steuerung überarbeitet; Build-/In-Game-Test offen |
| [`FreeLook`](MODULES/FreeLook.md) | `src/main/java/dev/nightfall/modules/FreeLook.java` | Code geprüft; Laufzeittest offen |
| [`FriendManager`](MODULES/FriendManager.md) | `src/main/java/dev/nightfall/modules/FriendManager.java` | Code geprüft; Laufzeittest offen |
| [`GhostSkin`](MODULES/GhostSkin.md) | `src/main/java/dev/nightfall/modules/GhostSkin.java` | Vollständig geprüft; In-Game-Test offen |
| [`GlowESP`](MODULES/GlowESP.md) | `src/main/java/dev/nightfall/modules/GlowESP.java` | Code geprüft; Laufzeittest offen |
| [`GUITheme`](MODULES/GUITheme.md) | `src/main/java/dev/nightfall/modules/GUITheme.java` | Code geprüft; Laufzeittest offen |
| [`Hats`](MODULES/Hats.md) | `src/main/java/dev/nightfall/modules/Hats.java` | Code geprüft; Laufzeittest offen |
| [`HitParticles`](MODULES/HitParticles.md) | `src/main/java/dev/nightfall/modules/HitParticles.java` | Code geprüft; Laufzeittest offen |
| [`InvSee`](MODULES/InvSee.md) | `src/main/java/dev/nightfall/modules/InvSee.java` | Offen |
| [`ItemEsp`](MODULES/ItemEsp.md) | `src/main/java/dev/nightfall/modules/ItemEsp.java` | Code geprüft; Laufzeittest offen |
| [`ItemGlow`](MODULES/ItemGlow.md) | `src/main/java/dev/nightfall/modules/ItemGlow.java` | Vollständig geprüft; In-Game-Test offen |
| [`Jesus`](MODULES/Jesus.md) | `src/main/java/dev/nightfall/modules/Jesus.java` | Code geprüft; Laufzeittest offen |
| [`JumpCircles`](MODULES/JumpCircles.md) | `src/main/java/dev/nightfall/modules/JumpCircles.java` | Code geprüft; Laufzeittest offen |
| [`KillAura`](MODULES/KillAura.md) | `src/main/java/dev/nightfall/modules/KillAura.java` | Offen |
| [`LongJump`](MODULES/LongJump.md) | `src/main/java/dev/nightfall/modules/LongJump.java` | Code geprüft; Laufzeittest offen |
| [`LootDropFinder`](MODULES/LootDropFinder.md) | `src/main/java/dev/nightfall/modules/LootDropFinder.java` | Code geprüft; Laufzeittest offen |
| [`LowHealthWarning`](MODULES/LowHealthWarning.md) | `src/main/java/dev/nightfall/modules/LowHealthWarning.java` | Vollständig geprüft; In-Game-Test offen |
| [`MaceAssist`](MODULES/MaceAssist.md) | `src/main/java/dev/nightfall/modules/MaceAssist.java` | Teilweise geprüft |
| [`MacroManager`](MODULES/MacroManager.md) | `src/main/java/dev/nightfall/modules/MacroManager.java` | Offen |
| [`Minimap`](MODULES/Minimap.md) | `src/main/java/dev/nightfall/modules/Minimap.java` | Code geprüft; Laufzeittest offen |
| [`ModuleList`](MODULES/ModuleList.md) | `src/main/java/dev/nightfall/modules/ModuleList.java` | Code geprüft; Laufzeittest offen |
| [`MovementParticles`](MODULES/MovementParticles.md) | `src/main/java/dev/nightfall/modules/MovementParticles.java` | Code geprüft; Laufzeittest offen |
| [`NoFall`](MODULES/NoFall.md) | `src/main/java/dev/nightfall/modules/NoFall.java` | Code geprüft; Laufzeittest offen |
| [`NotificationsHud`](MODULES/NotificationsHud.md) | `src/main/java/dev/nightfall/modules/NotificationsHud.java` | Vollständig geprüft |
| [`ObiTrapBot`](MODULES/ObiTrapBot.md) | `src/main/java/dev/nightfall/modules/ObiTrapBot.java` | Teilweise geprüft |
| [`OreESP`](MODULES/OreESP.md) | `src/main/java/dev/nightfall/modules/OreESP.java` | Code geprüft; Laufzeittest offen |
| [`ParticleTrail`](MODULES/ParticleTrail.md) | `src/main/java/dev/nightfall/modules/ParticleTrail.java` | Code geprüft; Laufzeittest offen |
| [`PlayerEsp`](MODULES/PlayerEsp.md) | `src/main/java/dev/nightfall/modules/PlayerEsp.java` | Code geprüft; Laufzeittest offen |
| [`SafeWalk`](MODULES/SafeWalk.md) | `src/main/java/dev/nightfall/modules/SafeWalk.java` | Code geprüft; Laufzeittest offen |
| [`ScannerHud`](MODULES/ScannerHud.md) | `src/main/java/dev/nightfall/modules/ScannerHud.java` | Code geprüft; Laufzeittest offen |
| [`SeedCracker`](MODULES/SeedCracker.md) | `src/main/java/dev/nightfall/modules/SeedCracker.java` | Offen |
| [`ShieldBreaker`](MODULES/ShieldBreaker.md) | `src/main/java/dev/nightfall/modules/ShieldBreaker.java` | Offen |
| [`SkyVisuals`](MODULES/SkyVisuals.md) | `src/main/java/dev/nightfall/modules/SkyVisuals.java` | Code geprüft; Laufzeittest offen |
| [`SlowSwing`](MODULES/SlowSwing.md) | `src/main/java/dev/nightfall/modules/SlowSwing.java` | Offen |
| [`SpawnerEsp`](MODULES/SpawnerEsp.md) | `src/main/java/dev/nightfall/modules/SpawnerEsp.java` | Code geprüft; Laufzeittest offen |
| [`SpawnerProtect`](MODULES/SpawnerProtect.md) | `src/main/java/dev/nightfall/modules/SpawnerProtect.java` | Code geprüft; Laufzeittest offen |
| [`Speed`](MODULES/Speed.md) | `src/main/java/dev/nightfall/modules/Speed.java` | Code geprüft; Laufzeittest offen |
| [`SpotifyLyricsHud`](MODULES/SpotifyLyricsHud.md) | `src/main/java/dev/nightfall/modules/SpotifyLyricsHud.java` | Code geprüft; Laufzeittest offen |
| [`Sprint`](MODULES/Sprint.md) | `src/main/java/dev/nightfall/modules/Sprint.java` | Code geprüft; Laufzeittest offen |
| [`StaffWatch`](MODULES/StaffWatch.md) | `src/main/java/dev/nightfall/modules/StaffWatch.java` | HUD überarbeitet; Build-/Laufzeittest offen |
| [`Step`](MODULES/Step.md) | `src/main/java/dev/nightfall/modules/Step.java` | Code geprüft; Laufzeittest offen |
| [`StorageEsp`](MODULES/StorageEsp.md) | `src/main/java/dev/nightfall/modules/StorageEsp.java` | Code geprüft; Laufzeittest offen |
| [`StructureESP`](MODULES/StructureESP.md) | `src/main/java/dev/nightfall/modules/StructureESP.java` | Code geprüft; Laufzeittest offen |
| [`TargetMarker`](MODULES/TargetMarker.md) | `src/main/java/dev/nightfall/modules/TargetMarker.java` | Code geprüft; Laufzeittest offen |
| [`TargetStrafe`](MODULES/TargetStrafe.md) | `src/main/java/dev/nightfall/modules/TargetStrafe.java` | Offen |
| [`TextHuds.BiomeHud`](MODULES/TextHuds_BiomeHud.md) | `src/main/java/dev/nightfall/modules/TextHuds.java` | Vollständig geprüft |
| [`TextHuds.Clock`](MODULES/TextHuds_Clock.md) | `src/main/java/dev/nightfall/modules/TextHuds.java` | Vollständig geprüft |
| [`TextHuds.Direction`](MODULES/TextHuds_Direction.md) | `src/main/java/dev/nightfall/modules/TextHuds.java` | Vollständig geprüft |
| [`TextHuds.Fps`](MODULES/TextHuds_Fps.md) | `src/main/java/dev/nightfall/modules/TextHuds.java` | Vollständig geprüft |
| [`TextHuds.Ping`](MODULES/TextHuds_Ping.md) | `src/main/java/dev/nightfall/modules/TextHuds.java` | Vollständig geprüft |
| [`TrapCrit`](MODULES/TrapCrit.md) | `src/main/java/dev/nightfall/modules/TrapCrit.java` | Offen |
| [`TrapperBot`](MODULES/TrapperBot.md) | `src/main/java/dev/nightfall/modules/TrapperBot.java` | Offen |
| [`TriggerBot`](MODULES/TriggerBot.md) | `src/main/java/dev/nightfall/modules/TriggerBot.java` | Offen |
| [`Watermark`](MODULES/Watermark.md) | `src/main/java/dev/nightfall/modules/Watermark.java` | Vollständig geprüft |
| [`WaterWalk`](MODULES/WaterWalk.md) | `src/main/java/dev/nightfall/modules/WaterWalk.java` | Code geprüft; Laufzeittest offen |
| [`WaypointHud`](MODULES/WaypointHud.md) | `src/main/java/dev/nightfall/modules/WaypointHud.java` | Vollständig geprüft |
| [`Waypoints`](MODULES/Waypoints.md) | `src/main/java/dev/nightfall/modules/Waypoints.java` | Vollständig geprüft |
| [`WeaponAnimations`](MODULES/WeaponAnimations.md) | `src/main/java/dev/nightfall/modules/WeaponAnimations.java` | Code geprüft; Laufzeittest offen |
| [`WorldLyrics`](MODULES/WorldLyrics.md) | `src/main/java/dev/nightfall/modules/WorldLyrics.java` | Code geprüft; Laufzeittest offen |

## Neu inventarisierte Registrierungen (Audit offen)

Diese 18 registrierten Module hatten im bisherigen Detail-Ledger noch keinen Prüfstatus. Für 17 der 18 neu inventarisierten Module wurden statische Modulklassen-Prüfungen in den Modulakten dokumentiert. Das ist keine vollständige Audit- oder In-Game-Freigabe; WebHit blieb wegen seiner Combat-/Raycast-Funktion ausdrücklich außerhalb der Codeprüfung.

| Modul | Modulakte | Status |
|---|---|---|
| LogoutSpots | [LogoutSpots.md](MODULES/LogoutSpots.md) | Audit offen |
| EntityEsp2D | [EntityEsp2D.md](MODULES/EntityEsp2D.md) | Audit offen |
| KillEffect | [KillEffect.md](MODULES/KillEffect.md) | Audit offen |
| PlayerAura | [PlayerAura.md](MODULES/PlayerAura.md) | Audit offen |
| TargetBlockOutline | [TargetBlockOutline.md](MODULES/TargetBlockOutline.md) | Audit offen |
| BlockHighlight | [BlockHighlight.md](MODULES/BlockHighlight.md) | Audit offen |
| FakeRain | [FakeRain.md](MODULES/FakeRain.md) | Inventarisiert; Audit offen |
| SkyRibbons | [SkyRibbons.md](MODULES/SkyRibbons.md) | Audit offen |
| JumpWave | [JumpWave.md](MODULES/JumpWave.md) | Audit offen |
| ChinaHat | [ChinaHat.md](MODULES/ChinaHat.md) | Audit offen |
| FakeName | [FakeName.md](MODULES/FakeName.md) | Audit offen |
| ItemTimer | [ItemTimer.md](MODULES/ItemTimer.md) | Audit offen |
| Favorites | [Favorites.md](MODULES/Favorites.md) | Audit offen |
| Fog | [Fog.md](MODULES/Fog.md) | Audit offen |
| WebHit | [WebHit.md](MODULES/WebHit.md) | Audit offen |
| GlassChams | [GlassChams.md](MODULES/GlassChams.md) | Audit offen |
| AncientDepri | [AncientDepri.md](MODULES/AncientDepri.md) | Audit offen |
| BeaconFinder | [BeaconFinder.md](MODULES/BeaconFinder.md) | Audit offen |

Die historischen Prozentwerte oben beziehen sich weiterhin nur auf die frühere 102-Einträge-Inventur und dürfen nicht auf die aktuelle Gesamtzahl übertragen werden.

## Legende

- **Vollständig geprüft:** Status aus dem vorhandenen Audit-Ledger übernommen, hier nicht neu auditiert.
- **Teilweise geprüft:** begrenzte frühere Prüfung; nicht als abgeschlossen behandeln.
- **Code geprüft; Laufzeittest offen:** Quellcode wurde geprüft; In-Game-/Build-Nachweise fehlen noch.
- **Offen:** inhaltliche Prüfung steht aus.

Die fünf Einträge `TextHuds.Fps`, `TextHuds.Ping`, `TextHuds.Clock`, `TextHuds.Direction` und `TextHuds.BiomeHud` sind eigenständige Registrierungen in einer gemeinsamen Quelldatei `TextHuds.java`.
