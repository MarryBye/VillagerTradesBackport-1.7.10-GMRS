# Villager Trades Backport features

Backport of Minecraft 1.14+ villager trading and the Villager Trade Rebalance to Minecraft Forge 1.7.10. Trade tables,
prices, stock, experience, gossip, raids and Trade Rebalance librarian tables follow the 1.14+/26.4 reference data.
Where 1.7.10 has no equivalent API or content, the closest 1.7.10 behavior is used and noted below.

## Villager data and synchronization

- Persistent per-villager state is stored in an `IExtendedEntityProperties` implementation: profession, level, XP,
  biome variant, workstation coordinates and dimension, restock counters and gossip.
- The old profession 6 conflict is gone. Vanilla `EntityVillager.profession` stays in the safe vanilla range; the real
  modern profession (including unemployed and nitwit) lives in the villager data.
- Existing worlds migrate legacy `VTB_*` tags and preserve existing vanilla or saved trades and professions.
- Villager data is synchronized to tracking players on `StartTracking`, on profession/level/biome/job site changes and
  on join. Trade screen state is bound strictly to the container window id.
- Operation is safe on a dedicated server: client-only code and icons stay behind `@SideOnly(Side.CLIENT)` and proxy
  hooks; packet and GUI handling is delegated through the proxy.

## Levels and experience

- Five levels: Novice, Apprentice, Journeyman, Expert, Master, with the 1.14+ XP thresholds 0, 10, 70, 150, 250.
- Every trade grants villager XP and unlocks new offers at the 26.4 thresholds. Level up follows 26.4
  `Villager.rewardTradeXp`: existing offer uses are kept, the new tier is appended, the villager receives Regeneration I
  for 200 ticks, and the player receives a single orb with 3-6 XP plus 5 on level up. Player XP is controlled solely by
  `enablePlayerXp`.
- During the 200-tick Regeneration effect after level up the villager stands still, cannot trade and is unavailable;
  when the effect ends it becomes available again with the new tier offers already unlocked.
- Offer generation deduplicates by the full buy/sell pair, so different buy offers that all sell emeralds (for example
  Shepherd dyes and banners) are no longer dropped and every tier unlocks its offers.
- Level badge layers and trade screen badges use the stone, iron, gold, emerald and diamond textures.

## Trade screen

- Two-panel trade screen matching the 26.4 `MerchantScreen` layout and vanilla components: 88x20 offer buttons with the
  26.4 button sprites, clipped scrolling list with scrollbar and mouse wheel support, level title and villager name
  (name tag) next to profession and level.
- The XP bar uses the 26.4 background/current/result sprites; the light green result segment previews the XP of the
  offer currently in the trade input slots.
- Offer rows use the 26.4 discount strikethrough sprite and item count decorations instead of separately scaled price
  text. Locked trades show the 26.4 red cross and a restock hint tooltip.
- One-click trade selection fills the correct adjusted cost from the player inventory on the server, without client-side
  duplication; partial returns always keep the remainder in the merchant slot.
- Shift-clicking an offer fills the payment slots with the largest whole multiple that fits a stack (for example 4 x 15 =
  60 emeralds or 2 x 30 = 60 wool), limited by the remaining trade uses and available items. Shift-clicking the result
  slot performs repeated trades, so 60 wool at 30 wool per emerald yields two emeralds, until the payment, uses or
  player inventory space runs out.
- The configuration screen and workstation container screens use MBUI components. The villager trade screen is the
  deliberate 1.14/26.4 exception and uses vanilla widgets and sprites. Configuration is exposed for every option.

## Professions, workstations and POI

- All eleven modern workstation blocks are available: lectern, grindstone, composter, blast furnace, smoker, barrel,
  stonecutter, cartography table, loom, smithing table and fletching table, plus vanilla brewing stand and cauldron.
- Each own workstation can be disabled in the config, and by default gives way to the same block of Et Futurum Requiem (`disableOwnBlocksWithEtFuturum`).
  The stonecutter, cartography table and loom of that mod have no use of their own; they open the screens of this mod.
  Blocks that mod does not provide (lectern, grindstone) stay available, so no profession loses its workstation.
- Per-profession workstation lists can be overridden with `modid:blockname` or `modid:blockname@meta` entries.
- The workstation registry is built once in postInit into O(1) block/metadata maps; no string or registry lookups happen
  in villager ticks.
