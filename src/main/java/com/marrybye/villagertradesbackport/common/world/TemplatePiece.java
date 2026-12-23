package com.marrybye.villagertradesbackport.common.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;

import com.marrybye.villagertradesbackport.common.entity.EntityEvoker;
import com.marrybye.villagertradesbackport.common.entity.EntityRaider;
import com.marrybye.villagertradesbackport.common.entity.EntityVindicator;
import com.marrybye.villagertradesbackport.common.entity.ModEntities;
import com.marrybye.villagertradesbackport.common.entity.RaiderStyle;
import com.marrybye.villagertradesbackport.mixins.AccessorEntityLiving;

/** One structure template at a position, placed chunk by chunk. Must keep its public empty constructor for loading. */
public class TemplatePiece extends StructureComponent {

    private static final float FULL = 1.0F;

    private String template;
    private int x;
    private int y;
    private int z;
    private int rotation;
    private int mirror;
    /** Air of the template replaces the terrain. */
    private boolean placeAir;
    /** Share of the blocks that is placed. */
    private float integrity;
    /** Columns below the lowest layer are filled down to the ground. */
    private boolean foundation;

    public TemplatePiece() {}

    private TemplatePiece(String template, int x, int y, int z, int rotation, int mirror, boolean placeAir,
        float integrity, boolean foundation) {
        super(0);
        this.template = template;
        this.x = x;
        this.y = y;
        this.z = z;
        this.rotation = rotation;
        this.mirror = mirror;
        this.placeAir = placeAir;
        this.integrity = integrity;
        this.foundation = foundation;
        this.boundingBox = getBox(template, x, y, z, rotation, mirror);
    }

    static TemplatePiece mansion(String template, int x, int y, int z, int rotation, int mirror) {
        return new TemplatePiece("woodland_mansion/" + template, x, y, z, rotation, mirror, true, FULL, false);
    }

    static TemplatePiece outpost(String template, int x, int y, int z, int rotation, boolean placeAir,
        float integrity) {
        return new TemplatePiece(
            "pillager_outpost/" + template,
            x,
            y,
            z,
            rotation,
            Orientation.MIRROR_NONE,
            placeAir,
            integrity,
            integrity == FULL);
    }

    static StructureBoundingBox getBox(String template, int x, int y, int z, int rotation, int mirror) {
        StructureTemplate structure = StructureTemplate.get(template);
        int endX = Orientation.transformX(structure.sizeX - 1, structure.sizeZ - 1, mirror, rotation);
        int endZ = Orientation.transformZ(structure.sizeX - 1, structure.sizeZ - 1, mirror, rotation);
        return new StructureBoundingBox(
            x + Math.min(0, endX),
            y,
            z + Math.min(0, endZ),
            x + Math.max(0, endX),
            y + structure.sizeY - 1,
            z + Math.max(0, endZ));
    }

    @Override
    protected void func_143012_a(NBTTagCompound tag) {
        tag.setString("Template", this.template);
        tag.setIntArray("Pos", new int[] { this.x, this.y, this.z });
        tag.setByte("Rot", (byte) this.rotation);
        tag.setByte("Mirror", (byte) this.mirror);
        tag.setBoolean("Air", this.placeAir);
        tag.setFloat("Integrity", this.integrity);
        tag.setBoolean("Foundation", this.foundation);
    }

    @Override
    protected void func_143011_b(NBTTagCompound tag) {
        this.template = tag.getString("Template");
        int[] pos = tag.getIntArray("Pos");
        if (pos.length == 3) {
            this.x = pos[0];
            this.y = pos[1];
            this.z = pos[2];
        }
        this.rotation = tag.getByte("Rot") & 3;
        this.mirror = tag.getByte("Mirror");
        this.placeAir = tag.getBoolean("Air");
        this.integrity = tag.getFloat("Integrity");
        this.foundation = tag.getBoolean("Foundation");
    }

