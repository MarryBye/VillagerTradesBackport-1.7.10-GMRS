package com.marrybye.villagertradesbackport.common.potion;

import java.util.List;
import java.util.Random;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import com.marrybye.villagertradesbackport.api.VillagerProfession;
import com.marrybye.villagertradesbackport.common.compat.ModCompatItems;
import com.marrybye.villagertradesbackport.common.data.VillagerDataIEEP;
import com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager;

/**
 * 1.14+ periodic Hero of the Village gift behavior. Villagers throw a profession-specific item at a nearby player with
 * the effect, waiting 600 to 6600 ticks between gifts.
 */
public final class HeroOfVillageGifts {

    private static final int MIN_TIME_BETWEEN_GIFTS = 600;
    private static final int MAX_TIME_BETWEEN_GIFTS = 6600;

    private HeroOfVillageGifts() {}

    public static void tick(EntityVillager villager) {
        if (villager == null || villager.worldObj == null || villager.worldObj.isRemote) {
            return;
        }
        long worldTime = villager.worldObj.getWorldTime();
        VillagerDataIEEP data = VillagerTradeManager.getData(villager);
        EntityPlayer hero = findNearbyHero(villager);
        if (hero == null) {
            return;
        }
        long next = data.getNextHeroGiftTick();
        if (next == 0L) {
            data.setNextHeroGiftTick(worldTime + MIN_TIME_BETWEEN_GIFTS);
            return;
        }
        if (worldTime < next) {
            return;
        }
        data.setNextHeroGiftTick(
            worldTime + MIN_TIME_BETWEEN_GIFTS
                + villager.getRNG()
                    .nextInt(MAX_TIME_BETWEEN_GIFTS - MIN_TIME_BETWEEN_GIFTS + 1));
        ItemStack gift = createGift(villager, villager.getRNG());
        if (gift == null) {
            return;
        }
        double dx = hero.posX - villager.posX;
        double dy = hero.posY + 0.5D - (villager.posY + 1.2D);
        double dz = hero.posZ - villager.posZ;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 0.001D) {
            length = 1.0D;
        }
        EntityItem item = new EntityItem(villager.worldObj, villager.posX, villager.posY + 1.2D, villager.posZ, gift);
        item.motionX = dx / length * 0.35D;
        item.motionY = dy / length * 0.35D + 0.2D;
        item.motionZ = dz / length * 0.35D;
        item.delayBeforeCanPickup = 10;
        villager.worldObj.spawnEntityInWorld(item);
        villager.worldObj.playSoundEffect(villager.posX, villager.posY + 1.0D, villager.posZ, "random.pop", 0.4F, 1.0F);
    }

    private static EntityPlayer findNearbyHero(EntityVillager villager) {
        if (ModPotions.heroOfVillage == null) {
            return null;
        }
        @SuppressWarnings("unchecked")
        List<EntityPlayer> players = villager.worldObj
            .getEntitiesWithinAABB(EntityPlayer.class, villager.boundingBox.expand(8.0D, 4.0D, 8.0D));
        EntityPlayer best = null;
        double bestDistanceSq = Double.MAX_VALUE;
        for (EntityPlayer player : players) {
            if (player.isEntityAlive() && player.getActivePotionEffect(ModPotions.heroOfVillage) != null) {
                double distanceSq = player.getDistanceSqToEntity(villager);
                if (distanceSq < bestDistanceSq) {
                    bestDistanceSq = distanceSq;
                    best = player;
                }
            }
        }
        return best;
    }

    public static ItemStack createGift(EntityVillager villager, Random random) {
        if (villager.isChild()) {
            return new ItemStack(Blocks.red_flower, 1, 0);
        }
        VillagerProfession profession = VillagerTradeManager.getData(villager)
            .getProfession();
        List<ItemStack> gifts = profession.getHeroGifts();
        if (!gifts.isEmpty()) {
            return gifts.get(random.nextInt(gifts.size()))
                .copy();
        }
        switch (profession.name()) {
            case "ARMORER":
                switch (random.nextInt(4)) {
                    case 0:
                        return new ItemStack(Items.chainmail_helmet);
                    case 1:
                        return new ItemStack(Items.chainmail_chestplate);
                    case 2:
                        return new ItemStack(Items.chainmail_leggings);
                    default:
                        return new ItemStack(Items.chainmail_boots);
                }
            case "BUTCHER":
                switch (random.nextInt(5)) {
                    case 0:
                        return ModCompatItems
                            .getItemStack("etfuturum", "rabbit_cooked", 1, 0, new ItemStack(Items.cooked_chicken));
                    case 1:
                        return new ItemStack(Items.cooked_chicken);
                    case 2:
                        return new ItemStack(Items.cooked_porkchop);
                    case 3:
                        return new ItemStack(Items.cooked_beef);
                    default:
                        return ModCompatItems.getCookedMutton(1);
                }
            case "CARTOGRAPHER":
                return random.nextBoolean() ? new ItemStack(Items.map) : new ItemStack(Items.paper);
            case "CLERIC":
                return random.nextBoolean() ? new ItemStack(Items.redstone) : new ItemStack(Items.dye, 1, 4);
            case "FARMER":
                switch (random.nextInt(3)) {
                    case 0:
                        return new ItemStack(Items.bread);
                    case 1:
                        return new ItemStack(Items.pumpkin_pie);
                    default:
                        return new ItemStack(Items.cookie);
                }
            case "FISHERMAN":
                return new ItemStack(Items.fish, 1, random.nextBoolean() ? 0 : 1);
            case "FLETCHER":
                return random.nextInt(3) == 0 ? ModCompatItems.getTippedArrow(1) : new ItemStack(Items.arrow, 1);
            case "LEATHERWORKER":
                return new ItemStack(Items.leather);
            case "LIBRARIAN":
                return new ItemStack(Items.book);
            case "MASON":
                return new ItemStack(Blocks.clay);
            case "SHEPHERD":
                return new ItemStack(Blocks.wool, 1, random.nextInt(16));
            case "TOOLSMITH":
                switch (random.nextInt(4)) {
                    case 0:
                        return new ItemStack(Items.stone_pickaxe);
                    case 1:
                        return new ItemStack(Items.stone_axe);
                    case 2:
                        return new ItemStack(Items.stone_hoe);
                    default:
                        return new ItemStack(Items.stone_shovel);
                }
            case "WEAPONSMITH":
                switch (random.nextInt(3)) {
                    case 0:
                        return new ItemStack(Items.stone_axe);
                    case 1:
                        return new ItemStack(Items.golden_axe);
                    default:
                        return new ItemStack(Items.iron_axe);
                }
            default:
                return new ItemStack(Items.wheat_seeds);
        }
    }
}