- A per-dimension `WorldSavedData` POI index groups workstations by chunk, persists ownership and is maintained by block
  place/break events with a slow incremental chunk scanner for pre-generated villages. Queries never force-load chunks.
  Sections are scanned again every 6000 ticks, so workstations placed by commands or other mods are found as well.
- A villager that cannot reach a workstation skips it for 2400 ticks and tries the next one. Workstations whose owner no
  longer exists are released, and a cured villager only gets its old workstation back when nobody took it over.
- Unemployed adult villagers prioritize claiming a free workstation: the claim AI runs above social, play and wander
  tasks and claims a workstation immediately when already next to it. Fresh 1.7.10 villagers with 0 XP switch to the
  claimed workstation profession and get two unique tier 1 trades; if no workstation is available they keep their
  legacy profession and trades. Nitwits never claim and never trade, and children cannot claim workstations.
- Broken workstations release the POI. A 0 XP villager loses the profession; a villager with XP keeps the profession and
  looks for another matching workstation.
- The lectern reads written and writable books and outputs a comparator signal; the grindstone repairs and disenchants;
  the composter uses the 26.4 open-frame cuboid model with compost level textures and produces bone meal at level 8;
  the blast furnace and smoker smelt ores and food at 2x speed and half the burn time per fuel, with lit states, player-facing fronts and MBUI screens;
  the barrel has 27 slots and opens under solid blocks; the stonecutter uses the 26.4 9px base and animated saw blade
  model and cuts stone recipes; the cartography table copies, scales and locks maps (scaling and locking create a new map); the loom weaves banner patterns; the smithing table upgrades diamond gear to Et Futurum Requiem netherite gear and has no use without that mod; the fletching table is an oriented workstation block.

## Restocking, demand and AI

- Villagers walk next to their claimed workstation during work hours (2000-9000) and restock up to `restocksPerDay`
  times per day, with the 1.14+ 2400-tick interval between restocks. Open trade screens receive the refreshed uses and
  prices without reconnecting. Villagers that fled more than 32 blocks from their workstation walk back.
- A restock updates demand with the 1.14+ formula `max(0, demand + 2 * toolUses - maxTradeUses)` and resets tool uses.
- Demand and per-player special price modifiers are applied to the effective cost of the first buy item, clamped to
  1..64.
- The heavy per-tick block cube scan was removed in favor of AI goals and the POI index.

## Reputation, gossip, curing and Hero rewards

- Gossip supports the five 1.14+ types with their exact weights, maxima, per-day decay and per-transfer decay, and is
  persisted per player UUID.
- Hurting a villager adds minor negative gossip, killing a villager adds major negative gossip to nearby villagers, and
  every trade adds trading gossip.
- Special prices are recalculated for the opening player from reputation and the Hero of the Village effect using the
  1.14+ formula `-floor(reputation * priceMultiplier)` and hero reduction `-max(floor((0.3 + 0.0625 * amplifier) * base), 1)`.
- Zombie villagers keep the villager's profession, XP, offers, custom name and gossip across zombification and curing.
  The curing player receives major positive and minor positive gossip, transferred to nearby villagers as well.
- Nearby villagers occasionally share gossip with the 1.14+ per-transfer decay; gossip decays once per Minecraft day.
- Bad Omen and Hero of the Village potion effects use configurable IDs with automatic free-slot allocation and potion
  array expansion fallback. Both use the 26.4 icons and English/Russian localization in the inventory and HUD overlay.

## Raids and Hero of the Village

- A per-dimension persistent `RaidManager` stores active raids, village center, omen level, waves, raiders, heroes,
  timers and status across restarts.
- Captains always give Bad Omen when a player kills them, other illagers with a chance of `illagerBadOmenChance` (10 %).
  Raiders of a running raid never do. `badOmenSourceEntities` adds further entity names.
- Entering a village with Bad Omen starts a raid or strengthens the one that is already running, and consumes the effect.
- Bad Omen has five levels; every further captain or lucky illager kill raises it by one. The level decides how much of
  a raid comes (`raidWavesByOmenLevel`, not in 26.4): 1, 2, 2, 3, 3 waves on Easy, 1, 2, 3, 4, 5 on Normal and
  2, 3, 5, 6, 7 on Hard for levels I to V, plus the bonus wave at level V. An omen brought into a running raid adds its
  level and the waves that go with it. When the option is off, every raid has all waves of the difficulty and the bonus
  wave from level II on, as in 26.4.
