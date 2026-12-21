package com.marrybye.villagertradesbackport.common.container;

import net.minecraft.entity.IMerchant;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.inventory.InventoryMerchant;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotMerchantResult;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.villagertradesbackport.common.compat.VillageNamesCompat;
import com.marrybye.villagertradesbackport.common.data.VillagerDataIEEP;
import com.marrybye.villagertradesbackport.common.network.ModNetwork;
import com.marrybye.villagertradesbackport.common.network.PacketSyncTradeState;
import com.marrybye.villagertradesbackport.common.trade.ITradeOffer;
import com.marrybye.villagertradesbackport.common.trade.VillagerProfession;
import com.marrybye.villagertradesbackport.common.trade.VillagerTradeManager;
import com.marrybye.villagertradesbackport.mixins.AccessorMerchantRecipe;

import io.netty.buffer.Unpooled;

public class ContainerVillager extends ContainerMerchant {

    private final InventoryPlayer playerInv;
    private final IMerchant merchant;
    private final InventoryMerchant merchantInventory;
    private int villagerLevel = 1;
    private int villagerXp;
    private int minXp;
    private int maxXp = 10;
    private String professionTitle = "";
    private String customName = "";
    private int lastSentSize = -1;
    private int[] lastTrUses;
    private int[] lastTrMaxUses;
    private int[] lastTrBaseCosts;
    private int[] lastTrAdjustedCosts;
    private boolean[] lastTrDisabled;
    private int lastSentXp = -1;
    private int lastSentLevel = -1;
    private int lastSentMinXp = -1;
    private int lastSentMaxXp = -1;
    private String lastSentProfessionTitle;
    private String lastSentCustomName;

