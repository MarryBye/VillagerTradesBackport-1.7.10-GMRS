# API

The package `com.marrybye.villagertradesbackport.api` is for other mods; everything else can change without notice.
Compile against the `-dev` jar and guard every use with `Loader.isModLoaded("villagertradesbackport")` and
`ModAPIManager.INSTANCE.hasAPI("VillagerTradesBackport|API")`, in a class of its own, so that your mod still loads without
this one or with a version from before the API. Declare `after:villagertradesbackport` in `@Mod`.

| When | What |
| --- | --- |
| `init` | register professions and buildings, `VillageApi.excludeVillagers` (on both sides) |
| running server | everything else in `VillageApi` |

## Raids

```java
// Once a second while your raid runs. False: another raid is running here or was refused.
boolean running = VillageApi.raid(world, "mymod", x, y, z, 64, true);
// When it is over; true lets the villagers celebrate.
VillageApi.endRaid(world, "mymod", x, y, z, true);
```

- The village is under raid: villagers hide in the houses. They stay vulnerable, and the attackers and the outcome are
  yours. With `active = false` the attackers are still on their way and the villagers gather at the bell.
- A raid that is not refreshed for `VillageRaid.TIMEOUT_TICKS` (200) ends by itself. It is not saved; refresh it again
  after loading.
- `VillageApi.isUnderRaid` and `getRaid` also know the illager raids, whose source is `VillageRaid.ILLAGERS`.
- `VillageRaidEvent.Start` can be canceled, `VillageRaidEvent.End` tells the outcome. Both are on the Forge event bus.
- `startIllagerRaid` starts a raid as Bad Omen does, `alarmVillagers` lets villagers hide for a short time.

## Reputation and prices

```java
VillageApi.addReputation(world, x, y, z, 32, player.getUniqueID(), GossipType.MINOR_POSITIVE, 25);
int reputation = VillageApi.getReputation(villager, player.getUniqueID());
```

Gossip has the limits and the decay of 26.4. For discounts of another kind handle `VillagerPriceEvent` and call
`addToPrice`; the event is fired whenever the prices for a customer are calculated.

## Professions

```java
VillagerProfession.builder("mymod:beekeeper")
    .title("Beekeeper")
    .texture(new ResourceLocation("mymod", "textures/entity/villager/beekeeper.png"))
    .workstations("mymod:beehive")
    .trade(1, TradeOffers.fixed(new ItemStack(Items.emerald), null, new ItemStack(MyItems.honey, 3), 12, 1, 0.05F))
    .trade(2, (villager, biome, level, random) -> createHoneyOffer(random))
    .register();
```

Unemployed villagers take the profession at its workstation. Every level unlocks up to two offers of its pool. A villager
number of the Forge registry can be tied to the profession with `legacyId`; mods that only use that registry need nothing
at all, see "Other mods" in `FEATURES.md`.

The name is translated with the key `entity.Villager.mymod.beekeeper` (id in lower case, a dot for the colon), with `title` as
the fallback.

## Buildings

```java
VillageBuilding.builder(new ResourceLocation("mymod", "village/apiary"))
    .styles(VillageStyle.PLAINS, VillageStyle.TAIGA)
    .weight(2)
    .limit(1)
    .register();
```

The shape is a structure file of modern Minecraft at `assets/mymod/structures/village/apiary.nbt`, saved with a structure
block:

- One jigsaw block at the entrance faces the street; its name is `minecraft:building_entrance`. Its lowest layer replaces
  the ground.
- Further jigsaw blocks place villagers and animals from the pools of the village, for example
  `minecraft:village/plains/villagers` with the target `minecraft:bottom`.
- Vanilla blocks are translated to 1.7.10. For blocks of mods write `mymod:name` with the block state property `meta` into
  the file.