- The full 3, 5 or 7 waves on Easy, Normal or Hard are configurable. Waves consist of pillagers,
  vindicators, evokers, witches and ravagers in the 26.4 numbers, with ravager riders, a captain per wave and enchanted
  weapons for higher omen levels. `raidSizePercent` scales them.
- Any number of raids can run at the same time. A raid freezes while its village is not loaded or nobody is in the
  dimension and continues afterwards. Raiders, witches included, never despawn; those more than 112 blocks away leave the raid.
- After victory everyone who killed a raider gets Hero of the Village with the raid omen level. The raid is lost when no
  villager is left within 64 blocks, and the raiders celebrate.
- As in 26.4, a raid ends without a result after 48000 active ticks or on Peaceful.
- The red raid bar shows the health of the wave, the last raiders, victory or defeat. A horn announces every wave.
- Pillager patrols with a captain appear from the sixth day (`enablePatrols`).
- `enableRaids = false` disables raids and Bad Omen.

## Illagers and their items

- Pillager (crossbow), vindicator (iron axe, breaks doors in raids, "Johnny"), evoker (fangs and vexes, recolours blue
  sheep), vex and ravager (roar, tramples leaves and crops) with 26.4 models, textures, sounds, health and drops. Each
  has a spawn egg in the 1.7.10 style.
- Pillagers, vindicators, evokers and ravagers come in the seven clothing styles of the villagers (`enableRaiderStyles`, not
  in 26.4). PLAINS are those of 26.4; every other style is a kind of its own with its own entity name and spawn egg. Two
  textures per kind are chosen by chance and saved. Vexes have no styles. Health, damage and drops are the same for all.

  | Style | Everything that hurts (bolts, axes, fangs, horns and roar) also |
  | --- | --- |
  | Desert | sets on fire for 4 s, bolts burn; these raiders only catch fire in lava |
  | Snow | gives Slowness II for 4 s |
  | Swamp | gives Poison I for 4 s; these raiders cannot be poisoned |
  | Jungle | gives Weakness I for 6 s |
  | Savanna | gives raiders within 8 blocks Speed I for 5 s |
  | Taiga | pushes the target farther away |

- Patrols, outposts and mansions use the style of their biome, where rivers and beaches count as the land beside them;
  biomes of other mods are matched by name and `BiomeDictionary`. A raid is dressed like most villagers of its village.
- `java tools/RaiderTextures.java` redraws these textures.
- Crossbow with charging, Quick Charge and Multishot; enchantment IDs are configurable or allocated automatically.
- Totem of Undying from evokers: saves from death with the 26.4 effects, animation, particles and sound. It works in the
  hand, in the off hand of Backhand and, with `totemFromInventory`, anywhere in the inventory.
- Crossbow, totem and banners of Et Futurum Requiem replace ours when that mod registers them. Its totem gets the
  animation it lacks.

## Banners

- Sixteen banners with crafting, copying, standing and wall placement, and washing in a cauldron. The loom weaves up to
  six layers; creeper, skull, flower, thing, globe, masoned and bordure patterns need their pattern item.
- The ominous banner is worn and dropped by captains and hangs at outposts.
- The item format is the one of Et Futurum Requiem (`BlockEntityTag`), which Combat Backport shields read as well.

## Bell

- Placed on the ground, below a ceiling, on a wall or between two walls. It rings when a player hits the bell itself,
  when an arrow hits it and with a redstone signal.
- When raiders are within 32 blocks the bell resonates, and two seconds later every raider within 48 blocks gets an
  outline that is visible through walls for three seconds.
- As in 26.4 it has no recipe: armorers, toolsmiths and weaponsmiths sell it for 36 emeralds.
- Et Futurum Requiem has no bell so far. If it adds one, `disableOwnBlocksWithEtFuturum` or `enableBell = false` lets
  the villagers sell that one instead.

## Villages

