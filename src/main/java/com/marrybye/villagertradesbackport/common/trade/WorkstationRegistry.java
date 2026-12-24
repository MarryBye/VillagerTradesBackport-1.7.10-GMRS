package com.marrybye.villagertradesbackport.common.trade;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;

import com.marrybye.villagertradesbackport.Config;
import com.marrybye.villagertradesbackport.VillagerTradesBackport;
import com.marrybye.villagertradesbackport.api.VillagerProfession;
import com.marrybye.villagertradesbackport.common.block.ModBlocks;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * O(1) lookup table from block + metadata to villager profession, rebuilt once in postInit (and on demand when the
 * config changes). No GameRegistry string lookups happen in villager ticks.
 */
public final class WorkstationRegistry {

    private static final Map<Block, Map<Integer, VillagerProfession>> EXACT_META = new HashMap<Block, Map<Integer, VillagerProfession>>();
    private static final Map<Block, VillagerProfession> WILDCARD_META = new HashMap<Block, VillagerProfession>();
    private static final Set<VillagerProfession> WITH_WORKSTATION = new HashSet<VillagerProfession>();
    private static final boolean ET_FUTURUM_LOADED = Loader.isModLoaded("etfuturum");

    private static int revision;

    private WorkstationRegistry() {}

    /** Changes on every rebuild so the POI index knows that its scan results are outdated. */
    public static int getRevision() {
        return revision;
    }

    public static void rebuild() {
        EXACT_META.clear();
        WILDCARD_META.clear();
        WITH_WORKSTATION.clear();
        ++revision;
        int registered = 0;
        for (VillagerProfession profession : VillagerProfession.values()) {
            if (!profession.isRealProfession()) {
                continue;
            }
            String[] entries = Config.workstationOverrides.get(profession);
            if (entries == null) {
                entries = profession.getDefaultWorkstations();
            }
            for (String rawEntry : entries) {
                if (rawEntry == null) {
                    continue;
                }
                String entry = rawEntry.trim();
                if (entry.isEmpty() || entry.startsWith("#")) {
                    continue;
                }
                if (registerEntry(entry, profession)) {
                    registered++;
                    WITH_WORKSTATION.add(profession);
                }
            }
        }
        VillagerTradesBackport.debug("Workstation registry rebuilt with {} entries", registered);
    }

    private static boolean registerEntry(String entry, VillagerProfession profession) {
        String blockPart = entry;
        Integer meta = null;
        int at = entry.indexOf('@');
        if (at >= 0) {
            blockPart = entry.substring(0, at);
            String metaPart = entry.substring(at + 1)
                .trim();
            if (!metaPart.isEmpty() && !"*".equals(metaPart)) {
                try {
                    meta = Integer.valueOf(metaPart);
                } catch (NumberFormatException e) {
                    VillagerTradesBackport.debug("Ignoring workstation entry with invalid metadata: {}", entry);
                    return false;
                }
            }
        }
        int colon = blockPart.indexOf(':');
        if (colon <= 0 || colon >= blockPart.length() - 1) {
            VillagerTradesBackport.debug("Ignoring workstation entry without modid:blockname: {}", entry);
            return false;
        }
        String modId = blockPart.substring(0, colon);
        String name = blockPart.substring(colon + 1);
        Block block = resolveBlock(modId, name);
        if (block == null) {
            VillagerTradesBackport.debug("Workstation block {} is not registered, skipping", entry);
            return false;
        }
        boolean ownBlock = ModBlocks.isOwnBlock(block);
        if (ownBlock) {
            if (!ModBlocks.isOwnBlockEnabled(block)) {
                return false;
            }
            if (Config.disableOwnBlocksWithEtFuturum && ET_FUTURUM_LOADED && ModBlocks.hasEtFuturumAnalog(block)) {
                return false;
            }
        }
        if (meta == null) {
            if (!WILDCARD_META.containsKey(block)) {
                WILDCARD_META.put(block, profession);
            }
        } else {
            Map<Integer, VillagerProfession> byMeta = EXACT_META.get(block);
            if (byMeta == null) {
                byMeta = new HashMap<Integer, VillagerProfession>();
                EXACT_META.put(block, byMeta);
            }
            if (!byMeta.containsKey(meta)) {
                byMeta.put(meta, profession);
            }
        }
        return true;
    }

    private static Block resolveBlock(String modId, String name) {
        Block block = GameRegistry.findBlock(modId, name);
        if (block == null && "minecraft".equals(modId)) {
            block = Block.getBlockFromName(modId + ":" + name);
        }
        return block;
    }

    public static VillagerProfession getProfession(Block block, int meta) {
        if (block == null) {
            return null;
        }
        Map<Integer, VillagerProfession> byMeta = EXACT_META.get(block);
        if (byMeta != null) {
            VillagerProfession profession = byMeta.get(meta);
            if (profession != null) {
                return profession;
            }
        }
        return WILDCARD_META.get(block);
    }

    /** Professions without any workstation work wherever the villager is. */
    public static boolean hasWorkstation(VillagerProfession profession) {
        return WITH_WORKSTATION.contains(profession);
    }

    public static boolean isAnyWorkstation(Block block) {
        return block != null && (EXACT_META.containsKey(block) || WILDCARD_META.containsKey(block));
    }

    public static boolean isJobSite(Block block, int meta, VillagerProfession profession) {
        if (profession == null || !profession.isRealProfession()) {
            return false;
        }
        return getProfession(block, meta) == profession;
    }
}
