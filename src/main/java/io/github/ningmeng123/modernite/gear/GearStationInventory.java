package io.github.ningmeng123.modernite.gear;

import io.github.ningmeng123.mite.enchantment.R196EnchantmentCatalog;
import io.github.ningmeng123.mite.item.EquipmentDurability;
import io.github.ningmeng123.mite.progression.GearProgression;
import io.github.ningmeng123.mite.rules.EquipmentDurabilityRules.ToolFamily;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** One open menu's equipment, projected sockets and timed forge operation. @author NingMeng123 */
public final class GearStationInventory extends SimpleContainer {
    private final GearStationEntity station;
    private int progress, total, failAt, status;
    private boolean doomed;
    public final ContainerData data = new ContainerData() {
        public int get(int index) { return switch (index) {
            case 0 -> tier(); case 1 -> progress; case 2 -> total; case 3 -> status; case 4 -> failure(); default -> 0;
        }; }
        public void set(int index, int value) {}
        public int getCount() { return 5; }
    };
    public GearStationInventory(GearStationEntity station) {
        super(9);
        this.station = station;
    }
    public int tier() { return station.tier(); }
    public boolean isGemStation() { return tier() < 0; }
    public boolean running() { return status == 1; }
    BlockPos getBlockPos() { return station.getBlockPos(); }
    void cancel() { status = 0; progress = total = 0; }