- Villages in plains, deserts, savannas, taigas and snowy plains are built from the 26.4 templates and pools with the
  26.4 jigsaw placement: town centers with a bell, streets that follow the ground, houses with workstations, farms,
  lamps, decorations, chest loot, abandoned zombie villages, villagers, cats, livestock and an iron golem. Biomes of
  other mods get the style of their villagers; jungles and swamps use the plains style.
- Villagers of a new village are unemployed and take the workstations of the houses. Without
  `enableWorkstationClaiming` they get a random profession instead.
- They replace the 1.7.10 villages at the same places and distances, in new chunks only, also in superflat worlds.
  `enableModernVillages = false` keeps the 1.7.10 ones.
- `enableLegacyBuildings` also builds the houses that other mods add with the villager registry of Forge. They stand at a
  street like every other house and appear about as often as they would in a 1.7.10 village.

## Building blocks of newer versions

- The blocks that the 26.4 villages are made of and 1.7.10 lacks are part of the mod, with their 26.4 textures, models,
  hardness, drops and recipes, and can be used for building:
  - doors, fences, fence gates, trapdoors, buttons, pressure plates and signs of spruce, birch, jungle, acacia and dark
    oak;
  - stripped logs and wood of all six woods, and wood with bark on all sides. An axe strips logs;
  - beds in 15 colors besides the red one, which can be dyed, and 16 kinds of glazed terracotta;
  - granite, diorite, andesite and their polished forms, smooth stone, smooth sandstone, and the slabs, stairs and walls
    of these, of sandstone and of mossy cobblestone. The stonecutter cuts them as well;
  - dirt paths, made with a shovel, blue ice, lanterns, campfires that cook four pieces of food, and sea pickles;
  - beetroots with seeds and soup, and sweet berry bushes.
- Villagers open and close the new doors and walk around the new fences.
- Every one of them gives way to the same block of Et Futurum Requiem unless `disableOwnBlocksWithEtFuturum` is off.
- `enableModernBlocks = false` leaves them all out. Villages then use similar blocks of 1.7.10: the red bed, torches for
  lanterns and campfires, gravel for paths, normal logs and oak doors.

## Villages under raid

- While a raid is on its way villagers gather at the bell and ring it. During the raid they run into the houses and
  stay there, walking around inside. They can still be hurt. After a victory they celebrate outside with fireworks.
- Ringing a bell sends the villagers within 32 blocks into the houses for a short time.
- Raids of other mods can use the same behaviour through the API. Only one raid runs in a village at a time: Bad Omen
  is kept and does not start an illager raid while another mod attacks.

## Other mods

- `docs/API.md` describes how other mods add professions, trades and buildings, start raids and change reputation.
- Villagers that a mod registered with Forge become part of the modern system without any support from that mod. Each
  villager number is a profession of its own that keeps its skin. Its five levels are filled from the trade handlers of
  the mod, with stock, experience, demand and restocking. They need no workstation and restock where they are.
- Trade handlers for the five vanilla villager numbers add their offers to the farmer, librarian, cleric, weaponsmith
  and butcher.

## Woodland mansions and pillager outposts

- Woodland mansions generate in roofed forests with the 26.4 layout and templates: three floors, secret rooms, chests,
  vindicators and evokers.
- Pillager outposts generate in deserts, plains, savannas, taigas, snowy plains and mountains away from villages, with
  a tower, tents, targets, log piles and cages with iron golems. Only pillagers spawn there as monsters, also by day,
  and no more once `outpostPillagerLimit` (10) of them are around. A missing guard comes back even while
  the mob cap is full: every ten seconds one, at least 24 blocks away from players. They leave a caged golem alone
  until it gets out.
- Both can be disabled, and `mansionSpacing` and `outpostSpacing` set the distance. They appear in new chunks only and
  not in superflat worlds. A structure at the border of an explored area can be cut off there.

## Biome skins and Trade Rebalance