    public ContainerVillager(InventoryPlayer playerInv, IMerchant merchant, World world) {
        super(playerInv, merchant, world);
        this.playerInv = playerInv;
        this.merchant = merchant;
        this.merchantInventory = this.getMerchantInventory();
        this.updateProgressAndLevel();

        this.inventorySlots.clear();
        this.inventoryItemStacks.clear();

        int index = 0;
        this.addSlotToContainer(new Slot(this.merchantInventory, index++, 136, 37));
        this.addSlotToContainer(new Slot(this.merchantInventory, index++, 162, 37));
        this.addSlotToContainer(
            new SlotMerchantResult(playerInv.player, merchant, this.merchantInventory, index++, 220, 37));

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 108 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlotToContainer(new Slot(playerInv, col, 108 + col * 18, 142));
        }
    }

    public IMerchant getMerchant() {
        return this.merchant;
    }

    public InventoryPlayer getPlayerInv() {
        return this.playerInv;
    }

    public int getVillagerLevel() {
        return this.villagerLevel;
    }

    public void setVillagerLevel(int villagerLevel) {
        this.villagerLevel = villagerLevel;
    }

    public int getVillagerXp() {
        return this.villagerXp;
    }

    public void setVillagerXp(int villagerXp) {
        this.villagerXp = villagerXp;
    }

    public int getMinXp() {
        return this.minXp;
    }

    public void setMinXp(int minXp) {
        this.minXp = minXp;
    }

    public int getMaxXp() {
        return this.maxXp;
    }

    public void setMaxXp(int maxXp) {
        this.maxXp = maxXp;
    }

    public String getProfessionTitle() {
        return this.professionTitle;
    }

    public void setProfessionTitle(String professionTitle) {
        this.professionTitle = professionTitle != null ? professionTitle : "";
    }

    /** XP of the offer currently placed in the trade input slots, matching the 26.4 preview bar source. */
    public int getFutureTraderXp() {
        if (this.merchantInventory == null) {
            return 0;
        }
        MerchantRecipe recipe = this.merchantInventory.getCurrentRecipe();
        if (recipe == null || recipe.isRecipeDisabled()) {
            return 0;
        }
        return recipe instanceof ITradeOffer ? ((ITradeOffer) recipe).getVillagerXp() : 1;
    }

    public String getCustomName() {
        return this.customName;
    }

    public void setCustomName(String customName) {
        this.customName = customName != null ? customName : "";
    }

    public void updateProgressAndLevel() {
        MerchantRecipeList recipes = this.merchant.getRecipes(this.playerInv.player);
        if (this.merchant instanceof EntityVillager) {
            EntityVillager villager = (EntityVillager) this.merchant;
            this.customName = villager.hasCustomNameTag() ? villager.getCustomNameTag() : "";
            if (VillagerTradeManager.isCustomizableVillager(villager)) {
                VillagerDataIEEP data = VillagerTradeManager.getData(villager);
                this.villagerXp = data.getXp();
                this.villagerLevel = data.getLevel();
                this.minXp = VillagerTradeManager.getMinXpForLevel(this.villagerLevel);
                this.maxXp = VillagerTradeManager.getMaxXpForLevel(this.villagerLevel);
                VillagerProfession prof = data.getProfession();
                this.professionTitle = prof != null && prof.isRealProfession() ? prof.getTitle() : "";
            } else {
                this.villagerLevel = VillageNamesCompat.getVillagerLevel(villager, recipes);
                this.villagerXp = 0;
                this.minXp = 0;
                this.maxXp = 10;
                this.professionTitle = "";
            }
        } else {
            this.customName = "";
            this.villagerLevel = VillageNamesCompat.getVillagerLevel(this.merchant, recipes);
            this.villagerXp = 0;
            this.minXp = 0;
            this.maxXp = 10;
            this.professionTitle = "";
        }
    }

    public void sendSyncPacket(EntityPlayerMP playerMP) {
        if (playerMP == null) {
            return;
        }
        this.updateProgressAndLevel();
        MerchantRecipeList recipes = this.merchant.getRecipes(playerMP);
        int size = recipes != null ? recipes.size() : 0;
        int[] toolUses = new int[size];
        int[] maxUses = new int[size];
        int[] baseCosts = new int[size];
        int[] adjustedCosts = new int[size];
        int[] villagerXps = new int[size];
        for (int i = 0; i < size; ++i) {
            MerchantRecipe recipe = (MerchantRecipe) recipes.get(i);
            toolUses[i] = ((AccessorMerchantRecipe) recipe).getToolUses();
            maxUses[i] = ((AccessorMerchantRecipe) recipe).getMaxTradeUses();
            if (recipe instanceof ITradeOffer) {
                ITradeOffer offer = (ITradeOffer) recipe;
                baseCosts[i] = offer.getBaseCostCount();
                adjustedCosts[i] = offer.getAdjustedCostCount();
                villagerXps[i] = offer.getVillagerXp();
            } else {
                ItemStack buy = recipe.getItemToBuy();
                baseCosts[i] = buy != null ? buy.stackSize : 1;
                adjustedCosts[i] = baseCosts[i];
                villagerXps[i] = 1;
            }
        }
        PacketSyncTradeState packet = new PacketSyncTradeState(
            this.windowId,
            this.villagerLevel,
            this.villagerXp,
            this.minXp,
            this.maxXp,
            this.professionTitle,
            this.customName,
            toolUses,
            maxUses,
            baseCosts,
            adjustedCosts,
            villagerXps);
        ModNetwork.sendSyncTradeState(playerMP, packet);
        this.lastSentXp = this.villagerXp;
        this.lastSentLevel = this.villagerLevel;
        this.lastSentMinXp = this.minXp;
        this.lastSentMaxXp = this.maxXp;
        this.lastSentProfessionTitle = this.professionTitle;
        this.lastSentCustomName = this.customName;
    }

    /** Client-side application of a trade state packet. Only packets for this container's window id are applied. */
    public void applySyncState(PacketSyncTradeState message, EntityPlayer player) {
        if (message == null || message.getWindowId() != this.windowId) {
            return;
        }
        this.setVillagerLevel(message.getLevel());
        this.setVillagerXp(message.getXp());
        this.setMinXp(message.getMinXp());
        this.setMaxXp(message.getMaxXp());
        this.setProfessionTitle(message.getProfessionTitle());
        this.setCustomName(message.getCustomName());
        if (player == null) {
            return;
        }
        MerchantRecipeList recipes = this.merchant.getRecipes(player);
        if (recipes == null) {
            return;
        }
        int[] toolUses = message.getToolUses();
        int[] maxUses = message.getMaxTradeUses();
        int[] baseCosts = message.getBaseCostCounts();
        int[] adjustedCosts = message.getAdjustedCostCounts();
        int[] villagerXps = message.getVillagerXps();
        if (toolUses == null) {
            return;
        }
        int count = Math.min(recipes.size(), toolUses.length);
        for (int i = 0; i < count; ++i) {
            MerchantRecipe recipe = (MerchantRecipe) recipes.get(i);
            ((AccessorMerchantRecipe) recipe).setToolUses(toolUses[i]);
            if (maxUses != null && i < maxUses.length) {
                ((AccessorMerchantRecipe) recipe).setMaxTradeUses(maxUses[i]);
            }
            if (recipe instanceof ITradeOffer) {
                ITradeOffer offer = (ITradeOffer) recipe;
                int base = baseCosts != null && i < baseCosts.length ? baseCosts[i] : offer.getBaseCostCount();
                int adjusted = adjustedCosts != null && i < adjustedCosts.length ? adjustedCosts[i] : base;
                offer.setBaseCostCount(base);
                offer.setDemand(0);
                offer.setSpecialPriceDiff(adjusted - base);
                if (villagerXps != null && i < villagerXps.length) {
                    offer.setVillagerXp(villagerXps[i]);
                }
            }
        }
        if (this.merchantInventory != null) {
            this.merchantInventory.resetRecipeAndSlots();
        }
    }

    /**
     * Moves the items required for the selected trade from the player inventory into the merchant input slots. Runs on
     * the server only; any partial return of the previous items always keeps the remainder in the merchant slot.
     */
    public void moveAroundItems(int tradeIndex) {
        this.moveAroundItems(tradeIndex, false);
    }

    public void moveAroundItems(int tradeIndex, boolean shiftClick) {
        if (this.merchant instanceof EntityVillager
            && VillagerTradeManager.isTradeLocked((EntityVillager) this.merchant)) {
            return;
        }
        MerchantRecipeList trades = this.merchant.getRecipes(this.playerInv.player);
        if (trades == null || tradeIndex < 0 || tradeIndex >= trades.size()) {
            return;
        }
        MerchantRecipe recipe = (MerchantRecipe) trades.get(tradeIndex);
        if (recipe == null || recipe.isRecipeDisabled()) {
            return;
        }

        this.returnMerchantSlot(0);
        this.returnMerchantSlot(1);

        if (this.merchantInventory.getStackInSlot(0) == null && this.merchantInventory.getStackInSlot(1) == null) {
            ItemStack toBuy1 = recipe.getItemToBuy();
            ItemStack toBuy2 = recipe.getSecondItemToBuy();
            int batches = shiftClick ? this.getShiftTradeBatches(recipe, toBuy1, toBuy2) : 1;
            if (batches < 1) {
                batches = 1;
            }
            if (toBuy1 != null) {
                this.moveTradeItem(0, toBuy1, toBuy1.stackSize * batches);
            }
            if (toBuy2 != null) {
                this.moveTradeItem(1, toBuy2, toBuy2.stackSize * batches);
            }
        }
    }

    private int getShiftTradeBatches(MerchantRecipe recipe, ItemStack toBuy1, ItemStack toBuy2) {
        if (toBuy1 == null || toBuy1.stackSize <= 0) {
            return 1;
        }
        int maxBatches = Math.max(1, Math.min(64, toBuy1.getMaxStackSize()) / toBuy1.stackSize);
        if (toBuy2 != null && toBuy2.stackSize > 0) {
            maxBatches = Math.min(maxBatches, Math.max(1, Math.min(64, toBuy2.getMaxStackSize()) / toBuy2.stackSize));
        }
        AccessorMerchantRecipe recipeAccessor = (AccessorMerchantRecipe) recipe;
        int remainingUses = recipeAccessor.getMaxTradeUses() - recipeAccessor.getToolUses();
        if (remainingUses > 0) {
            maxBatches = Math.min(maxBatches, remainingUses);
        }
        int available1 = this.countTradeItems(toBuy1);
        int batches = Math.min(maxBatches, available1 / toBuy1.stackSize);
        if (toBuy2 != null && toBuy2.stackSize > 0) {
            int available2 = this.countTradeItems(toBuy2);
            batches = Math.min(batches, available2 / toBuy2.stackSize);
        }
        return batches;
    }

    private int countTradeItems(ItemStack requiredStack) {
        int count = 0;
        for (int i = 3; i <= 38; ++i) {
            Slot slot = (Slot) this.inventorySlots.get(i);
            ItemStack stack = slot.getStack();
            if (stack != null && stack.stackSize > 0 && matchesTradeItem(requiredStack, stack)) {
                count += stack.stackSize;
            }
        }
        return count;
    }

    private void returnMerchantSlot(int merchantSlot) {
        ItemStack stack = this.merchantInventory.getStackInSlot(merchantSlot);
        if (stack == null || stack.stackSize <= 0) {
            return;
        }
        this.mergeItemStack(stack, 3, 39, true);
        this.merchantInventory.setInventorySlotContents(merchantSlot, stack.stackSize > 0 ? stack : null);
    }

    private void moveTradeItem(int merchantSlot, ItemStack requiredStack, int requestedCount) {
        if (requiredStack == null) {
            return;
        }
        int maxStack = Math.min(64, requiredStack.getMaxStackSize());
        int targetCount = Math.min(requestedCount, maxStack);
        ItemStack merchantStack = this.merchantInventory.getStackInSlot(merchantSlot);
        if (merchantStack != null && !matchesTradeItem(requiredStack, merchantStack)) {
            return;
        }
        int currentCount = merchantStack != null ? merchantStack.stackSize : 0;
        for (int i = 3; i <= 38 && currentCount < targetCount; ++i) {
            Slot slot = (Slot) this.inventorySlots.get(i);
            ItemStack itemStack = slot.getStack();
            if (itemStack == null || itemStack.stackSize <= 0 || !matchesTradeItem(requiredStack, itemStack)) {
                continue;
            }
            int move = Math.min(Math.min(targetCount - currentCount, maxStack - currentCount), itemStack.stackSize);
            if (move <= 0) {
                break;
            }
            ItemStack remaining = itemStack.copy();
            remaining.stackSize = itemStack.stackSize - move;
            slot.putStack(remaining.stackSize > 0 ? remaining : null);
            slot.onSlotChanged();
            if (merchantStack == null) {
                merchantStack = itemStack.copy();
                merchantStack.stackSize = move;
            } else {
                merchantStack.stackSize += move;
            }
            currentCount += move;
            this.merchantInventory.setInventorySlotContents(merchantSlot, merchantStack);
        }
        // Ensure the remaining count is visible even when nothing could be moved.
        if (merchantStack != null) {
            this.merchantInventory
                .setInventorySlotContents(merchantSlot, merchantStack.stackSize > 0 ? merchantStack : null);
        }
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (!(this.playerInv.player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP playerMP = (EntityPlayerMP) this.playerInv.player;
        MerchantRecipeList recipes = this.merchant.getRecipes(playerMP);
        if (recipes == null) {
            return;
        }
        int size = recipes.size();
        int[] uses = new int[size];
        int[] maxUses = new int[size];
        int[] baseCosts = new int[size];
        int[] adjustedCosts = new int[size];
        int[] villagerXps = new int[size];
        boolean[] disabled = new boolean[size];
        for (int i = 0; i < size; ++i) {
            MerchantRecipe recipe = (MerchantRecipe) recipes.get(i);
            uses[i] = ((AccessorMerchantRecipe) recipe).getToolUses();
            maxUses[i] = ((AccessorMerchantRecipe) recipe).getMaxTradeUses();
            disabled[i] = recipe.isRecipeDisabled();
            if (recipe instanceof ITradeOffer) {
                ITradeOffer offer = (ITradeOffer) recipe;
                baseCosts[i] = offer.getBaseCostCount();
                adjustedCosts[i] = offer.getAdjustedCostCount();
                villagerXps[i] = offer.getVillagerXp();
            } else {
                ItemStack buy = recipe.getItemToBuy();
                baseCosts[i] = buy != null ? buy.stackSize : 1;
                adjustedCosts[i] = baseCosts[i];
                villagerXps[i] = 1;
            }
        }
        this.updateProgressAndLevel();
        boolean tradeListChanged = this.lastSentSize != size || !java.util.Arrays.equals(this.lastTrUses, uses)
            || !java.util.Arrays.equals(this.lastTrMaxUses, maxUses)
            || !java.util.Arrays.equals(this.lastTrBaseCosts, baseCosts)
            || !java.util.Arrays.equals(this.lastTrAdjustedCosts, adjustedCosts)
            || this.lastSentSize < 0;
        if (tradeListChanged) {
            try {
                PacketBuffer packetbuffer = new PacketBuffer(Unpooled.buffer());
                packetbuffer.writeInt(this.windowId);
                recipes.func_151391_a(packetbuffer);
                playerMP.playerNetServerHandler.sendPacket(new S3FPacketCustomPayload("MC|TrList", packetbuffer));
            } catch (Exception e) {
                com.marrybye.villagertradesbackport.VillagerTradesBackport
                    .debug("Failed to send trade list for window {}: {}", this.windowId, e.toString());
            }
            this.lastSentSize = size;
            this.lastTrUses = uses;
            this.lastTrMaxUses = maxUses;
            this.lastTrBaseCosts = baseCosts;
            this.lastTrAdjustedCosts = adjustedCosts;
            this.lastTrDisabled = disabled;
        }
        boolean stateChanged = tradeListChanged || this.lastSentXp != this.villagerXp
            || this.lastSentLevel != this.villagerLevel
            || this.lastSentMinXp != this.minXp
            || this.lastSentMaxXp != this.maxXp
            || !equal(this.lastSentProfessionTitle, this.professionTitle)
            || !equal(this.lastSentCustomName, this.customName);
        if (stateChanged) {
            this.sendSyncPacket(playerMP);
        }
    }

    private static boolean equal(String a, String b) {
        return a == null ? b == null : a.equals(b);
    }

    /** Called on the client after the server replaces the merchant recipe list. */
    public void onTradeRecipesReplaced() {
        if (this.merchantInventory != null) {
            this.merchantInventory.resetRecipeAndSlots();
        }
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
        if (slotIndex != 2) {
            return super.transferStackInSlot(player, slotIndex);
        }
        if (player == null || player.worldObj == null) {
            return null;
        }
        Slot resultSlot = this.inventorySlots.size() > 2 ? (Slot) this.inventorySlots.get(2) : null;
        if (resultSlot == null || !resultSlot.getHasStack() || !resultSlot.canTakeStack(player)) {
            return null;
        }
        // The client only sends the click; the server performs the repeated trades and syncs the slots back.
        if (!player.worldObj.isRemote) {
            boolean changed = this.executeShiftResultTrades(player, resultSlot);
            // Returning null matches the carried stack of a shift-click packet. NetHandlerPlayServer then calls
            // detectAndSendChanges with isChangingQuantityOnly set, which suppresses slot updates, so an open trade
            // screen must receive the changed slots explicitly.
            if (changed && player instanceof EntityPlayerMP) {
                EntityPlayerMP playerMP = (EntityPlayerMP) player;
                if (playerMP.playerNetServerHandler != null) {
                    playerMP.sendContainerToPlayer(this);
                }
            }
        }
        // Hodgepodge's shift-recursion fix repeats transferStackInSlot while it returns the same item and the slot
        // still holds it. The repeated trades are handled above, so return null to stop that outer loop.
        return null;
    }

    @Override
    protected void retrySlotClick(int slotIndex, int clickedButton, boolean mode, EntityPlayer player) {
        if (slotIndex == 2) {
            return;
        }
        super.retrySlotClick(slotIndex, clickedButton, mode, player);
    }

    /** Repeats the current trade while the output fits in the player inventory and the villager remains available. */
    private boolean executeShiftResultTrades(EntityPlayer player, Slot resultSlot) {
        boolean changed = false;
        for (int iteration = 0; iteration < 64; ++iteration) {
            if (this.merchant instanceof EntityVillager
                && VillagerTradeManager.isTradeLocked((EntityVillager) this.merchant)) {
                break;
            }
            MerchantRecipe recipe = this.merchantInventory.getCurrentRecipe();
            if (recipe == null || recipe.isRecipeDisabled()) {
                break;
            }
            ItemStack result = recipe.getItemToSell();
            if (result == null || result.stackSize <= 0 || !resultSlot.getHasStack()) {
                break;
            }
            ItemStack preview = resultSlot.getStack();
            if (preview == null || preview.stackSize <= 0 || !this.canFitInPlayerInventory(preview)) {
                break;
            }
            // Use the exact vanilla SlotMerchantResult pickup path so payment, uses, XP and level-up stay in sync.
            ItemStack output = resultSlot.decrStackSize(preview.stackSize);
            if (output == null || output.stackSize <= 0) {
                break;
            }
            ItemStack toMerge = output.copy();
            this.mergeItemStack(toMerge, 3, 39, true);
            if (toMerge.stackSize > 0) {
                // Should not happen after the capacity check; restore the preview and stop without granting the trade.
                resultSlot.putStack(output);
                break;
            }
            resultSlot.onPickupFromSlot(player, output);
            changed = true;
            if (this.merchantInventory.getCurrentRecipe() == null && this.merchantInventory.getStackInSlot(2) != null) {
                this.merchantInventory.resetRecipeAndSlots();
            }
        }
        return changed;
    }

    private boolean canFitInPlayerInventory(ItemStack stack) {
        int remaining = stack.stackSize;
        int maxStack = Math.min(64, stack.getMaxStackSize());
        for (int i = 3; i <= 38 && remaining > 0; ++i) {
            Slot slot = (Slot) this.inventorySlots.get(i);
            ItemStack existing = slot.getStack();
            if (existing == null) {
                remaining -= Math.min(remaining, maxStack);
            } else if (existing.stackSize < existing.getMaxStackSize() && existing.getItem() == stack.getItem()
                && existing.getItemDamage() == stack.getItemDamage()
                && ItemStack.areItemStackTagsEqual(existing, stack)) {
                    remaining -= Math.min(remaining, existing.getMaxStackSize() - existing.stackSize);
                }
        }
        return remaining <= 0;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        if (this.merchant instanceof EntityVillager) {
            EntityVillager villager = (EntityVillager) this.merchant;
            if (VillagerTradeManager.isTradeLocked(villager)) {
                return false;
            }
            if (VillagerTradeManager.isCustomizableVillager(villager)) {
                VillagerDataIEEP data = VillagerTradeManager.getData(villager);
                if (!data.getProfession()
                    .isRealProfession()) {
                    return false;
                }
            }
        }
        return this.merchant.getCustomer() == player;
    }

    private static boolean matchesTradeItem(ItemStack requiredStack, ItemStack inventoryStack) {
        if (requiredStack == null || inventoryStack == null) {
            return false;
        }
        if (requiredStack.getItem() != inventoryStack.getItem()) {
            return false;
        }
        if (requiredStack.getItemDamage() != OreDictionary.WILDCARD_VALUE
            && requiredStack.getItemDamage() != inventoryStack.getItemDamage()) {
            return false;
        }
        return ItemStack.areItemStackTagsEqual(requiredStack, inventoryStack);
    }
}
