package io.github.ningmeng123.modernite.gear;

import com.mojang.authlib.GameProfile;
import io.github.ningmeng123.mite.enchantment.R196BookAnvil;
import io.github.ningmeng123.mite.enchantment.R196EnchantmentCatalog;
import io.github.ningmeng123.mite.enchantment.SourceEnchantmentCombat;
import io.github.ningmeng123.mite.enchantment.VanillaTableEnchanting;
import io.github.ningmeng123.mite.progression.GearModifier;
import io.github.ningmeng123.mite.progression.GearProgress;
import io.github.ningmeng123.mite.progression.GearProgression;
import io.github.ningmeng123.mite.registry.MiteTools;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Exercise installed ITE and LH growth and enchantment rules. @author NingMeng123 */
@GameTestHolder("modern_ite_weapon_balance")
@PrefixGameTestTemplate(false)
public final class LegacyGearGameTests {
    private static final List<GearModifier> PROTECTIONS = List.of(GearModifier.ARMOR_PROTECTION,
            GearModifier.ARMOR_FIRE_PROTECTION, GearModifier.ARMOR_EXPLOSION_PROTECTION,
            GearModifier.ARMOR_PROJECTILE_PROTECTION);

    private static FakePlayer player(GameTestHelper h) {
        var player = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), "Thorns"));
        player.setGameMode(GameType.SURVIVAL);
        return player;
    }

    private static ItemStack armor(Item item, int rank) {
        var stack = new ItemStack(item);
        stack.set(GearProgression.PROGRESS.get(), new GearProgress(UUID.randomUUID(), rank, 0,
                Map.of(ArmorThorns.THORNS.getValue().id(), rank), 1));
        return stack;
    }

    @GameTest(template = "gear_empty")
    public static void thornsUsesTheProtectionPoolAndPersistsThroughLevelUps(GameTestHelper h) {
        var thorns = ArmorThorns.THORNS.getValue();
        h.assertTrue(thorns.weight() == 7 && thorns.maximumLevel() == 5 && thorns.rankCeiling() == 5,
                "LH Thorns uses weight seven and the rank-five ceiling");
        for (Item item : List.of(Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS)) {
            var stack = new ItemStack(item);
            h.assertTrue(GearProgression.modifierCandidates(stack).contains(thorns), "All armor slots can roll Thorns");
            var withThorns = GearModifier.candidates(stack, Map.of(thorns.id(), 1));
            h.assertTrue(withThorns.contains(thorns), "Thorns remains eligible for an upgrade");
            for (var protection : PROTECTIONS) {
                h.assertFalse(withThorns.contains(protection), "A new Thorns roll excludes " + protection);
                h.assertFalse(GearModifier.candidates(stack, Map.of(protection.id(), 1)).contains(thorns),
                        protection + " excludes Thorns during the same award");
            }
        }
        for (Item item : List.of(Items.IRON_SWORD, Items.IRON_PICKAXE, Items.SHIELD, Items.BOW))
            h.assertFalse(thorns.applies(new ItemStack(item)), "Thorns is restricted to armor");
        var chest = armor(Items.IRON_CHESTPLATE, 4);
        var ranks = new HashMap<>(GearProgression.state(chest).affixes());
        for (var candidate : GearProgression.modifierCandidates(chest))
            if (candidate != thorns) ranks.put(candidate.id(), candidate.maximumLevel(chest));
        chest.set(GearProgression.PROGRESS.get(), new GearProgress(UUID.randomUUID(), 4, 0, ranks, 1));
        GearProgression.award(chest, 10_000_000L, player(h));
        var access = h.getLevel().registryAccess();
        var restored = ItemStack.parse(access, chest.save(access)).orElseThrow();
        h.assertTrue(GearProgression.state(restored).affixes().get(thorns.id()) == 5
                && GearProgression.modifierCandidates(restored).isEmpty() && !restored.isEnchanted(),
                "A multi-level award rolls the final rank once without writing an ordinary enchantment");
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void growthThornsReflectsMeleeOnlyAndWearsEachContributingPiece(GameTestHelper h) {
        var defender = player(h);
        var attacker = EntityType.COW.create(h.getLevel());
        var chest = armor(Items.IRON_CHESTPLATE, 2);
        var boots = armor(Items.IRON_BOOTS, 9);
        var helmet = new ItemStack(Items.IRON_HELMET);
        defender.setItemSlot(EquipmentSlot.CHEST, chest);
        defender.setItemSlot(EquipmentSlot.FEET, boots);
        defender.setItemSlot(EquipmentSlot.HEAD, helmet);
        float before = attacker.getHealth();
        var source = attacker.damageSources().mobAttack(attacker);
        SourceEnchantmentCombat.thorns(attacker, defender, attacker.getRandom());
        SourceEnchantmentCombat.melee(attacker, defender, source, 1F, () -> false);
        h.assertTrue(attacker.getHealth() == before && boots.getDamageValue() == 0 && chest.getDamageValue() == 0,
                "Ranged Thorns checks and rejected melee hits cannot activate growth Thorns");
        SourceEnchantmentCombat.melee(attacker, defender, source, 1F, () -> {
            defender.setHealth(defender.getHealth() - 1);
            return true;
        });
        h.assertValueEqual(before - attacker.getHealth(), 7F, "Each piece adds its own capped rank to the same hit");
        h.assertTrue(chest.getDamageValue() == 3 && boots.getDamageValue() == 3 && helmet.getDamageValue() == 0,
                "Exactly the two participating pieces pay their own wear");
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void ordinaryAndGrowthThornsStackOnThePlayerAttackPath(GameTestHelper h) {
        var attacker = h.makeMockPlayer(GameType.SURVIVAL);
        var defender = EntityType.COW.create(h.getLevel());
        var chest = armor(Items.IRON_CHESTPLATE, 1);
        chest.enchant(h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(Enchantments.THORNS), 5);
        defender.setItemSlot(EquipmentSlot.CHEST, chest);
        float before = attacker.getHealth();
        // The first float is below 0.15. Predict the ordinary damage independently.
        var rolls = RandomSource.create(4096L);
        h.assertTrue(rolls.nextFloat() < .15F, "Seed must trigger ordinary Thorns");
        int ordinary = 1 + rolls.nextInt(4);
        attacker.getRandom().setSeed(4096L);
        SourceEnchantmentCombat.melee(attacker, defender, attacker.damageSources().playerAttack(attacker), 1F, () -> {
            defender.setHealth(defender.getHealth() - 1);
            return true;
        });
        h.assertValueEqual(before - attacker.getHealth(), 1F + ordinary, "Both Thorns sources contribute to one hit");
        h.assertValueEqual(chest.getDamageValue(), 6, "Ordinary and growth Thorns each spend three durability");
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void nativeMeleeReflectsOnceAndCountsTheResponsibleMobOnce(GameTestHelper h) {
        var attacker = h.makeMockPlayer(GameType.SURVIVAL);
        var defender = EntityType.COW.create(h.getLevel());
        attacker.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        attacker.setItemSlot(EquipmentSlot.HEAD, armor(Items.IRON_HELMET, 4));
        attacker.getAttribute(Attributes.ATTACK_SPEED).setBaseValue(1024D);
        defender.setItemSlot(EquipmentSlot.FEET, armor(Items.IRON_BOOTS, 2));
        defender.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        defender.moveTo(attacker.getX() + 1, attacker.getY(), attacker.getZ());
        float before = attacker.getHealth();
        attacker.attack(defender);
        h.assertTrue(defender.getHealth() < defender.getMaxHealth() && attacker.getHealth() < before,
                "The actual player attack damages the target and triggers the defender's reflection");
        h.assertTrue(defender.getItemBySlot(EquipmentSlot.FEET).getDamageValue() >= 3
                && attacker.getItemBySlot(EquipmentSlot.HEAD).getDamageValue() < 3,
                "Reflected damage does not activate a second reflection");
        h.assertValueEqual(attacker.getPersistentData().getCompound("modern_ite:stepped_mobs_v1")
                .getInt(defender.getStringUUID()), 1, "One reflection counts once for the mob that owns it");
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void sourceWeaponAndPickaxeFamiliesKeepTheirGrowthPools(GameTestHelper h) {
        var weapons = Set.of(GearModifier.TOOL_DAMAGE, GearModifier.TOOL_DEMON_POWER, GearModifier.TOOL_SLOWDOWN,
                GearModifier.TOOL_DURABILITY, WeaponKillGrowth.EXPERIENCE.getValue());
        for (String metal : List.of("copper", "silver", "gold", "iron", "ancient_metal", "mithril", "adamantium", "vibranium")) {
            var club = new ItemStack(MiteTools.get("modern_ite:club_" + metal));
            h.assertValueEqual(Set.copyOf(GearProgression.modifierCandidates(club)), weapons, metal + " club rolls weapon modifiers");
            checkEnchantments(h, club, "modern_ite:conqueror");
        }
        for (var item : List.of(Items.WOODEN_SWORD, MiteTools.get("wooden_cudgel"))) {
            var wood = new ItemStack(item);
            h.assertFalse(GearModifier.isWeapon(wood) || R196EnchantmentCatalog.supported("conqueror", wood),
                    "The metal club exception excludes wooden clubs");
        }
        var hammer = new ItemStack(MiteTools.get("iron_war_hammer"));
        var pool = GearProgression.modifierCandidates(hammer);
        h.assertTrue(pool.containsAll(weapons) && pool.contains(GearModifier.TOOL_GEOLOGY)
                && pool.size() == weapons.size() + 1, "War hammers keep weapon growth and gain Geology");
        h.assertFalse(GearModifier.TOOL_GEOLOGY.applies(new ItemStack(MiteTools.get("iron_mattock"))),
                "Mattocks still use shovel growth");
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void inheritedEnchantmentTargetsMatchTheTableAnvilAndItemTags(GameTestHelper h) {
        for (var tool : MiteTools.definitions()) {
            var stack = new ItemStack(MiteTools.get(tool.id()));
            switch (tool.family()) {
                case DAGGER, KNIFE -> checkEnchantments(h, stack, "modern_ite:crit", "modern_ite:conqueror", "mite:disarming");
                case HATCHET, BATTLE_AXE -> checkEnchantments(h, stack, "modern_ite:beheading");
                case WAR_HAMMER -> checkEnchantments(h, stack, "minecraft:efficiency", "minecraft:fortune",
                        "minecraft:silk_touch", "mite:piercing");
                case MATTOCK -> checkEnchantments(h, stack, "minecraft:fortune", "minecraft:silk_touch", "modern_ite:plucking");
            }
        }
        for (String metal : List.of("iron", "ancient_metal", "mithril", "adamantium"))
            checkEnchantments(h, new ItemStack(MiteTools.get("modern_ite:" + metal + "_knife")),
                    "modern_ite:crit", "modern_ite:conqueror", "mite:disarming");
        h.assertFalse(R196EnchantmentCatalog.supported("minecraft:piercing", new ItemStack(MiteTools.get("iron_war_hammer"))),
                "Crossbow Piercing is distinct from the MITE armor piercing enchantment");
        h.assertFalse(R196EnchantmentCatalog.compatible("silk_touch", "chain")
                || R196EnchantmentCatalog.compatible("modern_ite:chain", "minecraft:silk_touch"),
                "Chain still conflicts with Silk Touch using either source or registry identifiers");
        h.succeed();
    }

    private static void checkEnchantments(GameTestHelper h, ItemStack stack, String... ids) {
        for (String id : ids) {
            var key = ResourceLocation.parse(id);
            var holder = h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                    .getHolderOrThrow(ResourceKey.create(Registries.ENCHANTMENT, key));
            String label = BuiltInRegistries.ITEM.getKey(stack.getItem()) + " / " + id;
            h.assertTrue(holder.value().canEnchant(stack), "Registered item tag supports " + label);
            h.assertTrue(R196EnchantmentCatalog.supported(key.getPath(), stack) && R196BookAnvil.supportsBook(holder, stack),
                    "Source and anvil rules support " + label);
            h.assertTrue(VanillaTableEnchanting.primaryItem(stack, holder), "Table accepts " + label);
            if (stack.is(MiteTools.get("iron_war_hammer")) || stack.is(MiteTools.get("modern_ite:club_iron")))
                h.assertFalse(VanillaTableEnchanting.select(stack, 30, RandomSource.create(2), List.of(holder), 100).isEmpty(),
                        "Table selection rolls " + label);
        }
    }
}