    @Override
    public boolean addComponentParts(World world, Random random, StructureBoundingBox area) {
        for (StructureTemplate.Entry entry : StructureTemplate.get(this.template).entries) {
            int blockX = this.x + Orientation.transformX(entry.x, entry.z, this.mirror, this.rotation);
            int blockY = this.y + entry.y;
            int blockZ = this.z + Orientation.transformZ(entry.x, entry.z, this.mirror, this.rotation);
            if (!area.isVecInside(blockX, blockY, blockZ)) {
                continue;
            }
            if (entry.block.isMarker()) {
                world.setBlock(blockX, blockY, blockZ, Blocks.air, 0, 2);
                if (entry.tile != null) {
                    this.handleMarker(world, random, blockX, blockY, blockZ, entry.tile.getString("metadata"));
                }
                continue;
            }
            if (entry.block.isAir() && !(this.placeAir && this.isAirWanted(world, blockX, blockY, blockZ, entry))
                || this.integrity < FULL && random.nextFloat() > this.integrity) {
                continue;
            }
            if (entry.block.isAir()) {
                world.setBlock(blockX, blockY, blockZ, Blocks.air, 0, 2);
                continue;
            }
            entry.block.place(world, blockX, blockY, blockZ, this.mirror, this.rotation, entry.tile);
            if (entry.tile != null) {
                this.fillChest(world, random, blockX, blockY, blockZ, entry.tile);
            }
            if (this.foundation && entry.y == 0) {
                fillBelow(world, blockX, blockY - 1, blockZ);
            }
        }
        if (this.isGolemCage()) {
            this.spawnGolem(world, area);
        }
        return true;
    }

    /** The lowest layer of an outpost lies in the ground, which stays where the template has air. */
    private boolean isAirWanted(World world, int blockX, int blockY, int blockZ, StructureTemplate.Entry entry) {
        return !world.isAirBlock(blockX, blockY, blockZ) && (!this.foundation || entry.y > 0);
    }

    /** Closes the gap between a structure and the ground with cobblestone like below a mansion. */
    static void fillBelow(World world, int x, int startY, int z) {
        for (int y = startY; y > 0; --y) {
            Block block = world.getBlock(x, y, z);
            Material material = block.getMaterial();
            if (material != Material.air && !material.isLiquid()) {
                return;
            }
            world.setBlock(x, y, z, Blocks.cobblestone, 0, 2);
        }
    }

    private void fillChest(World world, Random random, int blockX, int blockY, int blockZ, NBTTagCompound tileData) {
        TileEntity tile = world.getTileEntity(blockX, blockY, blockZ);
        if (!(tile instanceof IInventory)) {
            return;
        }
        if (tileData.getString("LootTable")
            .endsWith("pillager_outpost")) {
            StructureLoot.fillOutpostChest((IInventory) tile, random);
        } else {
            StructureLoot.fillTemplateItems((IInventory) tile, tileData);
        }
    }

    private void handleMarker(World world, Random random, int blockX, int blockY, int blockZ, String marker) {
        if (marker.startsWith("Chest")) {
            int facing = Orientation.byName(
                marker.substring("Chest".length())
                    .toLowerCase(java.util.Locale.ROOT));
            int[] metadata = { 3, 4, 2, 5 };
            // As in vanilla, markers turn with the piece but are not mirrored.
            world.setBlock(blockX, blockY, blockZ, Blocks.chest, metadata[facing + this.rotation & 3], 2);
            TileEntity tile = world.getTileEntity(blockX, blockY, blockZ);
            if (tile instanceof IInventory) {
                StructureLoot.fillMansionChest((IInventory) tile, random);
            }
        } else if ("Mage".equals(marker)) {
            spawnGuard(world, EntityEvoker.class, blockX, blockY, blockZ);
        } else if ("Warrior".equals(marker)) {
            spawnGuard(world, EntityVindicator.class, blockX, blockY, blockZ);
        }
    }

    private static void spawnGuard(World world, Class<? extends EntityRaider> type, int blockX, int blockY,
        int blockZ) {
        EntityRaider guard = ModEntities.create(type, RaiderStyle.at(world, blockX, blockZ), world);
        guard.setLocationAndAngles(blockX + 0.5D, blockY, blockZ + 0.5D, 0.0F, 0.0F);
        guard.setSpawnReason(EntityRaider.SpawnReason.STRUCTURE);
        guard.onSpawnWithEgg(null);
        ((AccessorEntityLiving) guard).setPersistenceRequired(true);
        world.spawnEntityInWorld(guard);
    }

    /** The prisoner in the middle of the cage. */
    boolean isGolemCage() {
        return this.template.endsWith("feature_cage1");
    }

    private void spawnGolem(World world, StructureBoundingBox area) {
        int golemX = this.x + Orientation.transformX(3, 3, this.mirror, this.rotation);
        int golemZ = this.z + Orientation.transformZ(3, 3, this.mirror, this.rotation);
        if (!area.isVecInside(golemX, this.y + 1, golemZ)) {
            return;
        }
        EntityIronGolem golem = new EntityIronGolem(world);
        golem.setLocationAndAngles(golemX + 0.5D, this.y + 1, golemZ + 0.5D, 0.0F, 0.0F);
        world.spawnEntityInWorld(golem);
    }
}
