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

/** Structure file of 26.4 from the mod jar. */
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

    private static final Map<String, StructureTemplate> CACHE = new HashMap<String, StructureTemplate>();

    final int sizeX;
    final int sizeY;
    final int sizeZ;
    /** Blocks that hold others come first, so that torches, doors and carpets find their support. */
    final List<Entry> entries;

    private StructureTemplate(int sizeX, int sizeY, int sizeZ, List<Entry> entries) {
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        this.sizeZ = sizeZ;
        this.entries = entries;
    }

    static StructureTemplate get(String name) {
        StructureTemplate template = CACHE.get(name);
        if (template == null) {
            template = load(name);
            CACHE.put(name, template);
        }
        return template;
    }

    private static StructureTemplate load(String name) {
        String path = "/assets/villagertradesbackport/structures/" + name + ".nbt";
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
        NBTTagList blocks = tag.getTagList("blocks", 10);
        for (int i = 0; i < blocks.tagCount(); ++i) {
            NBTTagCompound blockTag = blocks.getCompoundTagAt(i);
            int[] pos = readInts(blockTag, "pos");
            TemplateBlock block = states[blockTag.getInteger("state")];
            NBTTagCompound tile = blockTag.hasKey("nbt", 10) ? blockTag.getCompoundTag("nbt") : null;
            (block.needsSupport() ? attached : supports).add(new Entry(pos[0], pos[1], pos[2], block, tile));
        }
        supports.addAll(attached);
        return new StructureTemplate(size[0], size[1], size[2], supports);
    }
}
