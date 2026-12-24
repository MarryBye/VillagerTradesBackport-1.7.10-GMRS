package com.marrybye.villagertradesbackport.common.block.modern;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Axes strip logs and shovels make paths. */
public class ModernToolHandler {

    private static final int AXIS = 12;

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onInteract(PlayerInteractEvent event) {
        EntityPlayer player = event.entityPlayer;
        ItemStack held = player.getHeldItem();
        if (event.isCanceled() || event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK
            || held == null
            || !player.canPlayerEdit(event.x, event.y, event.z, event.face, held)) {
            return;
        }
        World world = event.world;
        Block block = world.getBlock(event.x, event.y, event.z);
        int meta = world.getBlockMetadata(event.x, event.y, event.z);
        ModernBlocks.Variant result = null;
        if (held.getItem() instanceof ItemAxe) {
            result = getStripped(block, meta);
        } else if (held.getItem() instanceof ItemSpade && event.face != 0
            && isEarth(block)
            && world.isAirBlock(event.x, event.y + 1, event.z)
            && ModernBlocks.isOwn("dirt_path")) {
                result = ModernBlocks.find("dirt_path");
            }
        if (result == null) {
            return;
        }
        if (world.isRemote) {
            player.swingItem();
            return;
        }
        world.setBlock(event.x, event.y, event.z, result.block, result.meta, 3);
        world.playSoundEffect(
            event.x + 0.5D,
            event.y + 0.5D,
            event.z + 0.5D,
            block.stepSound.getStepResourcePath(),
            1.0F,
            block.stepSound.getPitch() * 0.8F);
        held.damageItem(1, player);
        event.setCanceled(true);
    }

    private static boolean isEarth(Block block) {
        return block == Blocks.grass || block == Blocks.dirt || block == Blocks.mycelium;
    }

    /** Only the own stripped logs: Et Futurum Requiem strips by itself. */
    private static ModernBlocks.Variant getStripped(Block block, int meta) {
        String kind;
        int wood;
        int axis = meta & AXIS;
        if (block == Blocks.log || block == Blocks.log2) {
            wood = (meta & 3) + (block == Blocks.log ? 0 : ModernBlocks.FIRST_LOGS);
            // Logs of 1.7.10 with bark on all sides.
            kind = axis == AXIS ? "_wood" : "_log";
            axis = axis == AXIS ? 0 : axis;
        } else if (block instanceof BlockWoodPillar && ((BlockWoodPillar) block).hasBark()) {
            wood = ((BlockWoodPillar) block).getWood(meta);
            kind = "_wood";
        } else {
            return null;
        }
        String name = wood < ModernBlocks.WOODS.length ? "stripped_" + ModernBlocks.WOODS[wood] + kind : "";
        return ModernBlocks.isOwn(name) ? ModernBlocks.find(name)
            .withBits(axis) : null;
    }
}