    @Override public ItemStack getItem(int slot) {
        if (isGemStation() && slot > 0) return ExtremeGear.fromCode(ExtremeGear.sockets(super.getItem(0)).values().get(slot - 1));
        return super.getItem(slot);
    }
    @Override public boolean isEmpty() {
        return isGemStation() ? getItem(0).isEmpty() : super.isEmpty();
    }
    @Override public void setItem(int slot, ItemStack stack) {
        if (isGemStation() && slot > 0) {
            ItemStack gear = super.getItem(0);
            if (gear.isEmpty()) return;
            if (!stack.isEmpty() && !ExtremeGear.canSocketGem(gear, stack, slot - 1)) return;
            int code = stack.isEmpty() ? 0 : ((EnhanceGemItem)stack.getItem()).code();
            gear.set(ExtremeGear.SOCKETS.get(), ExtremeGear.sockets(gear).with(slot - 1, code));
        } else {
            getItems().set(slot, stack);
            if (slot >= 5 || isGemStation()) stack.setCount(Math.min(stack.getCount(), 1));
        }
        setChanged();
    }
    @Override public ItemStack removeItem(int slot, int count) {
        if (running() || count <= 0) return ItemStack.EMPTY;
        if (isGemStation() && slot > 0) {
            ItemStack gem = getItem(slot); if (!gem.isEmpty()) setItem(slot, ItemStack.EMPTY); return gem;
        }
        return super.removeItem(slot, count);
    }
    @Override public ItemStack removeItemNoUpdate(int slot) {
        if (running()) return ItemStack.EMPTY;
        if (isGemStation() && slot > 0) return removeItem(slot, 1);
        return super.removeItemNoUpdate(slot);
    }
    @Override public boolean stillValid(Player player) {
        return player.level() == station.getLevel() && Container.stillValidBlockEntity(station, player);
    }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) {
        return !running() && accepts(isGemStation(), getItem(0), slot, stack);
    }
    static boolean accepts(boolean gems, ItemStack equipment, int slot, ItemStack stack) {
        if (gems) {
            return slot == 0 ? ExtremeGear.socketable(stack)
                    : slot > 0 && slot < 9 && ExtremeGear.canSocketGem(equipment, stack, slot - 1);
        }
        if (slot == 8) return false;
        if (slot == 5) return ExtremeGear.socketable(stack) && GearMath.maximumGrade(GearProgression.material(stack)) > 0;
        if (slot == 6) return R196EnchantmentCatalog.family(stack) == ToolFamily.AXE;
        if (slot == 7) return R196EnchantmentCatalog.family(stack) == ToolFamily.WAR_HAMMER;
        return slot >= 0 && slot < 5;
    }
    private int toolTier(int slot) { return GearMath.materialTier(GearProgression.material(getItem(slot))); }
    private boolean universal() {
        return ForgeRecipes.usesUniversal(this);
    }
    private int failure() {
        int result = GearMath.failurePercent(ExtremeGear.grade(getItem(5)), toolTier(6), toolTier(7));
        if (universal()) result += 50 - (ExtremeGear.grade(getItem(5)) < 4 ? 35 : ExtremeGear.grade(getItem(5)) < 7 ? 55 : 65);
        return Math.clamp(result, 0, 100);
    }
    public boolean canStart() {
        ItemStack target = getItem(5); String material = GearProgression.material(target);
        int grade = ExtremeGear.grade(target);
        return !isGemStation() && !running() && !target.isEmpty() && getItem(8).isEmpty()
                && grade < GearMath.maximumGrade(material) && tier() >= GearMath.minimumTableTier(grade)
                && R196EnchantmentCatalog.family(getItem(6)) == ToolFamily.AXE
                && R196EnchantmentCatalog.family(getItem(7)) == ToolFamily.WAR_HAMMER
                && getItem(6).isDamageableItem() && getItem(7).isDamageableItem() && ForgeRecipes.has(this);
    }
    public void start() {
        Level level = station.getLevel();
        if (level == null || level.isClientSide || running()) return;
        if (!canStart()) { status = 4; setChanged(); return; }
        progress = 0; total = GearMath.forgeTicks(ExtremeGear.grade(getItem(5)), toolTier(6), toolTier(7));
        failAt = 1 + level.random.nextInt(total); doomed = level.random.nextInt(100) < failure();
        status = 1; setChanged();
    }
    public void tick() {
        Level level = station.getLevel();
        if (level == null || level.isClientSide || !running()) return;
        if (++progress >= (doomed ? failAt : total)) finish(!doomed);
        else if (ForgingAnimation.isImpactTick(progress)) {
            level.playSound(null, getBlockPos(), SoundEvents.ANVIL_USE, SoundSource.BLOCKS, .45F,
                    .95F + (progress / ForgingAnimation.CYCLE_TICKS % 3) * .04F);
        }
    }
    private void finish(boolean success) {
        Level level = station.getLevel();
        if (level == null || level.isClientSide) return;
        ItemStack target = getItem(5); int oldGrade = ExtremeGear.grade(target);
        // No reroll after chunk reload: the initial result and failure check tick are saved.
        if (target.isEmpty() || !getItem(8).isEmpty() || !ForgeRecipes.consume(this, true)) { status = 4; total = progress = 0; return; }
        rawWear(getItem(6), GearMath.axeCost(oldGrade) / (success ? 1 : 2));
        rawWear(getItem(7), GearMath.hammerCost(oldGrade) / (success ? 1 : 2));
        if (success) {
            target.set(ExtremeGear.FORGE_GRADE.get(), oldGrade + 1);
            var quality = ForgeRecipes.reward(oldGrade);
            if (quality != null && quality.ordinal() > EquipmentDurability.quality(target).ordinal()) EquipmentDurability.setQuality(target, quality);
            getItems().set(8, target); getItems().set(5, ItemStack.EMPTY); status = 2;
        } else {
            int remaining = Math.max(0, target.getMaxDamage() - target.getDamageValue());
            int retained = Math.round(remaining * (oldGrade < 7 ? .95F : .9F));
            target.setDamageValue(target.getMaxDamage() - retained);
            // Extreme explicitly removes ITE's grade downgrade feedback.
            status = 3;
        }
        level.playSound(null, getBlockPos(), success ? SoundEvents.ANVIL_USE : SoundEvents.ANVIL_BREAK, SoundSource.BLOCKS, 1, 1);
        progress = total = 0; setChanged();
    }
    private static void rawWear(ItemStack stack, int amount) {
        if (stack.isEmpty() || !stack.isDamageableItem()) return;
        long next = (long)stack.getDamageValue() + amount;
        if (next >= stack.getMaxDamage()) stack.shrink(1); else stack.setDamageValue((int)next);
    }
    CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = ContainerHelper.saveAllItems(new CompoundTag(), getItems(), registries);
        tag.putInt("progress", progress); tag.putInt("total", total); tag.putInt("fail_at", failAt);
        tag.putInt("status", status); tag.putBoolean("doomed", doomed);
        return tag;
    }
    void load(CompoundTag tag, HolderLookup.Provider registries) {
        clearContent();
        ContainerHelper.loadAllItems(tag, getItems(), registries);
        progress = Math.max(0, tag.getInt("progress")); total = Math.clamp(tag.getInt("total"), 0, 10000);
        failAt = Math.clamp(tag.getInt("fail_at"), 1, Math.max(1, total)); status = Math.clamp(tag.getInt("status"), 0, 4); doomed = tag.getBoolean("doomed");
        if (status == 1 && (total == 0 || progress > total)) { status = 0; progress = total = 0; }
    }
}
