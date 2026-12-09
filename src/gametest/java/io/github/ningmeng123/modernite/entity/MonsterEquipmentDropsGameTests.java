package io.github.ningmeng123.modernite.entity;

import io.github.ningmeng123.mite.entity.MobEquipmentDrops;
import io.github.ningmeng123.mite.entity.MobKind;
import io.github.ningmeng123.mite.entity.R196MobEquipment;
import io.github.ningmeng123.mite.entity.R196Skeleton;
import io.github.ningmeng123.mite.registry.MiteMobs;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Natural equipment limits and guaranteed pickup returns through actual monster deaths. @author NingMeng123 */
@GameTestHolder("modern_ite")
@PrefixGameTestTemplate(false)
public final class MonsterEquipmentDropsGameTests {
    private MonsterEquipmentDropsGameTests() {}

    private static ItemStack stack(String id) { return new ItemStack(R196MobEquipment.item(id)); }

    @GameTest(template = "gear_empty")
    public static void naturalMonsterEquipmentUsesFourAllowedMaterials(GameTestHelper h) {
        var monster = EntityType.ZOMBIE.create(h.getLevel());
        var passive = EntityType.COW.create(h.getLevel());
        for (String id : new String[]{"mite:rusted_iron_sword", "mite:rusted_iron_chain_helmet", "mite:rusted_iron_shield",
                "minecraft:leather_chestplate", "minecraft:bow", "modern_ite:crossbow", "mite:wooden_cudgel",
                "mite:flint_knife", "mite:fishing_rod_flint_hook", "mite:carrot_on_a_stick_flint_hook", "mite:mithril_ingot"}) {
            h.assertTrue(MobEquipmentDrops.canDrop(monster, 1F, stack(id)), "Eligible natural drop: " + id);
        }
        for (String id : new String[]{"mite:copper_sword", "modern_ite:club_silver", "minecraft:golden_helmet",
                "minecraft:shield", "minecraft:chainmail_boots", "mite:ancient_metal_bow", "mite:mithril_pickaxe",
                "mite:adamantium_helmet", "mite:vibranium_war_hammer", "minecraft:stone_sword", "mite:obsidian_knife",
                "minecraft:diamond_helmet", "minecraft:netherite_sword", "minecraft:trident", "minecraft:iron_door"}) {
            var gear = stack(id);
            gear.set(DataComponents.CUSTOM_NAME, Component.literal("rusted iron"));
            h.assertTrue(!MobEquipmentDrops.canDrop(monster, 1F, gear), "Ineligible natural equipment: " + id);
            h.assertTrue(MobEquipmentDrops.canDrop(monster, 2F, gear), "Guaranteed pickup return: " + id);
            h.assertTrue(MobEquipmentDrops.canDrop(passive, 1F, gear), "Passive mob equipment: " + id);
        }
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void monsterDeathReturnsPickedUpWeaponAlongsideOrdinaryLoot(GameTestHelper h) {
        var lord = ExtremeMobs.type(ExtremeKind.ZOMBIE_LORD).create(h.getLevel());
        MobAbilities.initialize(lord, (ExtremeMob) lord);
        var naturalHelmet = lord.getItemBySlot(EquipmentSlot.HEAD).getItem();
        h.assertTrue(naturalHelmet == R196MobEquipment.item("mite:vibranium_helmet"), "The lord wears its natural vibranium helmet");
        lord.setDropChance(EquipmentSlot.HEAD, 1F);
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var weapon = stack("mite:vibranium_war_hammer");
        weapon.set(DataComponents.CUSTOM_NAME, Component.literal("Player's hammer"));
        weapon.setDamageValue(27);
        lord.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        h.assertTrue(!lord.equipItemIfPossible(weapon.copy()).isEmpty(), "The lord picks up the player's hammer");
        var drops = deathDrops(lord, lord.damageSources().playerAttack(player));
        h.assertTrue(drops.stream().filter(stack -> ItemStack.matches(stack, weapon)).count() == 1,
                "Death returns the picked-up weapon once with its name and wear");
        h.assertTrue(drops.stream().noneMatch(stack -> stack.is(naturalHelmet)), "The natural helmet is excluded");
        h.assertTrue(drops.stream().anyMatch(stack -> stack.is(Items.DIAMOND)), "The lord still awards diamonds");
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void environmentalDeathReturnsSavedArmorAndStowedWeaponOnce(GameTestHelper h) {
        var guardian = (R196Skeleton) MiteMobs.type(MobKind.LONGDEAD_GUARDIAN).create(h.getLevel());
        var bow = stack("mite:ancient_metal_bow");
        bow.setDamageValue(17);
        h.assertTrue(!guardian.equipItemIfPossible(bow.copy()).isEmpty(), "The guardian picks up the bow");
        guardian.swapHeldItemWithStowed();
        var armor = stack("mite:adamantium_chestplate");
        armor.enchant(h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(Enchantments.VANISHING_CURSE), 1);
        // Guardians only accept bows and daggers in subtype zero. Use a melee subtype for the armor pickup.
        guardian.setSkeletonType(2);
        h.assertTrue(!guardian.equipItemIfPossible(armor.copy()).isEmpty(), "The guardian picks up the chestplate");
        var saved = new CompoundTag();
        guardian.saveWithoutId(saved);
        guardian.discard();
        var loaded = (R196Skeleton) MiteMobs.type(MobKind.LONGDEAD_GUARDIAN).create(h.getLevel());
        loaded.load(saved);
        h.assertTrue(ItemStack.matches(loaded.getItemBySlot(EquipmentSlot.CHEST), armor)
                && ItemStack.matches(loaded.stowedItem(), bow), "Both pickups survive a reload in their own slots");
        var drops = deathDrops(loaded, loaded.damageSources().genericKill());
        for (ItemStack pickup : List.of(bow, armor)) {
            h.assertTrue(drops.stream().filter(stack -> ItemStack.matches(stack, pickup)).count() == 1,
                    "Environmental death returns the original pickup exactly once: " + pickup);
        }
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void mirrorRefreshPreservesPickedUpArmor(GameTestHelper h) {
        var mirror = ExtremeMobs.type(ExtremeKind.MIRROR_ZOMBIE).create(h.getLevel());
        var state = (ExtremeMob) mirror;
        MobAbilities.initialize(mirror, state);
        var armor = stack("mite:copper_chestplate");
        h.assertTrue(!mirror.equipItemIfPossible(armor.copy()).isEmpty(), "The mirror picks up the chestplate");
        var target = h.makeMockPlayer(GameType.SURVIVAL);
        target.setItemSlot(EquipmentSlot.CHEST, stack("mite:vibranium_chestplate"));
        mirror.setTarget(target);
        state.extremeMemory().clock = 19;
        MobAbilities.tick(mirror, state);
        h.assertTrue(state.extremeMemory().mirrored && ItemStack.matches(mirror.getItemBySlot(EquipmentSlot.CHEST), armor),
                "The mirror keeps the actual pickup while copying the target");
        var drops = deathDrops(mirror, mirror.damageSources().genericKill());
        h.assertTrue(drops.stream().filter(stack -> ItemStack.matches(stack, armor)).count() == 1,
                "The acquired armor returns exactly once after a mirror refresh");
        h.succeed();
    }

    private static List<ItemStack> deathDrops(Mob mob, DamageSource damage) {
        var drops = new ArrayList<ItemStack>();
        Consumer<LivingDropsEvent> observe = event -> {
            if (event.getEntity() != mob) return;
            event.getDrops().forEach(drop -> drops.add(drop.getItem().copy()));
            event.setCanceled(true);
        };
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, LivingDropsEvent.class, observe);
        try {
            mob.setHealth(1);
            mob.hurt(damage, Float.MAX_VALUE);
            return drops;
        } finally {
            NeoForge.EVENT_BUS.unregister(observe);
            mob.discard();
        }
    }
}
