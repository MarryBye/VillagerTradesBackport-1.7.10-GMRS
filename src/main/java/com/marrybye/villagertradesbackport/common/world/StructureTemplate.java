package com.marrybye.villagertradesbackport.common.world;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.marrybye.villagertradesbackport.VillagerTradesBackport;

/** Structure file of 26.4 from the jar of this mod or, for the buildings other mods add, from theirs. */
final class StructureTemplate {

    /** Block of a template with its state in the names of 26.4. */
    static final class Entry {

        final int x;
        final int y;
        final int z;
        final TemplateBlock block;
        /** Tile entity data, or null. */
        final NBTTagCompound tile;

        private Entry(int x, int y, int z, TemplateBlock block, NBTTagCompound tile) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.block = block;
            this.tile = tile;
        }
    }

    /** Entity of a template. */
    static final class Resident {

        final double x;
        final double y;
        final double z;
        final NBTTagCompound tag;

        private Resident(NBTTagList pos, NBTTagCompound tag) {
            this.x = pos.func_150309_d(0);
            this.y = pos.func_150309_d(1);
            this.z = pos.func_150309_d(2);
            this.tag = tag;
        }
    }

    private static final String OWN_DOMAIN = "villagertradesbackport";
    private static final Map<String, StructureTemplate> CACHE = new HashMap<String, StructureTemplate>();

    final int sizeX;
    final int sizeY;
    final int sizeZ;
    /** Blocks that hold others come first, so that torches, doors and carpets find their support. */
    final List<Entry> entries;
    /** Connections to other templates. */
    final List<Jigsaw> jigsaws = new ArrayList<Jigsaw>();
    final List<Resident> residents = new ArrayList<Resident>();

    private StructureTemplate(int sizeX, int sizeY, int sizeZ, List<Entry> entries) {
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        this.sizeZ = sizeZ;
        this.entries = entries;
    }

    /** @param name path in the structures folder, with the domain of the mod in front unless it is this one */
    static StructureTemplate get(String name) {
        StructureTemplate template = CACHE.get(name);
        if (template == null) {
            template = load(name);
            CACHE.put(name, template);
        }
        return template;
    }

    private static StructureTemplate load(String name) {
        int split = name.indexOf(':');
        String path = "/assets/" + (split < 0 ? OWN_DOMAIN : name.substring(0, split))
            + "/structures/"
            + name.substring(split + 1)
            + ".nbt";
        try (InputStream stream = StructureTemplate.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IOException("Missing " + path);
            }
            return read(CompressedStreamTools.readCompressed(stream));
        } catch (IOException e) {
            VillagerTradesBackport.LOG.error("Cannot load structure " + name, e);
            return new StructureTemplate(1, 1, 1, new ArrayList<Entry>());
        }
    }

    /** Reads an element of an integer list; 1.7.10 has no accessor for these lists. */
    private static int[] readInts(NBTTagCompound tag, String key) {
        NBTTagList list = (NBTTagList) tag.getTag(key)
            .copy();
        int[] values = new int[list.tagCount()];
        for (int i = 0; i < values.length; ++i) {
            values[i] = ((net.minecraft.nbt.NBTBase.NBTPrimitive) list.removeTag(0)).func_150287_d();
        }
        return values;
    }

    private static StructureTemplate read(NBTTagCompound tag) {
        int[] size = readInts(tag, "size");
        NBTTagList palette = tag.getTagList("palette", 10);
        TemplateBlock[] states = new TemplateBlock[palette.tagCount()];
        for (int i = 0; i < states.length; ++i) {
            states[i] = new TemplateBlock(palette.getCompoundTagAt(i));
        }
        List<Entry> supports = new ArrayList<Entry>();
        List<Entry> attached = new ArrayList<Entry>();
        List<Jigsaw> jigsaws = new ArrayList<Jigsaw>();
        NBTTagList blocks = tag.getTagList("blocks", 10);
        for (int i = 0; i < blocks.tagCount(); ++i) {
            NBTTagCompound blockTag = blocks.getCompoundTagAt(i);
            int[] pos = readInts(blockTag, "pos");
            TemplateBlock block = states[blockTag.getInteger("state")];
            NBTTagCompound tile = blockTag.hasKey("nbt", 10) ? blockTag.getCompoundTag("nbt") : null;
            boolean needsSupport = block.needsSupport();
            if (block.isJigsaw() && tile != null) {
                Jigsaw jigsaw = new Jigsaw(pos[0], pos[1], pos[2], block, tile);
                jigsaws.add(jigsaw);
                needsSupport = jigsaw.finalState.needsSupport();
            }
            (needsSupport ? attached : supports).add(new Entry(pos[0], pos[1], pos[2], block, tile));
        }
        supports.addAll(attached);
        StructureTemplate template = new StructureTemplate(size[0], size[1], size[2], supports);
        template.jigsaws.addAll(jigsaws);
        NBTTagList entities = tag.getTagList("entities", 10);
        for (int i = 0; i < entities.tagCount(); ++i) {
            NBTTagCompound entity = entities.getCompoundTagAt(i);
            template.residents.add(new Resident(entity.getTagList("pos", 6), entity.getCompoundTag("nbt")));
        }
        return template;
    }
}
