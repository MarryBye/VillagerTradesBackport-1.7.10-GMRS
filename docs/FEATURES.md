# Villager Trades Backport features

Backport of Minecraft 1.14+ villager trading and the Villager Trade Rebalance to 1.7.10. Trade tables, prices, stock,
and experience follow the vanilla 1.14+ data.

## Levels and experience

- Five levels: Novice, Apprentice, Journeyman, Expert, Master.
- Experience bar in the trade screen showing progress to the next level.
- Every trade grants experience to the villager. A new level unlocks new, more valuable offers.
- Offers are distributed across the level progression exactly as in 1.14+, with deduplication: no repeated equipment,
  resources, saddles, or enchantments within a villager.
- Items and enchantments from other mods are supported (Thaumcraft, Et Futurum Requiem, VillageNames), and villagers
  from other mods keep their original trades.
- Level badges (stone, iron, gold, emerald, diamond) on the villager and in the interface.

## Restocking and demand

- Exhausted trades restock up to twice per in-game day while the villager has access to a workstation.
- Dynamic pricing: buying a good in bulk raises its price temporarily and the price returns to base over time.
- Reputation discounts: village popularity, saving a villager, curing a zombie villager, and the Hero of the Village
  effect.

## Trade screen

- Two-panel layout: a scrolling list of all known offers on the left and one-click trading on the right.
- Costs show discounts with the base price struck through and the current price next to it.
- Mouse-wheel scrolling through the offer list with hardware support from lwjgl3ify.

## Professions and workstations

- Professions are bound to workstation blocks: blast furnace, smoker, cartography table, brewing stand, composter,
  barrel, fletching table, cauldron, lectern, stonecutter, loom, smithing table, and grindstone.
- An unemployed villager takes a profession when it reaches a workstation while still at 0 XP.
- The profession is fixed after the first trade (XP above 0).
- Modern trade tables cover all 13 professions and the nitwit, with authentic prices and stock sizes (12, 16, 3), and
  exactly two random unique offers per level.
- Et Futurum Requiem items and workstation blocks are used when present, with vanilla fallbacks.
- Villagers from other mods (Tinkers' Construct, Thaumcraft, and others) are isolated and keep their own trades.

## Biome trades and trade rebalance

- Biome variants for villagers: savanna, desert, swamp, taiga, jungle, plains, and snow.
- Optional Trade Rebalance: enchanted books split by biome for librarians and rebalanced exchange tables.

## Integration

| Mod | Integration |
| --- | --- |
| UniMixins | mixins into `EntityVillager`, `MerchantRecipeList`, and the merchant GUI |
| GTNHLib | utility, event, and serialization helpers |
| lwjgl3ify | raw mouse input and smooth scrolling |
| VillageNames | village generation, villager names, custom professions, biome outfits |
| Et Futurum Requiem | modern items and workstation blocks in trade tables, with fallbacks |
| Angelica | render pipeline for the trade screen |
| Hodgepodge | platform fixes and entity/inventory optimizations |
| Not Enough Items | NEI overlay in the trade screen |
| Tinkers' Construct | compatibility with TiC villagers and trades |

## Roadmap

- [x] Modern two-panel trade screen.
- [x] Villager levels and experience.
- [x] Vanilla 1.14+ trade tables for all professions.
- [x] Workstations and job sites.
- [x] Restocking.
- [ ] Biome outfits and Trade Rebalance: biome-specific villager textures and an optional biome-exclusive trade balance
  for librarians and enchantments.
