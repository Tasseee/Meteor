# Branch-Abgleich – 2026-12-29

## Geprüfte Stände

| Branch | Commit | MC | Mod-Version |
|---|---|---|---|
| `main` | `2ea57db76db7ee161fe5aefeb22e12cd0241f38a` | 1.21.11 | 0.5.21 |
| `feature/nightfall-module-overhaul-final-20261219` | `bca050b8733853ba68f903afad1e290c4c2f2f8b` | 1.21.11 | 0.5.18-editable |

Merge-Base: `3089bd9699454be38d32186feec6d28c2cb3dc0b`.

Der Feature-Branch enthält **408 Commits, die nicht in main sind**. `main` enthält umgekehrt **40 Commits, die dem Feature-Branch fehlen**. GitHub meldet `diverged`; es gibt keinen einfachen Fast-Forward.

## Modulregistrierungen

| Vergleich | Anzahl |
|---|---:|
| main | 120 |
| Feature-Branch | 88 |
| Gemeinsam | 79 |
| Nur main | 41 |
| Nur Feature-Branch | 9 |

### Nur in main (41)

TrapCrit, KillAura, DTap, TrapperBot, TargetStrafe, CrystalTest, AutoGap, Sprint, Step, SafeWalk, Jesus, WaterWalk, DroppedItemNotifier, LootDropFinder, BlockNotifier, TargetMarker, TargetBlockOutline, BlockHighlight, FakeRain, SkyRibbons, JumpWave, Hats, WeaponAnimations, FakeLag, FakeName, GlowESP, ItemTimer, Favorites, WebHit, GlassChams, BeaconFinder, FavoriteChunk, AdvancedWorldOverlay, AutoFarm, AutoBreed, AutoSmelter, AutoCraftPlanner, AutoSign, AutoRespawn, AutoFish, FakeStats.

### Nur im Feature-Branch (9)

SafeMode, Hitbox, Privat, DropGlow, HugosmpStorageEsp, Trail, LightEsp, AutoClicker, AutoPvpSmpFighter.

## Zusätzliche Integrationsrisiken

- Versionsdrift: main `0.5.21`, Feature `0.5.18-editable`; das Feature-README nennt `0.5.18`.
- Feature-CI verwendet noch Actions v4 und nur `gradle build --no-daemon`; die neueren Versions-/Mixin-Prüfungen fehlen dort.
- `ModuleManager.java` hat im Compare 59 Ergänzungen und 125 Entfernungen.
- Große Änderungen betreffen unter anderem `BaseFinder`, `AutoAnchor`, `AutoPvp`, `ObiTrapBot`, `SpawnerProtect`, Renderpfade und Mixin-Registrierungen.
- Der Feature-Branch entfernt unter anderem `FakeStats.java`, `GlowESP.java` und `Hats.java`, bringt aber neue Renderer, Mixins und Module mit.
- Es gibt außerdem `main/java/dev/nightfall/modules/MaceAssist.java` außerhalb des üblichen `src/main/java`-Quellpfads.

## Sichere Integrationsstrategie

1. `main` bleibt vorerst die kanonische Basis.
2. Feature-Änderungen einzeln nach Commit/Thema gruppieren.
3. Isolierte GUI-, Render- und Stabilitätsänderungen separat bewerten.
4. Mixin-, Kernklassen- und Moduländerungen einzeln portieren und jeweils bauen.
5. Keine pauschale Zusammenführung des Gesamtbranches.
6. Kampfautomatisierung und Anti-Cheat-Umgehungen nicht optimieren oder übernehmen.

**Ergebnis:** Branch-Unterschiede sind inventarisiert, aber noch nicht aufgelöst. Ein Merge des gesamten Feature-Branches wäre derzeit nicht sicher begründbar.
