# Villager Trades Backport

Backport of Minecraft 1.14+ villager trading and the Villager Trade Rebalance to 1.7.10 on the GT New Horizons stack.

Villager Trades Backport adds villager levels and experience, the modern two-panel trade screen, 1.14+ trade tables for
every profession, workstation-based jobs, restocking, demand-based pricing, and reputation discounts. See
`docs/FEATURES.md` for the full feature list.

## Requirements

Villager Trades Backport runs on Minecraft 1.7.10 with Forge 10.13.4.1614 and the GT New Horizons runtime stack. Every
entry below is mandatory: the mod does not work without it.

| Dependency | Minimum version | Manual download |
| --- | --- | --- |
| Minecraft Forge | 10.13.4.1614 | [Forge 1.7.10 downloads](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.7.10.html) |
| lwjgl3ify | 3.1.1 | [Modrinth](https://modrinth.com/mod/lwjgl3ify) |
| UniMixins | 0.3.2-all | [Modrinth](https://modrinth.com/mod/unimixins) |
| GTNHLib | 0.12.17 | [Modrinth](https://modrinth.com/mod/gtnhlib) |
| Hodgepodge | 2.8.23 | [Modrinth](https://modrinth.com/mod/hodgepodge) |
| Angelica | 2.2.52 | [Modrinth](https://modrinth.com/mod/angelica) |
| Config UI | 1.3.0 | [GitHub releases](https://github.com/MarryBye/ConfigUI-1.7.10-GMRS/releases) |

lwjgl3ify provides the Java 25 runtime and UniMixins provides Mixin; neither can be skipped. Config UI is our own
library, so download the release jar rather than adding it as a Gradle dependency.

Optional: VillageNames, Et Futurum Requiem, Not Enough Items, Tinkers' Construct.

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

Villager Trades Backport by MarryBye. Trade data follows Minecraft 1.14+ and the Villager Trade Rebalance.

## Licence

See `LICENSE`.