- Managed villagers render in layers from the 26.4 entity villager textures: base body, seven biome
  outfits, profession outfits with hats and five level badges. Children use the adult model and textures at half size,
  as in 1.21.1 and earlier. 1.7.10 biomes map to the 26.4 types,
  including snowy taiga to snow, mesa/badlands to desert and extreme hills/windswept to taiga. Non-customizable modded
  villagers (Tinkers' Construct, Thaumcraft, Neorism converted villagers, etc.) delegate to the previous renderer or
  vanilla `VillagerRegistry` skins.
- `enableModernVillagerSkins` switches the built-in renderer.
- Normal librarian enchanted books use the authentic 1.14+/26.4 formula `2 + rand(5 + 10 * level) + 3 * level`, doubled
  for treasure enchantments, with enchantment levels between min and max. Every registered enchantment can be offered:
  all 1.7.10 vanilla enchantments, Et Futurum Requiem enchantments (Mending, Frost Walker, Swift Sneak) and enchantments
  added by any other installed mod.
- Optional `enableTradeRebalance` splits librarian books by the seven 26.4 biome tables at levels 1-3 and adds the biome
  Master treasure book (desert Efficiency III, jungle Unbreaking II, plains Protection III, savanna Sharpness III, taiga
  Fortune II, snow Silk Touch, swamp Mending; missing 1.7.10 enchantments map to the closest vanilla equivalent while
  keeping the 26.4 cost structure).

## Integration and 1.7.10 adaptations

| Mod | Integration |
| --- | --- |
| MBUI | configuration screen, workstation screens, raid bar and overlay text |
| UniMixins | mixins for villager/player/zombie/map/recipe/client-network and potion icon hooks; no `@Overwrite` |
| Combat Backport | the armorer sells its shield; an iron chestplate without that mod |
| Et Futurum Requiem | actual EFR items in matching trades (mutton, rabbit, beetroot, sweet berries, suspicious stew, lantern, banners, tipped arrow NBT, stone metadata 1..6, workstation blocks and analog detection); absent EFR items use documented vanilla fallbacks |
| Tinkers' Construct, Thaumcraft and others with Forge villagers | their villagers get levels, experience and restocking and keep their trades and skins; their village houses are built in the modern villages |
| Neorism | converted vampire villagers are excluded from management and keep their unique trades and faction-gated interaction; hunter villages use normal villagers with Neorism's faction restrictions; Neorism items also appear in matching profession trades when installed; hunters get 15% off emerald prices in villages held by their faction |
| Oceans And Caves | optional dried kelp block trade when present |

Notable 1.7.10 adaptations: villager biome types are derived from vanilla biome names/temperature; Trade Rebalance missing
enchantments use vanilla 1.7.10 equivalents while preserving costs; the smithing table uses the template-free 1.16-1.19 netherite upgrade; the cartography map lock flag stops map updates via
a mixin; the writable book trade asks for one book instead of two
because books do not stack; prices never exceed one stack of the requested item. Trades match item variants (metadata),
ignore wear, and compare NBT only when the trade asks for it.

Illager content differs from 26.4 where 1.7.10 has no counterpart:

- Crossbows shoot arrows only; firework rockets as ammunition and Piercing are left out. Illusioners are left out.
- Flow, Guster and Snout patterns are left out, and so are allays in cages and mansions.
- Villages are the door villages of 1.7.10 plus claimed workstations, because there are no beds as points of interest.
- The ground is leveled below village houses, with a slope of up to five blocks around them, because 1.7.10 cannot bend
  the terrain while it generates it. Therefore houses and streets never cross above each other.
- Villages keep the 1.7.10 distances. Camels and armor stands are left out; cats are the three tame ocelot skins.
- Building blocks: nothing can be waterlogged, and sea pickles neither grow nor glow. Campfires cook the food recipes of
  furnaces, use the fire sound and smoke of 1.7.10 and give no signal smoke above hay. A lantern is made of an iron ingot
  and a torch, or of eight nuggets when another mod adds iron nuggets. Smooth stone and smooth sandstone use textures of
  1.7.10. Tools that strip logs or make paths use the step sound of the block.
- Outposts are about four times as frequent as in 26.4 (`outpostSpacing` 16 instead of 32 chunks): one per area of
  roughly 1000 x 1000 blocks on land.
- The number of pillagers at an outpost is limited, because monsters of 1.7.10 spawn faster than those of 26.4.
- The bell does not answer thrown items or explosions; the outline is always white.
- The ground around an outpost is not smoothed; gaps below its buildings are filled with cobblestone.
- Cartographers do not sell the woodland explorer map; the Master trade of 26.4 with the globe pattern is present.
- Chest loot that does not exist in 1.7.10 is skipped.
