# Villager Trades Backport

Backport of Minecraft 1.14+ villager trading and the Villager Trade Rebalance to 1.7.10 on the GT New Horizons stack.

Villager Trades Backport adds villager levels and experience, the modern two-panel trade screen, 1.14+ trade tables for
every profession, workstation-based jobs, restocking, demand-based pricing, and reputation discounts. See
`docs/FEATURES.md` for the full feature list.

## Requirements

- Minecraft 1.7.10, Forge 10.13.4.1614
- lwjgl3ify, UniMixins, GTNHLib, Hodgepodge, Angelica
- Config UI for the in-game settings screen

Optional: VillageNames, Et Futurum Requiem, Not Enough Items, Tinkers' Construct.

## Build

```bash
./gradlew build
```

The jar is written to `build/libs/`. Dependencies are declared in `dependencies.gradle`. Assets are part of the
repository under `src/main/resources/assets/`; the build downloads nothing.

## Credits

Villager Trades Backport by MarryBye. Trade data follows Minecraft 1.14+ and the Villager Trade Rebalance.

## Licence

See `LICENSE`.
