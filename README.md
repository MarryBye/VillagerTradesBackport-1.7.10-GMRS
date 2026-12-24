# Villager Trades Backport

Backport of Minecraft 1.14+ villager trading and the Villager Trade Rebalance to 1.7.10 on the GT New Horizons stack.

Villager Trades Backport adds persistent villager levels and experience, the modern two-panel trade screen, 1.14+ trade
tables for every profession, all eleven modern workstation blocks with a cached POI index and villager AI,
workstation-based restocking and demand pricing, gossip reputation and zombie villager curing, Bad Omen and Hero of the
Village effects, full 1.14 raids with pillagers, vindicators, evokers, vexes, witches and ravagers dressed for the climate, patrols,
the villages of modern plains, deserts, savannas, taigas and snowy plains with the building blocks they are made of, woodland mansions and pillager outposts, crossbows, the Totem of Undying, banners with a working loom, a bell that shows raiders through walls, layered biome/profession/level villager skins, and an optional
Trade Rebalance librarian mode. See `docs/FEATURES.md` for the full feature list and 1.7.10 adaptations, and `docs/API.md` for
adding professions, buildings and raids from other mods.

## Requirements

Villager Trades Backport runs on Minecraft 1.7.10 with Forge 10.13.4.1614. The dependencies below are mandatory: the
mod does not work without them.

| Dependency | Minimum version | Manual download |
| --- | --- | --- |
| Minecraft Forge | 10.13.4.1614 | [Forge 1.7.10 downloads](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.7.10.html) |
| UniMixins | 0.3.2 | [GitHub releases](https://github.com/LegacyModdingMC/UniMixins/releases) |
| MBUI | 2.1.0 | [GitHub releases](https://github.com/MarryBye/MBUI-1.7.10-GMRS/releases) |

UniMixins provides Mixin support. MBUI provides the in-game configuration screen and the shared UI components used by
the workstation and overlay screens; download the release jar from its releases page. The villager trade screen
deliberately follows the 26.4 `MerchantScreen` with vanilla widgets and copied 26.4 sprites.

Optional: Et Futurum Requiem, Tinkers' Construct, Backhand,
[Neorism](https://github.com/MarryBye/Neorism-1.7.10-GMRS/releases),
[Combat Backport](https://github.com/MarryBye/CombatBackport-1.7.10-GMRS/releases).

## Installation

### From a release

1. Download `VillagerTradesBackport-<version>-1.7.10-GMRS.jar` from
   [Releases](https://github.com/MarryBye/VillagerTradesBackport-1.7.10-GMRS/releases). The plain jar is the playable
   one; the `-dev` and `-sources` jars are not.
2. Put it in the `mods/` folder of the instance.
3. Add every dependency from the table above to the same `mods/` folder.
4. Start the game with Forge 1.7.10.

### From source

1. Install JDK 25. The build pins it in `.java-version` and `gradle/gradle-daemon-jvm.properties`.
2. Build the mod:

   ```bash
   ./gradlew build
   ```

3. The playable jar is written to `build/libs/` as `VillagerTradesBackport-<version>-1.7.10-GMRS.jar`. Gradle resolves
   the dependencies from `dependencies.gradle`; assets are part of the repository, so the build downloads nothing
   else. Do not place dependency jars in `libs/`.
4. `./gradlew runClient` starts a development client with the dependencies already on the classpath.

## Credits

Villager Trades Backport by MarryBye. Trade data, villager appearance layers and trade rebalance tables follow
Minecraft 1.14+ and the Villager Trade Rebalance.

## Licence

See `LICENSE`.
