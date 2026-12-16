package io.github.ningmeng123.modernite.gear;

import com.mojang.authlib.GameProfile;
import io.github.ningmeng123.mite.phantom.PhantomBladeSystem;
import io.github.ningmeng123.mite.progression.GearModifier;
import io.github.ningmeng123.mite.progression.GearProgress;
import io.github.ningmeng123.mite.progression.GearProgression;
import io.github.ningmeng123.mite.progression.GearProgressionEvents;
import io.github.ningmeng123.mite.registry.MitePhantomBlades;
import io.github.ningmeng123.mite.registry.MiteTools;
import io.github.ningmeng123.mite.survival.GrindstoneExperienceAccess;
import io.github.ningmeng123.mite.survival.PlayerExperience;
import io.github.ningmeng123.modernite.enchantment.ExtremeEnchantments;
import io.netty.buffer.Unpooled;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Verify item ownership and payments through the server menu and combat paths. @author NingMeng123 */
@GameTestHolder("modern_ite_weapon_balance")
@PrefixGameTestTemplate(false)
public final class GearInteractionGameTests {
    private static ServerPlayer player(GameTestHelper h, String name) {
        var player = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), name));
        player.setGameMode(GameType.SURVIVAL);
        player.moveTo(h.absolutePos(new BlockPos(1, 2, 1)).getCenter());
        return player;
    }

    @GameTest(template = "gear_empty")
    public static void neutralTargetsAreProtectedUntilHostileToTheBladeOwner(GameTestHelper h) {
        var level = h.getLevel();
        var owner = player(h, "BladeTarget");
        owner.getInventory().setItem(0, new ItemStack(MitePhantomBlades.get("iron")));
        owner.moveTo(h.absolutePos(new BlockPos(1, 2, 1)).atY(level.getMaxBuildHeight() - 8).getCenter());
        var enderman = EntityType.ENDERMAN.create(level);
        enderman.moveTo(owner.position());
        h.assertFalse(PhantomBladeSystem.validTarget(owner, enderman), "A calm enderman is safe");
        enderman.setTarget(owner);
        h.assertTrue(PhantomBladeSystem.validTarget(owner, enderman), "An enderman attacking the owner can be fought");
        var spider = new Spider(EntityType.SPIDER, level) {
            @Override public float getLightLevelDependentMagicValue() { return 1F; }
        };
        spider.moveTo(owner.position());
        h.assertFalse(PhantomBladeSystem.validTarget(owner, spider), "A daylight spider outdoors is safe");
        spider.setTarget(owner);
        h.assertTrue(PhantomBladeSystem.validTarget(owner, spider), "A retaliating spider can be fought");
        spider.setTarget(null);
        h.assertFalse(PhantomBladeSystem.validTarget(owner, spider), "A spider that calms down is safe again");
        var caveSpider = EntityType.CAVE_SPIDER.create(level);
        caveSpider.moveTo(owner.position());
        h.assertTrue(PhantomBladeSystem.validTarget(owner, caveSpider), "The always hostile cave spider stays eligible");
        var piglin = EntityType.PIGLIN.create(level);
        piglin.moveTo(owner.position());
        h.assertFalse(PhantomBladeSystem.validTarget(owner, piglin), "A neutral piglin is safe");
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void experienceRollsAsAnIndependentWeaponModifierUpToRankFive(GameTestHelper h) {
        var modifier = WeaponKillGrowth.EXPERIENCE.getValue();
        var sword = new ItemStack(Items.IRON_SWORD);
        h.assertTrue(GearProgression.modifierCandidates(sword).contains(modifier)
                && modifier.maximumLevel() == 5 && modifier.weight() == 7, "Experience belongs to the weapon pool");
        for (var item : List.of(Items.IRON_PICKAXE, Items.IRON_HELMET, Items.SHIELD, Items.BOW))
            h.assertFalse(GearProgression.modifierCandidates(new ItemStack(item)).contains(modifier),
                    "Non-weapon modifier pools exclude Experience");
        var ranks = new HashMap<ResourceLocation, Integer>();
        for (GearModifier candidate : GearProgression.modifierCandidates(sword))
            ranks.put(candidate.id(), candidate == modifier ? 4 : candidate.maximumLevel(sword));
        sword.set(GearProgression.PROGRESS.get(), new GearProgress(UUID.randomUUID(), 1, 0, ranks, 1));
        GearProgression.award(sword, 10_000_000L, player(h, "RankFive"));
        var restored = ItemStack.parse(h.getLevel().registryAccess(), sword.save(h.getLevel().registryAccess())).orElseThrow();
        h.assertValueEqual(GearProgression.state(restored).affixes().get(modifier.id()), Integer.valueOf(5),
                "A multi-level award rolls the final rank only once and persists it");
        h.assertTrue(GearProgression.modifierCandidates(restored).isEmpty() && !restored.isEnchanted(),
                "The saturated modifier leaves the pool and never writes an enchantment");
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void experiencePaysFivePerRankOnlyForTheCreditedWeapon(GameTestHelper h) {
        var owner = player(h, "Experience");
        var level = h.getLevel();
        var modifier = WeaponKillGrowth.EXPERIENCE.getValue();
        var enchantment = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(
                ResourceKey.create(Registries.ENCHANTMENT, ExtremeEnchantments.key("experience")));
        for (int rank : new int[]{1, 2, 3, 4, 5, 9}) {
            var sword = new ItemStack(Items.IRON_SWORD);
            sword.set(GearProgression.PROGRESS.get(), new GearProgress(UUID.randomUUID(), 5, 0, Map.of(modifier.id(), rank), 1));
            if (rank == 9) sword.enchant(enchantment, 3);
            owner.setItemInHand(InteractionHand.MAIN_HAND, sword);
            var zombie = EntityType.ZOMBIE.create(level);
            zombie.moveTo(owner.position());
            int[] extra = {-1};
            Consumer<LivingExperienceDropEvent> capture = event -> {
                if (event.getEntity() == zombie) extra[0] = event.getDroppedExperience() - event.getOriginalExperience();
            };
            NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, LivingExperienceDropEvent.class, capture);
            try { zombie.hurt(level.damageSources().playerAttack(owner), 1000F); }
            finally { NeoForge.EVENT_BUS.unregister(capture); }
            int ordinaryBonus = rank == 9 ? 4 : 0;
            h.assertValueEqual(extra[0], 5 * Math.min(rank, 5) + ordinaryBonus,
                    "The bounded modifier stacks independently with the ordinary enchantment at rank " + rank);
        }
        var bow = new ItemStack(Items.BOW);
        owner.getInventory().setItem(2, bow);
        var arrow = new Arrow(level, owner, new ItemStack(Items.ARROW), bow);
        GearProgressionEvents.projectile(arrow, bow);
        var victim = EntityType.ZOMBIE.create(level);
        GearProgressionEvents.killed(new LivingDeathEvent(victim, level.damageSources().arrow(arrow, owner)));
        var drop = new LivingExperienceDropEvent(victim, owner, 10);
        GearEvents.weaponExperience(drop);
        h.assertValueEqual(drop.getDroppedExperience(), 10, "Switching to a sword cannot give its bonus to an arrow");
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void weaponCountsOnlyConfirmedMonsterKillsAndKeepsGrowingPastTenThousand(GameTestHelper h) {
        var level = h.getLevel();
        var owner = player(h, "WeaponGrowth");
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        owner.setItemInHand(InteractionHand.MAIN_HAND, sword);
        var attack = level.damageSources().playerAttack(owner);
        EntityType.COW.create(level).hurt(attack, 1000F);
        h.assertValueEqual(WeaponKillGrowth.kills(sword), 0L, "A passive animal grants no kill");
        var canceled = new LivingDeathEvent(EntityType.ZOMBIE.create(level), attack);
        canceled.setCanceled(true);
        GearProgressionEvents.killed(canceled);
        h.assertValueEqual(WeaponKillGrowth.kills(sword), 0L, "A canceled death grants no kill");
        var zombie = EntityType.ZOMBIE.create(level);
        zombie.hurt(attack, 1000F);
        GearProgressionEvents.killed(new LivingDeathEvent(zombie, attack));
        h.assertValueEqual(WeaponKillGrowth.kills(sword), 1L, "A confirmed death counts once");
        int[] reads = {0};
        sword.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            if (attribute.equals(Attributes.ATTACK_DAMAGE) && modifier.id().equals(ExtremeGear.id("weapon_kill_damage"))
                    && modifier.amount() == .0005D) reads[0]++;
        });
        h.assertValueEqual(reads[0], 1, "The first kill adds exactly one fractional damage modifier");
        sword.set(ExtremeGear.WEAPON_KILLS.get(), 9999L);
        EntityType.ZOMBIE.create(level).hurt(attack, 1000F);
        h.assertValueEqual(WeaponKillGrowth.bonus(WeaponKillGrowth.kills(sword)), 5D, "Ten thousand kills add five attack");
        EntityType.ZOMBIE.create(level).hurt(attack, 1000F);
        ItemStack saved = ItemStack.parse(level.registryAccess(), sword.save(level.registryAccess())).orElseThrow();
        h.assertValueEqual(WeaponKillGrowth.bonus(WeaponKillGrowth.kills(saved)), 5.0005D, "Further growth survives saving");
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void bladeEnchantmentsUseTheFiringCoreForIteDamageAndExperience(GameTestHelper h) {
        var level = h.getLevel();
        var owner = player(h, "BladeEnchants");
        var core = new ItemStack(MitePhantomBlades.get("iron"));
        var registry = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        for (var entry : Map.of("crit", 5, "conqueror", 2, "experience", 3).entrySet()) {
            var holder = registry.getHolderOrThrow(ResourceKey.create(Registries.ENCHANTMENT, ExtremeEnchantments.key(entry.getKey())));
            h.assertTrue(io.github.ningmeng123.mite.enchantment.VanillaTableEnchanting.primaryItem(core, holder)
                    && io.github.ningmeng123.mite.enchantment.R196BookAnvil.supportsBook(holder, core),
                    "Blade inherits the sword's ITE enchantment " + entry.getKey());
            core.enchant(holder, entry.getValue());
        }
        owner.getInventory().setItem(3, core);
        var swarm = MitePhantomBlades.SWARM.get().create(level);
        swarm.initialize(owner, PhantomBladeSystem.selected(owner));
        var blade = MitePhantomBlades.PROJECTILE.get().create(level);
        blade.initialize(swarm, owner);
        var target = EntityType.ZOMBIE.create(level);
        target.moveTo(owner.position());
        target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).setBaseValue(0D);
        target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100D);
        target.setHealth(100F);
        blade.launch(target);
        owner.getInventory().setItem(3, new ItemStack(MitePhantomBlades.get("iron")));
        var source = level.damageSources().thrown(blade, owner);
        target.hurt(source, 1F);
        h.assertValueEqual(100F - target.getHealth(), 3.5F, "Crit V applies to the launched blade");
        target.invulnerableTime = 0;
        target.hurt(source, 1F);
        h.assertValueEqual(100F - target.getHealth(), 9F, "Conqueror II adds two on the second hit");
        int[] extra = {-1};
        Consumer<LivingExperienceDropEvent> capture = event -> {
            if (event.getEntity() == target) extra[0] = event.getDroppedExperience() - event.getOriginalExperience();
        };
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, LivingExperienceDropEvent.class, capture);
        try {
            target.invulnerableTime = 0;
            target.hurt(source, 1000F);
        } finally {
            NeoForge.EVENT_BUS.unregister(capture);
        }
        h.assertValueEqual(extra[0], 4, "Experience III uses the blade even after replacing the core");
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void projectileHitsAndKillsUseTheFiringWeaponAfterSwitchingHands(GameTestHelper h) {
        var level = h.getLevel();
        var owner = player(h, "BowGrowth");
        ItemStack bow = new ItemStack(Items.BOW);
        bow.set(ExtremeGear.WEAPON_KILLS.get(), 10000L);
        owner.getInventory().setItem(2, bow);
        var arrow = new Arrow(level, owner, new ItemStack(Items.ARROW), bow);
        GearProgressionEvents.projectile(arrow, bow);
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        owner.setItemInHand(InteractionHand.MAIN_HAND, sword);
        var cow = EntityType.COW.create(level);
        float health = cow.getHealth();
        var hit = level.damageSources().arrow(arrow, owner);
        cow.hurt(hit, 1F);
        h.assertValueEqual(health - cow.getHealth(), 6F, "The fired shot deals its own five bonus damage");
        EntityType.ZOMBIE.create(level).hurt(hit, 1000F);
        h.assertTrue(WeaponKillGrowth.kills(bow) == 10001 && WeaponKillGrowth.kills(sword) == 0,
                "The firing bow gets the kill after switching to a sword");
        var core = new ItemStack(MitePhantomBlades.get("iron"));
        owner.getInventory().setItem(3, core);
        var swarm = MitePhantomBlades.SWARM.get().create(level);
        swarm.initialize(owner, PhantomBladeSystem.selected(owner));
        var blade = MitePhantomBlades.PROJECTILE.get().create(level);
        blade.initialize(swarm, owner);
        var target = EntityType.ZOMBIE.create(level);
        blade.launch(target);
        target.hurt(level.damageSources().thrown(blade, owner), 1000F);
        h.assertTrue(WeaponKillGrowth.kills(core) == 1 && WeaponKillGrowth.kills(sword) == 0,
                "A flying phantom sword awards its hotbar core");
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void grindstoneRemovesOnlyLevelOneAndPricesAllInputEnchantments(GameTestHelper h) {
        var level = h.getLevel();
        var owner = player(h, "GrindLevels");
        PlayerExperience.setTotal(owner, 100000);
        BlockPos pos = h.absolutePos(new BlockPos(1, 1, 1));
        h.setBlock(new BlockPos(1, 1, 1), Blocks.GRINDSTONE);
        var menu = new GrindstoneMenu(4, owner.getInventory(), ContainerLevelAccess.create(level, pos));
        var enchantments = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        var sharp = enchantments.getHolderOrThrow(Enchantments.SHARPNESS);
        var unbreaking = enchantments.getHolderOrThrow(Enchantments.UNBREAKING);
        var curse = enchantments.getHolderOrThrow(Enchantments.VANISHING_CURSE);
        for (var item : new Item[]{Items.IRON_SWORD, Items.ENCHANTED_BOOK}) {
            var input = new ItemStack(item);
            input.enchant(unbreaking, 3);
            input.enchant(curse, 1);
            menu.getSlot(1).set(input.copy());
            h.assertFalse(menu.getSlot(2).hasItem(), "Nothing eligible to remove from this item");
            input.enchant(sharp, 1);
            menu.getSlot(1).set(input);
            var result = menu.getSlot(2).getItem();
            var levels = EnchantmentHelper.getEnchantmentsForCrafting(result);
            h.assertTrue(result.is(item) && levels.getLevel(unbreaking) == 3 && levels.getLevel(curse) == 1
                    && levels.getLevel(sharp) == 0, "Mixed items and stored books keep higher levels and curses");
            int before = owner.totalExperience;
            int cost = ((GrindstoneExperienceAccess)menu).mite$experienceCost();
            h.assertValueEqual(cost, 15000, "Sharpness I, Unbreaking III and Curse of Vanishing I cost 5 x 3 x 1000 points");
            menu.clicked(2, 0, ClickType.PICKUP, owner);
            h.assertTrue(owner.totalExperience == before - cost && menu.getCarried().is(item)
                    && !menu.getSlot(1).hasItem(), "Taking the preview charges the quote once");
            menu.setCarried(ItemStack.EMPTY);
        }
        var book = new ItemStack(Items.ENCHANTED_BOOK);
        book.enchant(sharp, 1);
        menu.getSlot(0).set(book);
        h.assertTrue(menu.getSlot(2).getItem().is(Items.BOOK) && ((GrindstoneExperienceAccess)menu).mite$experienceCost() == 1000,
                "Removing a single level-one enchantment costs 1000 points and yields a plain book");
        var first = new ItemStack(Items.IRON_SWORD);
        first.setDamageValue(40);
        var second = new ItemStack(Items.IRON_SWORD);
        second.enchant(unbreaking, 3);
        menu.getSlot(0).set(first);
        menu.getSlot(1).set(second);
        h.assertTrue(menu.getSlot(2).getItem().getEnchantmentLevel(unbreaking) == 3
                && ((GrindstoneExperienceAccess)menu).mite$experienceCost() == 0, "Repair retains higher enchantments from the second input");
        first.enchant(sharp, 1);
        menu.getSlot(0).set(first);
        h.assertValueEqual(((GrindstoneExperienceAccess)menu).mite$experienceCost(), 8000,
                "Removing Sharpness I while repairing with an Unbreaking III sword costs 4 x 2 x 1000 points");
        menu.getSlot(1).set(ItemStack.EMPTY);
        first.enchant(enchantments.getHolderOrThrow(Enchantments.KNOCKBACK), 1);
        menu.getSlot(0).set(first);
        h.assertValueEqual(((GrindstoneExperienceAccess)menu).mite$experienceCost(), 4000, "Two level-one enchantments cost 2 x 2 x 1000 points");
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void grindstoneSynchronizesLargeFeesAndRequiresTheQuotedPoints(GameTestHelper h) {
        var owner = player(h, "GrindFee");
        var pos = new BlockPos(1, 1, 1);
        h.setBlock(pos, Blocks.GRINDSTONE);
        var menu = new GrindstoneMenu(4, owner.getInventory(), ContainerLevelAccess.create(h.getLevel(), h.absolutePos(pos)));
        var remote = new GrindstoneMenu(4, owner.getInventory());
        menu.addSlotListener(new ContainerListener() {
            @Override public void slotChanged(AbstractContainerMenu source, int slot, ItemStack stack) {}
            @Override public void dataChanged(AbstractContainerMenu source, int index, int value) {
                var bytes = new FriendlyByteBuf(Unpooled.buffer());
                try {
                    var codec = ClientboundContainerSetDataPacket.STREAM_CODEC;
                    codec.encode(bytes, new ClientboundContainerSetDataPacket(source.containerId, index, value));
                    var packet = codec.decode(bytes);
                    remote.setData(packet.getId(), packet.getValue());
                } finally {
                    bytes.release();
                }
            }
        });
        var enchantments = h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        var sword = new ItemStack(MiteTools.get("adamantium_sword"));
        sword.enchant(enchantments.getHolderOrThrow(Enchantments.SHARPNESS), 5);
        sword.enchant(enchantments.getHolderOrThrow(Enchantments.UNBREAKING), 3);
        sword.enchant(enchantments.getHolderOrThrow(Enchantments.LOOTING), 3);
        sword.enchant(enchantments.getHolderOrThrow(Enchantments.FIRE_ASPECT), 2);
        sword.enchant(enchantments.getHolderOrThrow(Enchantments.KNOCKBACK), 1);
        PlayerExperience.setTotal(owner, 69999);
        menu.getSlot(0).set(sword);
        var displayed = (GrindstoneExperienceAccess)remote;
        h.assertValueEqual(displayed.mite$experienceCost(), 70000, "The tooltip receives all 14 x 5 x 1000 points over the menu channel");
        h.assertFalse(displayed.mite$canTake(owner), "The synchronized quote requires the full point balance");
        menu.clicked(2, 0, ClickType.PICKUP, owner);
        menu.clicked(2, 0, ClickType.QUICK_MOVE, owner);
        h.assertTrue(ItemStack.matches(menu.getSlot(0).getItem(), sword) && menu.getCarried().isEmpty()
                && owner.getInventory().countItem(sword.getItem()) == 0 && owner.totalExperience == 69999,
                "Normal and shift clicks preserve the input and balance when one point short");
        PlayerExperience.setTotal(owner, 70000);
        menu.clicked(2, 0, ClickType.QUICK_MOVE, owner);
        h.assertTrue(owner.totalExperience == 0 && !menu.getSlot(0).hasItem() && owner.getInventory().countItem(sword.getItem()) == 1,
                "Shift-click takes one result and spends the exact displayed fee");
        h.assertValueEqual(displayed.mite$experienceCost(), -1, "The synchronized quote clears when the input is consumed");
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void oldStationContentsCanBeClaimedOnlyOnce(GameTestHelper h) {
        var level = h.getLevel();
        var owner = player(h, "OldStation");
        var pos = h.absolutePos(new BlockPos(1, 1, 1));
        level.setBlockAndUpdate(pos, ExtremeGear.GEM_SETTING.get().defaultBlockState());
        var station = (GearStationEntity)level.getBlockEntity(pos);
        var oldItems = NonNullList.withSize(9, ItemStack.EMPTY);
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.set(ExtremeGear.SOCKETS.get(), GemSockets.EMPTY.with(0, 1));
        oldItems.set(0, sword);
        station.loadWithComponents(ContainerHelper.saveAllItems(new CompoundTag(), oldItems, level.registryAccess()), level.registryAccess());
        var first = station.createMenu(1, owner.getInventory(), owner);
        h.assertTrue(ItemStack.matches(first.getSlot(0).getItem(), sword) && first.getSlot(1).hasItem(),
                "A saved shared station hands its real item and projected socket to its first viewer");
        h.assertTrue(!station.saveWithoutMetadata(level.registryAccess()).contains("Items")
                        && !station.createMenu(2, owner.getInventory(), owner).getSlot(0).hasItem(),
                "The claimed inventory is absent from both a second menu and the next block save");
        first.removed(owner);
        h.assertValueEqual(owner.getInventory().countItem(Items.IRON_SWORD), 1, "A migrated item returns to its viewer once");
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void emptyHandsCanMineAndRecoverEveryGearStation(GameTestHelper h) {
        var level = h.getLevel();
        var player = player(h, "GearMining");
        player.setOnGround(true);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        var pos = h.absolutePos(new BlockPos(2, 2, 2));
        level.setBlockAndUpdate(pos, Blocks.CRAFTING_TABLE.defaultBlockState());
        float reference = level.getBlockState(pos).getDestroyProgress(player, level, pos);
        h.assertTrue(reference > 0F, "An empty hand can mine a crafting table");
        for (int tier = -1; tier < ExtremeGear.FORGES.size(); tier++) {
            var block = tier < 0 ? ExtremeGear.GEM_SETTING.get() : ExtremeGear.FORGES.get(tier).get();
            level.setBlockAndUpdate(pos, block.defaultBlockState());
            var state = level.getBlockState(pos);
            h.assertValueEqual(state.getDestroyProgress(player, level, pos), reference,
                    "Bare hands mine " + block + " at the same rate as a crafting table");
            h.assertTrue(player.gameMode.destroyBlock(pos) && level.getBlockState(pos).isAir(),
                    "Survival mining removes " + block);
            int drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1)).stream()
                    .filter(entity -> entity.getItem().is(block.asItem())).mapToInt(entity -> entity.getItem().getCount()).sum();
            h.assertValueEqual(drops, 1, "Mining returns one " + block);
        }
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void twoPlayersUseTheSameStationsAndRecoverOnlyTheirOwnItems(GameTestHelper h) {
        var level = h.getLevel();
        var first = player(h, "GearFirst");
        var second = player(h, "GearSecond");
        var pos = h.absolutePos(new BlockPos(1, 1, 1));
        level.setBlockAndUpdate(pos, ExtremeGear.GEM_SETTING.get().defaultBlockState());
        var station = (GearStationEntity)level.getBlockEntity(pos);
        var a = (GearStationMenu)station.createMenu(1, first.getInventory(), first);
        var b = (GearStationMenu)station.createMenu(2, second.getInventory(), second);
        a.getSlot(0).set(new ItemStack(Items.IRON_SWORD));
        a.getSlot(1).set(ExtremeGear.gem(GemType.DAMAGE, 3));
        h.assertTrue(!b.getSlot(0).hasItem() && !b.getSlot(1).hasItem(), "Another viewer sees neither the sword nor its sockets");
        b.getSlot(0).set(new ItemStack(Items.IRON_BOOTS));
        a.removed(first);
        h.assertTrue(first.getInventory().countItem(Items.IRON_SWORD) == 1 && first.getInventory().countItem(ExtremeGear.gem(GemType.DAMAGE, 3).getItem()) == 0
                && first.getInventory().items.stream().anyMatch(s -> ExtremeGear.rank(s, GemType.DAMAGE) == 3)
                && b.getSlot(0).getItem().is(Items.IRON_BOOTS), "Closing returns one socketed item and leaves the second viewer's boots in place");
        level.setBlockAndUpdate(pos, ExtremeGear.FORGES.get(3).get().defaultBlockState());
        h.assertFalse(b.stillValid(second), "Replacing the block invalidates the former menu");
        b.removed(second);
        h.assertValueEqual(second.getInventory().countItem(Items.IRON_BOOTS), 1, "The second owner recovers the boots after removal");
        station = (GearStationEntity)level.getBlockEntity(pos);
        a = (GearStationMenu)station.createMenu(3, first.getInventory(), first);
        b = (GearStationMenu)station.createMenu(4, second.getInventory(), second);
        prepareForge(a, Items.IRON_SWORD);
        first.containerMenu = a;
        h.assertTrue(a.clickMenuButton(first, 0) && a.locked() && !b.locked() && !b.getSlot(5).hasItem(), "Only the owner's forge locks");
        prepareForge(b, Items.IRON_PICKAXE);
        second.containerMenu = b;
        h.assertTrue(b.clickMenuButton(second, 0) && b.locked(), "The second owner starts a separate operation at the same block");
        var secondWork = (GearStationInventory)b.getSlot(0).container;
        var saved = secondWork.save(level.registryAccess());
        saved.putBoolean("doomed", false);
        secondWork.load(saved, level.registryAccess());
        GearEvents.tickStation(new PlayerTickEvent.Post(first));
        h.assertTrue((a.data.get(1) == 1 || !a.locked()) && b.data.get(1) == 0, "Only the active operation advances");
        a.removed(first);
        first.containerMenu = first.inventoryMenu;
        h.assertTrue(first.getInventory().countItem(Items.IRON_SWORD) == 2 && first.getInventory().countItem(MiteTools.get("vibranium_axe")) == 1,
                "Closing a working forge returns the equipment and tools once");
        int duration = b.data.get(2);
        for (int tick = 0; tick < duration; tick++) GearEvents.tickStation(new PlayerTickEvent.Post(second));
        h.assertTrue(b.getSlot(8).getItem().is(Items.IRON_PICKAXE) && ExtremeGear.grade(b.getSlot(8).getItem()) == 1,
                "The second owner's forge completes independently after the first owner closes");
        b.removed(second);
        second.containerMenu = second.inventoryMenu;
        h.assertTrue(second.getInventory().countItem(Items.IRON_PICKAXE) == 1 && second.getInventory().countItem(Items.GOLD_INGOT) == 0,
                "The second owner takes exactly one paid result");
        var reopened = station.createMenu(5, first.getInventory(), first);
        h.assertTrue(!reopened.getSlot(0).hasItem() && !reopened.getSlot(5).hasItem(), "Reopening starts with empty slots");
        h.succeed();
    }

    private static void prepareForge(GearStationMenu menu, Item equipment) {
        menu.getSlot(0).set(new ItemStack(Items.GOLD_INGOT));
        menu.getSlot(1).set(new ItemStack(Items.IRON_INGOT));
        menu.getSlot(2).set(new ItemStack(ExtremeGear.STONES.getFirst().get()));
        menu.getSlot(5).set(new ItemStack(equipment));
        menu.getSlot(6).set(new ItemStack(MiteTools.get("vibranium_axe")));
        menu.getSlot(7).set(new ItemStack(MiteTools.get("vibranium_war_hammer")));
    }
}
