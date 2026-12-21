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
  (name tag or Village Names) next to profession and level.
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
- Each own block can be disabled in the config, or disabled automatically when Et Futurum Requiem provides an analog.
- Per-profession workstation lists can be overridden with `modid:blockname` or `modid:blockname@meta` entries.
- The workstation registry is built once in postInit into O(1) block/metadata maps; no string or registry lookups happen
  in villager ticks.
- A per-dimension `WorldSavedData` POI index groups workstations by chunk, persists ownership and is maintained by block
  place/break events with a slow incremental chunk scanner for pre-generated villages. Queries never force-load chunks.
- Unemployed adult villagers prioritize claiming a free workstation: the claim AI runs above social, play and wander
  tasks and claims a workstation immediately when already next to it. Fresh 1.7.10 villagers with 0 XP switch to the
  claimed workstation profession and get two unique tier 1 trades; if no workstation is available they keep their
  legacy profession and trades. Nitwits never claim and never trade, and children cannot claim workstations.
- Broken workstations release the POI. A 0 XP villager loses the profession; a villager with XP keeps the profession and
  looks for another matching workstation.
- The lectern reads written and writable books and outputs a comparator signal; the grindstone repairs and disenchants;
  the composter uses the 26.4 open-frame cuboid model with compost level textures and produces bone meal at level 8;
  the blast furnace and smoker smelt ores and food at 2x speed with lit states, player-facing fronts and MBUI screens;
  the barrel has 27 slots and opens under solid blocks; the stonecutter uses the 26.4 9px base and animated saw blade
  model and cuts stone recipes; the cartography table copies, scales and locks maps; the loom recolors wool and
  banners; the smithing table repairs and combines damaged gear; the fletching table is an oriented workstation block.

## Restocking, demand and AI

- Villagers walk next to their claimed workstation during work hours (2000-9000) and restock up to `restocksPerDay`
  times per day, with the 1.14+ 2400-tick interval between restocks. Open trade screens receive the refreshed uses and
  prices without reconnecting.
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
- Killing configured entity registry names grants Bad Omen; entering a village with Bad Omen starts or extends a raid and
  consumes the effect.
- Wave counts derive from difficulty and omen level (3, 5 or 7 base, bonus wave for higher omen, clamped to the
  configurable 3..7 range). Enemies come from a configurable registry-name pool with equipped vanilla fallbacks,
  captain naming and potion buffs.
- Victory after all waves awards Hero of the Village with the raid omen level and plays celebration sounds; defeat occurs
  when all villagers in the raid radius are gone.
- The client raid bar overlay uses MBUI components and shows remaining raiders, wave preparation, victory or defeat.
- `enableRaids = false` disables the whole mechanic.

## Biome skins and Trade Rebalance

- Managed villagers render in layers from the 26.4 entity villager textures: adult and baby base bodies, seven biome
  outfits plus baby biome outfits, profession outfits and five level badges. 1.7.10 biomes map to the 26.4 types,
  including snowy taiga to snow, mesa/badlands to desert and extreme hills/windswept to taiga. Non-customizable modded
  villagers (Tinkers' Construct, Thaumcraft, Neorism converted villagers, etc.) delegate to the previous renderer or
  vanilla `VillagerRegistry` skins.
- `enableModernVillagerSkins` switches the built-in renderer; `delegateSkinsToVillageNames` lets Village Names render
  managed villagers instead when installed.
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
| Village Names | soft bridge using its API and late mixins; villages spawn normal villagers, names and custom professions are preserved, no config mutation, and our villager renderer takes precedence unless `delegateSkinsToVillageNames` is enabled |
| Et Futurum Requiem | actual EFR items in matching trades (mutton, rabbit, beetroot, sweet berries, suspicious stew, lantern, banners, tipped arrow NBT, stone metadata 1..6, workstation blocks and analog detection); absent EFR items use documented vanilla fallbacks |
| Tinkers' Construct | custom villagers keep their own trades and renderer |
| Neorism | converted vampire villagers are excluded from management and keep their unique trades and faction-gated interaction; hunter villages use normal villagers with Neorism's faction restrictions; Neorism items also appear in matching profession trades when installed |
| Aqua Acrobatics | optional dried kelp block trade when present |

Notable 1.7.10 adaptations: villager biome types are derived from vanilla biome names/temperature; raid enemies use a
configurable pool with equipped vanilla fallbacks because illagers do not exist in 1.7.10; Trade Rebalance missing
enchantments use vanilla 1.7.10 equivalents while preserving costs; the loom provides a basic recoloring interface and
the smithing table combines/repairs damaged gear; the cartography map lock flag stops map updates via a mixin.
