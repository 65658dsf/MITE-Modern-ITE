package io.github.ningmeng123.modernite.gear;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The physical block retains unclaimed contents from older worlds. Each open menu owns its inventory. @author NingMeng123 */
public final class GearStationEntity extends RandomizableContainerBlockEntity {
    private GearStationInventory unclaimed = new GearStationInventory(this);

    public GearStationEntity(BlockPos pos, BlockState state) { super(ExtremeGear.STATION_ENTITY.get(), pos, state); }
    public int tier() { return ((GearStationBlock)getBlockState().getBlock()).tier; }

    @Override protected Component getDefaultName() {
        return Component.translatable(tier() < 0 ? "container.modern_ite.gem_setting" : "container.modern_ite.forging");
    }

    GearStationInventory openInventory() {
        GearStationInventory inventory = unclaimed;
        unclaimed = new GearStationInventory(this);
        if (!inventory.isEmpty()) setChanged();
        return inventory;
    }

    @Override protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        GearStationInventory work = openInventory();
        return new GearStationMenu(id, inventory, work, work.data, work.isGemStation());
    }

    // Hoppers never access open menus. The inherited container also supports old loot-table saves.
    @Override public boolean canPlaceItem(int slot, ItemStack stack) { return false; }
    @Override public boolean canTakeItem(Container target, int slot, ItemStack stack) { return false; }
    @Override public int getContainerSize() { return 9; }
    @Override protected NonNullList<ItemStack> getItems() { return unclaimed.getItems(); }
    @Override protected void setItems(NonNullList<ItemStack> items) {
        for (int slot = 0; slot < getContainerSize(); slot++) unclaimed.getItems().set(slot, items.get(slot));
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GearStationEntity station) {
        if (station.unclaimed.running()) {
            station.unclaimed.tick();
            station.setChanged();
        }
    }

    public void dropContents() {
        if (level == null || level.isClientSide) return;
        unpackLootTable(null);
        Containers.dropContents(level, worldPosition, unclaimed.getItems());
        unclaimed.clearContent();
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!trySaveLootTable(tag) && !unclaimed.isEmpty()) tag.merge(unclaimed.save(registries));
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        unclaimed = new GearStationInventory(this);
        if (!tryLoadLootTable(tag)) unclaimed.load(tag, registries);
    }
}
