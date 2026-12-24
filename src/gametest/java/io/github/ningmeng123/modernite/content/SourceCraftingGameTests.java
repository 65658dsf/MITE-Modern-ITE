package io.github.ningmeng123.modernite.content;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import io.github.ningmeng123.mite.campfire.CampfireController;
import io.github.ningmeng123.mite.crafting.CraftingQuality;
import io.github.ningmeng123.mite.crafting.MaterialUpgradeRequirements;
import io.github.ningmeng123.mite.crafting.StackBatchShapelessRecipe;
import io.github.ningmeng123.mite.crafting.TimedCraftingController;
import io.github.ningmeng123.mite.crafting.TimedCraftingRecipes;
import io.github.ningmeng123.mite.crafting.TimedCraftingRules;
import io.github.ningmeng123.mite.crafting.WorkbenchRules;
import io.github.ningmeng123.mite.integration.jei.WorkbenchJeiRecipes;
import io.github.ningmeng123.mite.phantom.PhantomBladeRecipe;
import io.github.ningmeng123.mite.registry.MiteMetalBlocks;
import io.github.ningmeng123.mite.registry.MitePhantomBlades;
import io.github.ningmeng123.mite.registry.MiteItems;
import io.github.ningmeng123.mite.registry.MiteArmorContent;
import io.github.ningmeng123.mite.registry.MiteWorkbenches;
import io.github.ningmeng123.mite.registry.StackingRecipeSerializers;
import io.github.ningmeng123.mite.progression.GearModifier;
import io.github.ningmeng123.mite.progression.GearProgress;
import io.github.ningmeng123.mite.progression.GearProgression;
import io.github.ningmeng123.mite.survival.PlayerExperience;
import io.github.ningmeng123.modernite.gear.ExtremeGear;
import io.github.ningmeng123.modernite.gear.ProtectionTomeRecipe;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** Real recipe lookup, click modes, completion boundaries and redstone manufacturing. @author NingMeng123 */
@GameTestHolder("modern_ite_crafting")
@PrefixGameTestTemplate(false)
public final class SourceCraftingGameTests {
    private SourceCraftingGameTests() {}

    private static final Map<String, Integer> FIRESTARTERS = Map.of(
            "ancient_metal", 32, "mithril", 128, "adamantium", 512, "vibranium", 1024);

    @GameTest(template = "gear_empty")
    public static void metalFirestartersUseOneNuggetAndWholeFlintAtTheCorrectWorkbench(GameTestHelper h) {
        var level = h.getLevel();
        var pages = WorkbenchJeiRecipes.index(level).recipes();
        h.assertValueEqual(new ItemStack(Items.FLINT_AND_STEEL).getMaxDamage(), 16, "The base iron item keeps R196 durability");
        h.assertValueEqual(ExtremeContent.ITEM_ENTRIES.keySet().stream().filter(id -> id.endsWith("_flint_and_steel")).count(),
                4L, "Only the four metals above iron have new items");
        try (Session session = new Session(h, true)) {
            for (var tier : FIRESTARTERS.entrySet()) {
                String metal = tier.getKey();
                var id = ExtremeContent.id(metal + "_flint_and_steel");
                Item tool = BuiltInRegistries.ITEM.getOptional(id).orElseThrow();
                Item nugget = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("mite:" + metal + "_nugget")).orElseThrow();
                var stack = new ItemStack(tool);
                h.assertTrue(stack.getMaxStackSize() == 1 && stack.getMaxDamage() == tier.getValue(), "Full durability for " + id);
                h.assertTrue(stack.is(ItemTags.CREEPER_IGNITERS) && stack.is(Tags.Items.TOOLS_IGNITER)
                        && stack.is(ItemTags.DURABILITY_ENCHANTABLE), "Ignition and durability tags for " + id);
                h.assertTrue(DispenserBlock.DISPENSER_REGISTRY.get(tool) == DispenserBlock.DISPENSER_REGISTRY.get(Items.FLINT_AND_STEEL),
                        "The dispenser reuses the native ignition behavior for " + id);
                var rule = TimedCraftingRecipes.get(id);
                h.assertValueEqual(rule.requiredBench(), metal, "Minimum workbench for " + id);
                h.assertValueEqual(rule.difficulty(), 100F + WorkbenchRules.materialCapacity(metal) * 100F / 9F,
                        "The batch costs a whole flint and one ninth of an ingot for " + id);
                h.assertFalse(WorkbenchRules.allows(session.player.inventoryMenu, stack), "No inventory crafting for " + id);
                for (var bench : MiteWorkbenches.TABLES.entrySet()) {
                    session.clear();
                    level.setBlockAndUpdate(session.table, bench.getValue().get().defaultBlockState());
                    session.grid.setItem(0, new ItemStack(nugget));
                    session.grid.setItem(4, new ItemStack(Items.FLINT));
                    session.menu.slotsChanged(session.grid);
                    boolean allowed = WorkbenchRules.materialCapacity(bench.getKey()) >= rule.requiredCapacity();
                    h.assertValueEqual(session.menu.getSlot(0).getItem().is(tool), allowed, "Preview on " + bench.getKey() + " for " + id);
                    h.assertValueEqual(pages.stream().anyMatch(page -> page.source().id().equals(id)
                            && page.workstationId().equals(bench.getValue().getId().toString()) && page.output().is(tool)),
                            allowed, "JEI follows the same workbench gate for " + id);
                    if (!allowed) {
                        h.assertFalse(TimedCraftingController.start(session.player, session.menu), "A weak table cannot start " + id);
                    } else if (bench.getKey().equals(metal)) {
                        session.menu.clicked(0, 0, ClickType.PICKUP, session.player);
                        session.finishBatch(0, tool, 1);
                        h.assertTrue(session.grid.isEmpty(), "Exactly one of each ingredient is consumed for " + id);
                    }
                }
            }
        }
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void metalFirestartersPayOnlyForSuccessfulIgnitions(GameTestHelper h) {
        var level = h.getLevel();
        BlockPos pos = h.absolutePos(new BlockPos(1, 1, 1));
        var floor = level.getBlockState(pos.below());
        var above = level.getBlockState(pos.above());
        var roof = level.getBlockState(pos.above(2));
        try (Session session = new Session(h, false)) {
            var player = session.player;
            var hit = new BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
            Runnable use = () -> player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
            level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(pos.above(2), Blocks.STONE.defaultBlockState());
            for (String metal : FIRESTARTERS.keySet()) {
                var tool = new ItemStack(ExtremeContent.ITEM_ENTRIES.get(metal + "_flint_and_steel").get());
                player.setItemInHand(InteractionHand.MAIN_HAND, tool);
                var cold = Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, false);
                level.setBlockAndUpdate(pos, cold.setValue(BlockStateProperties.WATERLOGGED, true));
                use.run();
                h.assertTrue(CampfireController.fuelPoints((CampfireBlockEntity)level.getBlockEntity(pos)) == 0
                        && !tool.isDamaged(), "Waterlogged campfires reject " + metal);
                level.setBlockAndUpdate(pos, cold);
                use.run();
                h.assertTrue(CampfireController.isBurning(level, pos)
                        && CampfireController.fuelPoints((CampfireBlockEntity)level.getBlockEntity(pos)) == 3,
                        "A dry campfire gets all three fuel points from " + metal);
                use.run();
                h.assertValueEqual(tool.getDamageValue(), 1, "A full, lit campfire cannot charge twice");
                level.setBlockAndUpdate(pos, Blocks.CANDLE_CAKE.defaultBlockState());
                use.run();
                h.assertTrue(level.getBlockState(pos).is(Blocks.CANDLE_CAKE) && level.getBlockState(pos).getValue(BlockStateProperties.LIT)
                        && tool.getDamageValue() == 2, "Lighting the candle leaves the cake intact");
                level.setBlockAndUpdate(pos, Blocks.TNT.defaultBlockState());
                use.run();
                var primed = level.getEntitiesOfClass(PrimedTnt.class, new AABB(pos));
                primed.forEach(PrimedTnt::discard);
                h.assertTrue(primed.size() == 1 && level.isEmptyBlock(pos) && tool.getDamageValue() == 3,
                        "TNT primes once and costs a single durability point");
                level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
                tool.setDamageValue(tool.getMaxDamage() - 1);
                use.run();
                h.assertTrue(level.getBlockState(pos.above()).is(Blocks.FIRE),
                        "The last use of " + metal + " starts a fire, found " + level.getBlockState(pos.above()));
                h.assertTrue(player.getMainHandItem().isEmpty(), "The final successful ignition breaks the " + metal + " tool");
                level.removeBlock(pos.above(), false);
            }
        } finally {
            level.setBlockAndUpdate(pos.below(), floor);
            level.setBlockAndUpdate(pos.above(), above);
            level.setBlockAndUpdate(pos.above(2), roof);
        }
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void forgingTablesAcceptTheirMinimumWorkbenchAndHigherTiers(GameTestHelper h) {
        var level = h.getLevel();
        var pages = WorkbenchJeiRecipes.index(level).recipes();
        try (Session session = new Session(h, true)) {
            for (String material : List.of("iron", "mithril", "adamantium", "vibranium")) {
                var id = ExtremeContent.id(material + "_forging_table");
                var item = BuiltInRegistries.ITEM.getOptional(id).orElseThrow();
                var recipe = level.getRecipeManager().byKey(id).orElseThrow().value();
                var benchId = MiteWorkbenches.TABLES.get(material).getId().toString();
                h.assertValueEqual(TimedCraftingRecipes.get(id).requiredBench(), material, "The manufacturing rule matches " + id);
                float minimum = WorkbenchRules.materialCapacity(material);
                var expectedBenches = MiteWorkbenches.TABLES.entrySet().stream()
                        .filter(bench -> WorkbenchRules.materialCapacity(bench.getKey()) >= minimum)
                        .map(bench -> bench.getValue().getId().toString()).sorted().toList();
                h.assertValueEqual(pages.stream().filter(p -> p.output().is(item)).map(p -> p.workstationId()).sorted().toList(),
                        expectedBenches, "Every eligible workbench lists " + id);
                h.assertValueEqual(WorkbenchJeiRecipes.categoryWorkstations(benchId).stream().sorted().toList(),
                        expectedBenches, "The JEI sidebar lists all eligible benches for " + id);
                for (var bench : MiteWorkbenches.TABLES.entrySet()) {
                    session.clear();
                    level.setBlockAndUpdate(session.table, bench.getValue().get().defaultBlockState());
                    for (int slot = 0; slot < recipe.getIngredients().size(); slot++) {
                        var ingredient = recipe.getIngredients().get(slot);
                        if (!ingredient.isEmpty()) session.grid.setItem(slot, ingredient.getItems()[0].copy());
                    }
                    session.menu.slotsChanged(session.grid);
                    if (WorkbenchRules.materialCapacity(bench.getKey()) >= minimum) {
                        h.assertTrue(session.menu.getSlot(0).getItem().is(item), bench.getKey() + " previews " + id);
                        session.menu.clicked(0, 0, ClickType.PICKUP, session.player);
                        session.finishBatch(0, item, 1);
                        h.assertTrue(session.grid.isEmpty(), "One complete batch pays for the table");
                    } else {
                        var before = TimedCraftingController.snapshot(session.grid);
                        h.assertTrue(session.menu.getSlot(0).getItem().isEmpty(), bench.getKey() + " cannot preview " + id);
                        session.menu.getSlot(0).set(new ItemStack(item));
                        h.assertFalse(TimedCraftingController.start(session.player, session.menu), "A stale result cannot start production");
                        h.assertTrue(session.menu.quickMoveStack(session.player, 0).isEmpty()
                                && TimedCraftingController.matches(before, session.grid), "Shift-click cannot take the table or consume inputs");
                    }
                }
            }
        }
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void starterPhantomBladesConsumeEightSwordsAroundOneBlockAtTheWorkbench(GameTestHelper h) {
        var level = h.getLevel();
        var blocks = Map.of("copper", Items.COPPER_BLOCK, "silver", MiteMetalBlocks.STORAGE.get("silver").get().asItem(),
                "gold", Items.GOLD_BLOCK, "rusted_iron", Items.RAW_IRON_BLOCK);
        var bench = MiteWorkbenches.TABLES.get("copper");
        var copperRule = TimedCraftingRecipes.get(ResourceLocation.parse("mite:copper_phantom_blade"));
        var pages = WorkbenchJeiRecipes.index(level).recipes();
        try (Session session = new Session(h, true)) {
            level.setBlockAndUpdate(session.table, bench.get().defaultBlockState());
            for (var entry : blocks.entrySet()) {
                session.clear();
                Item blade = MitePhantomBlades.get(entry.getKey());
                Item sword = MitePhantomBlades.sword(entry.getKey());
                for (int slot = 1; slot < 9; slot++) {
                    session.grid.setItem(slot, new ItemStack(slot == 4 ? entry.getValue() : sword));
                }
                h.assertFalse(session.menu.getSlot(0).getItem().is(blade), "Seven swords cannot make " + blade);
                session.grid.setItem(0, new ItemStack(sword));
                session.grid.setItem(4, new ItemStack(Items.STONE));
                h.assertFalse(session.menu.getSlot(0).getItem().is(blade), "The center must match the swords for " + blade);
                session.grid.setItem(4, new ItemStack(entry.getValue()));
                var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, session.grid.asCraftInput(), level).orElseThrow();
                h.assertTrue(recipe.value() instanceof PhantomBladeRecipe && !recipe.value().canCraftInDimensions(2, 2)
                        && session.menu.getSlot(0).getItem().is(blade), "The full 3x3 ring previews " + blade);
                var page = pages.stream().filter(p -> p.source().id().equals(recipe.id()) && p.workstationId().equals(bench.getId().toString()))
                        .findFirst().orElseThrow();
                h.assertTrue(page.width() == 3 && page.height() == 3 && copperRule.equals(page.rule()),
                        "The workbench page uses the copper ring's shape and timing for " + blade);
                session.menu.clicked(0, 0, ClickType.PICKUP, session.player);
                session.finishBatch(0, blade, 1);
                h.assertTrue(session.grid.isEmpty(), "The workbench consumes all eight swords and the block for " + blade);
            }
        }
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void everyTorchBundleVariantWaitsAndConsumesOnlyAtTheFinalTick(GameTestHelper h) {
        for (boolean workbench : new boolean[]{false, true}) {
            try (Session session = new Session(h, workbench)) {
                for (Item binding : List.of(Items.STRING, MiteItems.SINEW.get())) {
                    for (Item fuel : List.of(Items.COAL, Items.CHARCOAL)) {
                        session.bundle(binding, fuel, 2);
                        h.assertTrue(TimedCraftingController.isTimed(session.player, session.menu), "Every registered bundle variant starts a manufacturing session");
                        session.menu.clicked(0, 0, ClickType.PICKUP, session.player);
                        session.finishBatch(0, ExtremeContent.TORCH_BUNDLE.get(), 1);
                        h.assertValueEqual(session.grid.getItem(0).getCount(), 1, "Exactly one log is consumed per bundle");
                        h.assertValueEqual(session.grid.getItem(1).getCount(), 1, "Exactly one binding is consumed per bundle");
                        h.assertValueEqual(session.grid.getItem(2).getCount(), 1, "Exactly one first fuel stack is consumed");
                        h.assertValueEqual(session.grid.getItem(3).getCount(), 1, "Exactly one second fuel stack is consumed");
                        session.tick(session.period() * 2);
                        h.assertValueEqual(session.outputs(ExtremeContent.TORCH_BUNDLE.get()), 1, "An ordinary click makes one batch even when more ingredients remain");
                    }
                }
                session.unpack(2);
                h.assertValueEqual(session.period(), 25, "The legacy tiny component difficulty retains its minimum twenty-five-tick unpacking period");
                session.menu.clicked(0, 0, ClickType.PICKUP, session.player);
                session.finishBatch(0, Items.TORCH, 16);
                h.assertValueEqual(session.grid.getItem(0).getCount(), 1, "One completed unpack consumes exactly one bundle");
                session.tick(50);
                h.assertValueEqual(session.outputs(Items.TORCH), 16, "An ordinary unpack leaves the next bundle untouched");
            }
        }
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void shiftAndNumberKeysCannotBypassEitherTorchBundlePeriod(GameTestHelper h) {
        for (boolean workbench : new boolean[]{false, true}) for (boolean unpack : new boolean[]{false, true}) {
            try (Session session = new Session(h, workbench)) {
                if (unpack) session.unpack(3); else session.bundle(Items.STRING, Items.COAL, 3);
                Item output = unpack ? Items.TORCH : ExtremeContent.TORCH_BUNDLE.get();
                int amount = unpack ? 16 : 1;
                var inputs = TimedCraftingController.snapshot(session.grid);
                for (int hotbar = 0; hotbar < 9; hotbar++) session.menu.clicked(0, hotbar, ClickType.SWAP, session.player);
                session.menu.clicked(0, 40, ClickType.SWAP, session.player);
                h.assertTrue(TimedCraftingController.matches(inputs, session.grid) && session.menu.getCarried().isEmpty()
                        && session.outputs(output) == 0, "Number keys and offhand swapping neither consume ingredients nor deliver a preview");
                session.menu.clicked(0, 0, ClickType.QUICK_MOVE, session.player);
                for (int batch = 0; batch < 3; batch++) session.finishBatch(batch, output, amount);
                h.assertTrue(session.grid.isEmpty(), "Continuous manufacturing consumes each of the three paid batches");
                session.tick(50);
                h.assertValueEqual(session.outputs(output), 3 * amount, "An exhausted continuous session cannot duplicate outputs");
            }
        }
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void multipleTorchBundlesUnpackInEveryInventoryArrangementAndAcrossTheWorkbench(GameTestHelper h) {
        for (boolean workbench : new boolean[]{false, true}) {
            try (Session session = new Session(h, workbench)) {
                int[] positions = workbench ? new int[]{0, 2, 6, 8} : new int[]{0, 1, 2, 3};
                for (int mask = 1; mask < 16; mask++) {
                    int bundles = Integer.bitCount(mask);
                    if (bundles < 2) continue;
                    session.unpackSlots(positions, mask, 2);
                    h.assertValueEqual(session.period(), 25, "Every multi-bundle batch retains the source minimum manufacturing period");
                    session.menu.clicked(0, 0, ClickType.PICKUP, session.player);
                    session.finishBatch(0, Items.TORCH, bundles * 16);
                    for (int index = 0; index < positions.length; index++) {
                        if ((mask & (1 << index)) != 0) h.assertValueEqual(session.grid.getItem(positions[index]).getCount(), 1,
                                "One completed batch consumes one bundle from each occupied slot");
                    }
                    session.assertLegalTorchStacks();
                    session.tick(50);
                    h.assertValueEqual(session.outputs(Items.TORCH), bundles * 16, "An ordinary click does not unpack the remaining batch");
                }
            }
        }
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void shiftUnpacksRepeatedMultiBundleBatchesWithoutBypassingTheClockOrStackLimit(GameTestHelper h) {
        for (boolean workbench : new boolean[]{false, true}) {
            try (Session session = new Session(h, workbench)) {
                int[] positions = workbench ? new int[]{0, 8, 4, 2} : new int[]{0, 3, 1, 2};
                for (int bundles = 2; bundles <= 4; bundles++) {
                    int mask = (1 << bundles) - 1;
                    session.unpackSlots(positions, mask, 3);
                    var inputs = TimedCraftingController.snapshot(session.grid);
                    for (int hotbar = 0; hotbar < 9; hotbar++) session.menu.clicked(0, hotbar, ClickType.SWAP, session.player);
                    session.menu.clicked(0, 40, ClickType.SWAP, session.player);
                    h.assertTrue(TimedCraftingController.matches(inputs, session.grid) && session.outputs(Items.TORCH) == 0,
                            "Number keys and offhand swapping cannot extract an unpaid multi-bundle preview");
                    session.menu.clicked(0, 0, ClickType.QUICK_MOVE, session.player);
                    for (int batch = 0; batch < 3; batch++) {
                        session.finishBatch(batch, Items.TORCH, bundles * 16);
                        for (int index = 0; index < bundles; index++) h.assertValueEqual(session.grid.getItem(positions[index]).getCount(), 2 - batch,
                                "Each continuous batch consumes exactly one bundle per occupied slot");
                        session.assertLegalTorchStacks();
                    }
                    h.assertTrue(session.grid.isEmpty(), "Shift unpacking stops when all occupied bundle stacks are exhausted");
                    session.tick(50);
                    h.assertValueEqual(session.outputs(Items.TORCH), bundles * 16 * 3, "Continuous unpacking cannot duplicate an exhausted batch");
                }
            }
        }
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void multiBundleRecipeSynchronizationPreservesTheCompleteResultAndSixteenTorchStackLimit(GameTestHelper h) {
        for (int bundles = 2; bundles <= 4; bundles++) {
            var id = ResourceLocation.parse("modern_ite:unpack_torches_" + bundles);
            var loaded = h.getLevel().getRecipeManager().byKey(id).orElseThrow().value();
            h.assertTrue(loaded instanceof StackBatchShapelessRecipe, "Oversized unpacking results use the base mod's registered batch serializer");
            var recipe = (StackBatchShapelessRecipe)loaded;
            var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), h.getLevel().registryAccess());
            try {
                StackingRecipeSerializers.SHAPELESS.get().streamCodec().encode(buffer, recipe);
                var received = StackingRecipeSerializers.SHAPELESS.get().streamCodec().decode(buffer);
                ItemStack output = received.getResultItem(h.getLevel().registryAccess());
                h.assertTrue(output.is(Items.TORCH) && output.getCount() == bundles * 16,
                        "Recipe synchronization retains the complete thirty-two, forty-eight or sixty-four torch batch");
                h.assertValueEqual(output.getMaxStackSize(), 16, "A batch result does not change the normal torch stack limit");
                h.assertValueEqual(received.getIngredients().size(), bundles, "Recipe synchronization preserves every occupied input slot");
                h.assertValueEqual(buffer.readableBytes(), 0, "Recipe synchronization consumes the complete payload");
            } finally { buffer.release(); }
        }
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void cancellingOrChangingTorchInputsDiscardsProgressWithoutConsumingMaterials(GameTestHelper h) {
        try (Session session = new Session(h, false)) {
            session.unpack(2);
            session.menu.clicked(0, 0, ClickType.QUICK_MOVE, session.player);
            session.tick(12);
            session.menu.clicked(0, 1, ClickType.PICKUP, session.player);
            session.tick(50);
            h.assertTrue(!TimedCraftingController.isActive(session.player) && session.grid.getItem(0).getCount() == 2
                    && session.outputs(Items.TORCH) == 0, "Right-click cancellation preserves both bundles and emits no torches");
            session.menu.clicked(0, 0, ClickType.PICKUP, session.player);
            session.finishBatch(0, Items.TORCH, 16);
            session.bundle(Items.STRING, Items.COAL, 2);
            session.menu.clicked(0, 0, ClickType.PICKUP, session.player);
            session.tick(session.period() / 2);
            session.grid.setItem(2, new ItemStack(Items.CHARCOAL, 2));
            session.grid.setItem(3, new ItemStack(Items.CHARCOAL, 2));
            session.menu.slotsChanged(session.grid);
            session.tick(1);
            h.assertTrue(!TimedCraftingController.isActive(session.player) && TimedCraftingController.progress(session.player) == 0,
                    "Changing to a different valid same-output recipe discards the old recipe's progress");
            h.assertTrue(session.grid.getItem(0).getCount() == 2 && session.outputs(ExtremeContent.TORCH_BUNDLE.get()) == 0,
                    "Changing fuel preserves every unconsumed ingredient");
            session.menu.clicked(0, 0, ClickType.PICKUP, session.player);
            session.finishBatch(0, ExtremeContent.TORCH_BUNDLE.get(), 1);
        }
        h.succeed();
    }

    @GameTest(template = "gear_empty", timeoutTicks = 200)
    public static void redstoneUnpackingAlsoWaitsAndProducesOneSixteenTorchBatchPerPulse(GameTestHelper h) {
        BlockPos position = new BlockPos(1, 1, 1);
        h.setBlock(position, Blocks.CRAFTER.defaultBlockState().setValue(BlockStateProperties.ORIENTATION, FrontAndTop.EAST_UP));
        h.setBlock(position.east(), Blocks.CHEST);
        CrafterBlockEntity crafter = (CrafterBlockEntity)h.getLevel().getBlockEntity(h.absolutePos(position));
        Container output = (Container)h.getLevel().getBlockEntity(h.absolutePos(position.east()));
        crafter.setItem(0, new ItemStack(ExtremeContent.TORCH_BUNDLE.get(), 2));
        var holder = CrafterBlock.getPotentialResults(h.getLevel(), crafter.asCraftInput()).orElseThrow();
        h.assertValueEqual(holder.id(), ResourceLocation.parse("modern_ite:unpack_torches_1"), "Automation matches the real registered unpacking recipe");
        h.pulseRedstone(position.west(), 5);
        h.runAfterDelay(25, () -> h.assertTrue(output.isEmpty() && crafter.getItem(0).getCount() == 2,
                "The redstone request cannot dispense torches before the full twenty-five manufacturing ticks"));
        h.runAfterDelay(35, () -> h.assertTrue(count(output, Items.TORCH) == 16 && crafter.getItem(0).getCount() == 1,
                "The full manufacturing period emits exactly sixteen torches and consumes one bundle"));
        h.runAfterDelay(70, () -> {
            h.assertTrue(count(output, Items.TORCH) == 16 && crafter.getItem(0).getCount() == 1,
                    "One pulse cannot queue a second automatic unpack");
            h.succeed();
        });
    }

    @GameTest(template = "gear_empty", timeoutTicks = 200)
    public static void redstoneUnpacksFourBundlesAsOnePaidBatchWithoutOverstackingTheChest(GameTestHelper h) {
        BlockPos position = new BlockPos(1, 1, 1);
        h.setBlock(position, Blocks.CRAFTER.defaultBlockState().setValue(BlockStateProperties.ORIENTATION, FrontAndTop.EAST_UP));
        h.setBlock(position.east(), Blocks.CHEST);
        CrafterBlockEntity crafter = (CrafterBlockEntity)h.getLevel().getBlockEntity(h.absolutePos(position));
        Container output = (Container)h.getLevel().getBlockEntity(h.absolutePos(position.east()));
        int[] slots = {0, 2, 6, 8};
        for (int slot : slots) crafter.setItem(slot, new ItemStack(ExtremeContent.TORCH_BUNDLE.get(), 2));
        var holder = CrafterBlock.getPotentialResults(h.getLevel(), crafter.asCraftInput()).orElseThrow();
        h.assertValueEqual(holder.id(), ResourceLocation.parse("modern_ite:unpack_torches_4"), "Automation matches the real four-bundle recipe");
        h.pulseRedstone(position.west(), 5);
        h.runAfterDelay(25, () -> {
            h.assertTrue(output.isEmpty(), "A redstone request cannot dispense a multi-bundle result before manufacturing finishes");
            for (int slot : slots) h.assertValueEqual(crafter.getItem(slot).getCount(), 2, "Every input remains intact before the final manufacturing tick");
        });
        h.runAfterDelay(35, () -> {
            h.assertValueEqual(count(output, Items.TORCH), 64, "One paid four-bundle batch emits all sixty-four torches");
            for (int slot : slots) h.assertValueEqual(crafter.getItem(slot).getCount(), 1, "One redstone batch consumes one bundle from every occupied slot");
            for (int slot = 0; slot < output.getContainerSize(); slot++) h.assertTrue(output.getItem(slot).getCount() <= 16,
                    "The chest receives normal legal torch stacks");
        });
        h.runAfterDelay(70, () -> {
            h.assertValueEqual(count(output, Items.TORCH), 64, "One redstone pulse cannot queue a second multi-bundle batch");
            for (int slot : slots) h.assertValueEqual(crafter.getItem(slot).getCount(), 1, "The unrequested second batch remains untouched");
            h.succeed();
        });
    }

    @GameTest(template = "gear_empty")
    public static void allLoadedStaticExtensionCraftingRecipesHaveFiniteManufacturingRules(GameTestHelper h) throws Exception {
        var report = new JsonObject();
        report.addProperty("author", "NingMeng123");
        var timed = new JsonArray();
        var missing = new JsonArray();
        var dynamic = new JsonArray();
        var otherInstant = new JsonArray();
        var otherDynamic = new JsonArray();
        int otherTimed = 0;
        var manager = h.getLevel().getRecipeManager();
        for (var holder : manager.getAllRecipesFor(RecipeType.CRAFTING).stream()
                .sorted(Comparator.comparing(value -> value.id().toString())).toList()) {
            var row = new JsonObject();
            row.addProperty("recipe", holder.id().toString());
            row.addProperty("serializer", BuiltInRegistries.RECIPE_SERIALIZER.getKey(holder.value().getSerializer()).toString());
            var output = holder.value().getResultItem(h.getLevel().registryAccess());
            if (output.isEmpty()) {
                if (holder.id().getNamespace().equals("modern_ite")) dynamic.add(row);
                else otherDynamic.add(row);
                continue;
            }
            row.addProperty("output", BuiltInRegistries.ITEM.getKey(output.getItem()).toString());
            row.addProperty("count", output.getCount());
            var rule = CraftingQuality.rule(holder, output, CraftingInput.EMPTY);
            if (!holder.id().getNamespace().equals("modern_ite")) {
                if (rule == null) otherInstant.add(row);
                else otherTimed++;
                continue;
            }
            if (rule == null || !Float.isFinite(rule.difficulty()) || rule.difficulty() < 0F) missing.add(row);
            else {
                row.addProperty("difficulty", rule.difficulty());
                row.addProperty("required_bench", rule.requiredBench());
                row.addProperty("level_zero_base_ticks", TimedCraftingRules.basePeriod(rule.difficulty()));
                timed.add(row);
            }
        }
        report.addProperty("timed_static_count", timed.size());
        report.addProperty("missing_or_invalid_count", missing.size());
        report.addProperty("dynamic_count", dynamic.size());
        report.add("timed_static", timed);
        report.add("missing_or_invalid", missing);
        report.add("dynamic_requires_real_inputs", dynamic);
        report.addProperty("other_timed_static_count", otherTimed);
        report.addProperty("other_instant_static_count", otherInstant.size());
        report.add("other_instant_static", otherInstant);
        report.add("other_dynamic_requires_real_inputs", otherDynamic);
        Path path = Path.of(System.getProperty("modern_ite.craftingCoverageOutput", "build/verification/ite-crafting-coverage.json"));
        Files.createDirectories(path.toAbsolutePath().getParent());
        Files.writeString(path, new GsonBuilder().setPrettyPrinting().create().toJson(report) + "\n", StandardCharsets.UTF_8);
        h.assertTrue(timed.size() >= 154, "The live manager audits all static extension recipes, including every gem, enhancement stone and resource recipe");
        h.assertValueEqual(missing.size(), 0, "Every loaded static extension crafting recipe reaches a valid manufacturing rule: " + missing);
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void loadedSourceDifficultyOverridesAndComponentSumsMatchIndependentEvidence(GameTestHelper h) {
        var vectors = Map.ofEntries(
                Map.entry("gem_damage_2", 75F), Map.entry("gem_health_6", 75F),
                Map.entry("gem_box_from_gem_speed_6", 75F), Map.entry("nether_ender_eye", 100F),
                Map.entry("resurrection_array", 25F), Map.entry("voucher_club_core", 3F),
                Map.entry("light_core", 225F), Map.entry("dynamic_core_mithril", 26550F),
                Map.entry("dynamic_core_adamantium", 153721F),
                Map.entry("dynamic_core_vibranium", 153721F),
                Map.entry("vibranium_furnace", 164480F),
                Map.entry("vibranium_blast_furnace", 13600F),
                Map.entry("maple_slab", 240F), Map.entry("maple_stairs", 480F),
                Map.entry("iron_enhance_stone", 2400F), Map.entry("mithril_enhance_stone", 8800F),
                Map.entry("adamantium_enhance_stone", 40000F), Map.entry("universal_enhance_stone", 580F));
        for (var vector : vectors.entrySet()) {
            var id = ResourceLocation.parse("modern_ite:" + vector.getKey());
            var holder = h.getLevel().getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING).stream()
                    .filter(value -> value.id().equals(id)).findFirst().orElseThrow();
            var output = holder.value().getResultItem(h.getLevel().registryAccess());
            var rule = CraftingQuality.rule(holder, output, CraftingInput.EMPTY);
            h.assertTrue(rule != null, "The evidence vector reaches the shared player/JEI/Crafter lookup: " + id);
            h.assertValueEqual(rule.difficulty(), vector.getValue().floatValue(),
                    "The loaded recipe retains its explicit source override or whole-batch component sum: " + id);
        }
        var lantern = h.getLevel().getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING).stream()
                .filter(value -> value.id().equals(ResourceLocation.withDefaultNamespace("lantern"))).findFirst().orElseThrow();
        var lanternRule = CraftingQuality.rule(lantern, lantern.value().getResultItem(h.getLevel().registryAccess()), CraftingInput.EMPTY);
        h.assertTrue(lanternRule != null && lanternRule.difficulty() == 711.1111F,
                "The native modern lantern recipe retains the source whole-batch metal component difficulty");
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void clubRepairAndSmithingUseTheExplicitSourceLowestDifficulty(GameTestHelper h) {
        for (String material : List.of("copper", "silver", "gold", "iron", "ancient_metal", "mithril", "adamantium", "vibranium")) {
            ItemStack first = new ItemStack(ExtremeContent.ITEM_ENTRIES.get("club_" + material).get());
            h.assertValueEqual(CraftingQuality.lowestDifficulty(first), 1F,
                    "Every club retains the source's explicit minimum production difficulty: " + material);
            h.assertValueEqual(MaterialUpgradeRequirements.difficulty(first), 1F,
                    "The real smithing controller must not fall back to an invented hundred difficulty: " + material);
            first.setDamageValue(first.getMaxDamage() * 3 / 4);
            var input = CraftingInput.of(2, 1, List.of(first, first.copy()));
            var holder = h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, h.getLevel()).orElseThrow();
            h.assertTrue(holder.value() instanceof RepairItemRecipe, "The real manager matches native two-item club repair: " + material);
            var output = holder.value().assemble(input, h.getLevel().registryAccess());
            var rule = CraftingQuality.rule(holder, output, input);
            h.assertTrue(rule != null && rule.difficulty() == .5F,
                    "A club repair uses half its explicit lowest production difficulty: " + material);
        }
        // Initial club manufacture still pays the actual material recipe difficulty.
        h.assertValueEqual(TimedCraftingRecipes.get(ResourceLocation.parse("modern_ite:club_iron")).difficulty(), 2755.5557F,
                "The item-level minimum must not replace the complete iron-club recipe's material sum");
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void damagedMaterialLanternsMergeOnlyAfterACompleteRepairPeriod(GameTestHelper h) {
        try (Session session = new Session(h, false)) {
            for (String material : List.of("mithril", "adamantium", "vibranium")) {
                session.clear();
                Item item = ExtremeContent.ITEM_ENTRIES.get("dynamic_core_" + material).get();
                ItemStack first = new ItemStack(item);
                first.setDamageValue(first.getMaxDamage() * 3 / 4);
                session.grid.setItem(0, first.copy());
                session.grid.setItem(1, first.copy());
                session.menu.slotsChanged(session.grid);
                var holder = h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING,
                        session.grid.asCraftInput(), h.getLevel()).orElseThrow();
                h.assertTrue(holder.value() instanceof RepairItemRecipe, "Two damaged lanterns match the actual native repair recipe: " + material);
                ItemStack expected = holder.value().assemble(session.grid.asCraftInput(), h.getLevel().registryAccess());
                h.assertTrue(expected.is(item) && expected.getDamageValue() < first.getDamageValue(),
                        "The native preview combines both remaining lantern lifetimes: " + material);
                h.assertValueEqual(session.period(), 25, "A material lantern repair retains the source minimum period: " + material);
                session.menu.clicked(0, 0, ClickType.PICKUP, session.player);
                h.assertTrue(TimedCraftingController.isActive(session.player),
                        "The real controller admits damaged lantern inputs through its repair allowance: " + material);
                session.finishBatch(0, item, 1);
                h.assertTrue(session.grid.isEmpty(), "The final repair tick consumes exactly the two damaged lanterns: " + material);
                ItemStack delivered = session.player.getInventory().items.stream().filter(stack -> stack.is(item)).findFirst().orElseThrow();
                h.assertTrue(ItemStack.matches(delivered, expected), "The actual completed transaction preserves the exact native repair result: " + material);
                session.tick(50);
                h.assertValueEqual(session.outputs(item), 1, "An exhausted repair cannot manufacture an extra lantern: " + material);
            }
        }
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void protectionTomeUsesCurrentModifiersThroughBothCraftingMenusAndPickupModes(GameTestHelper h) {
        for (boolean workbench : new boolean[]{false, true}) {
            try (Session session = new Session(h, workbench)) {
                for (ClickType click : List.of(ClickType.PICKUP, ClickType.QUICK_MOVE)) {
                    session.clear();
                    ItemStack armor = new ItemStack(MiteArmorContent.get("mite:mithril_chestplate"));
                    armor.setDamageValue(24);
                    armor.enchant(h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                            .getHolderOrThrow(Enchantments.FIRE_PROTECTION), 4);
                    armor.set(ExtremeGear.FORGE_GRADE.get(), 2);
                    UUID id = GearProgression.ensureId(armor);
                    armor.set(GearProgression.PROGRESS.get(), new GearProgress(id, 3, 74_000,
                            Map.of(GearModifier.ARMOR_PROJECTILE_PROTECTION.id(), 1,
                                    GearModifier.ARMOR_BLESSED.id(), 1, GearModifier.ARMOR_DURABILITY.id(), 1), 1));
                    session.grid.setItem(0, armor.copy());
                    session.grid.setItem(1, new ItemStack(ExtremeGear.PROTECTION_TOME.get()));
                    session.menu.slotsChanged(session.grid);
                    var holder = h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING,
                            session.grid.asCraftInput(), h.getLevel()).orElseThrow();
                    h.assertTrue(holder.value() instanceof ProtectionTomeRecipe
                            && holder.id().equals(ResourceLocation.parse("modern_ite:apply_protection_tome")),
                            "The registered maintenance recipe matches the screenshot's current mithril armor modifiers");
                    ItemStack expected = holder.value().assemble(session.grid.asCraftInput(), h.getLevel().registryAccess());
                    h.assertTrue(!WorkbenchRules.allows(session.menu, expected)
                            && WorkbenchRules.allows(session.menu, expected, h.getLevel()),
                            "Only the exact maintenance result receives the low-tier crafting exemption");
                    ItemStack stale = expected.copy();
                    stale.setDamageValue(stale.getDamageValue() + 1);
                    h.assertTrue(!WorkbenchRules.allows(session.menu, stale, h.getLevel()),
                            "An altered result cannot borrow the maintenance recipe's workbench exemption");
                    h.assertTrue(ItemStack.matches(session.menu.getSlot(0).getItem(), expected),
                            "Both inventory and workbench menus preview the exact protection conversion");
                    session.menu.clicked(0, 0, click, session.player);
                    h.assertTrue(TimedCraftingController.isActive(session.player),
                            "Both normal and shift pickup start the real maintenance operation on worn armor");
                    session.finishBatch(0, armor.getItem(), 1);
                    ItemStack delivered = session.menu.getCarried().is(armor.getItem()) ? session.menu.getCarried()
                            : session.player.getInventory().items.stream().filter(stack -> stack.is(armor.getItem())).findFirst().orElseThrow();
                    h.assertTrue(ItemStack.matches(delivered, expected),
                            "Actual completion preserves ordinary enchantments, durability, forging and growth identity");
                    var state = GearProgression.state(delivered);
                    h.assertTrue(state.level() == 3 && state.experienceMillis() == 74_000 && state.id().equals(id)
                            && state.affixes().equals(Map.of(GearModifier.ARMOR_PROTECTION.id(), 1,
                                    GearModifier.ARMOR_BLESSED.id(), 1, GearModifier.ARMOR_DURABILITY.id(), 1)),
                            "The delivered item replaces the current projectile modifier and retains the other growth modifiers");
                    h.assertTrue(session.grid.isEmpty() && session.player.totalExperience == 0,
                            "One armor and one tome are consumed with the source maintenance XP exemption");
                    session.tick(50);
                    h.assertValueEqual(session.outputs(armor.getItem()), 1, "Repeated production ticks cannot duplicate converted armor");
                }
            }
        }
        h.succeed();
    }

    @GameTest(template = "gear_empty")
    public static void protectionTomePreviewsAndCompletesForArmorWithoutAnAssignedGrowthIdentity(GameTestHelper h) {
        var assignedIds = new java.util.HashSet<UUID>();
        for (boolean workbench : new boolean[]{false, true}) {
            try (Session session = new Session(h, workbench)) {
                for (boolean savedProgress : new boolean[]{false, true}) {
                    for (ClickType click : List.of(ClickType.PICKUP, ClickType.QUICK_MOVE)) {
                        session.clear();
                        ItemStack armor = new ItemStack(MiteArmorContent.get("mite:mithril_chestplate"));
                        armor.setDamageValue(24);
                        if (savedProgress) armor.set(GearProgression.PROGRESS.get(), new GearProgress(GearProgress.UNASSIGNED,
                                2, 713, Map.of(GearModifier.ARMOR_DURABILITY.id(), 1), 1));
                        ItemStack before = armor.copy();
                        session.grid.setItem(0, armor.copy());
                        session.grid.setItem(1, new ItemStack(ExtremeGear.PROTECTION_TOME.get()));
                        session.menu.slotsChanged(session.grid);
                        var holder = h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING,
                                session.grid.asCraftInput(), h.getLevel()).orElseThrow();
                        ItemStack expected = holder.value().assemble(session.grid.asCraftInput(), h.getLevel().registryAccess());
                        ItemStack repeated = holder.value().assemble(session.grid.asCraftInput(), h.getLevel().registryAccess());
                        h.assertTrue(ItemStack.matches(expected, repeated) && ItemStack.matches(session.grid.getItem(0), before)
                                && GearProgression.state(expected).id().equals(GearProgress.UNASSIGNED),
                                "Repeated previews preserve the source and keep its unassigned identity deterministic");
                        h.assertTrue(ItemStack.matches(session.menu.getSlot(0).getItem(), expected),
                                "The real menu previews the same output for both absent and unassigned growth data");
                        session.menu.clicked(0, 0, click, session.player);
                        h.assertTrue(TimedCraftingController.isActive(session.player),
                                "An unassigned input starts through each normal inventory and workbench pickup path");
                        session.finishBatch(0, armor.getItem(), 1);
                        ItemStack delivered = session.menu.getCarried().is(armor.getItem()) ? session.menu.getCarried()
                                : session.player.getInventory().items.stream().filter(stack -> stack.is(armor.getItem())).findFirst().orElseThrow();
                        h.assertTrue(ItemStack.matches(delivered, expected) && session.grid.isEmpty(),
                                "One deterministic maintenance result is delivered and both ingredients are consumed");
                        h.assertTrue(GearProgression.state(delivered).level() == (savedProgress ? 3 : 1)
                                && GearProgression.state(delivered).experienceMillis() == 0
                                && GearModifier.ARMOR_PROTECTION.level(delivered) == 1,
                                "New protection uses exactly one available growth level on either saved-data format");
                        GearProgression.award(delivered, 2, session.player);
                        UUID assigned = GearProgression.id(delivered);
                        h.assertTrue(assigned != null && assignedIds.add(assigned)
                                && GearProgression.ensureId(delivered).equals(assigned),
                                "The next real growth award gives each converted item its own stable identity");
                    }
                }
            }
        }
        h.succeed();
    }

    private static int count(Container container, Item item) {
        int count = 0;
        for (int index = 0; index < container.getContainerSize(); index++) {
            ItemStack stack = container.getItem(index);
            if (stack.is(item)) count += stack.getCount();
        }
        return count;
    }

    private static final class Session implements AutoCloseable {
        private final GameTestHelper helper;
        private final ServerPlayer player;
        private final EmbeddedChannel channel;
        private final AbstractContainerMenu menu;
        private final CraftingContainer grid;
        private final BlockPos table;
        private final BlockState previous;

        private Session(GameTestHelper helper, boolean workbench) {
            this.helper = helper;
            var cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "ite-crafting"), false);
            player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), cookie.gameProfile(), cookie.clientInformation());
            var connection = new Connection(PacketFlow.SERVERBOUND);
            channel = new EmbeddedChannel(connection);
            NetworkRegistry.configureMockConnection(connection);
            player.server.getPlayerList().placeNewPlayer(connection, player, cookie);
            player.setGameMode(GameType.SURVIVAL);
            player.moveTo(helper.absolutePos(new BlockPos(1, 2, 2)).getCenter());
            player.setNoGravity(true);
            player.setOnGround(true);
            player.setInvulnerable(true);
            player.getInventory().clearContent();
            player.removeAllEffects();
            PlayerExperience.setTotal(player, 0);
            player.getFoodData().setFoodLevel(6);
            table = helper.absolutePos(new BlockPos(1, 1, 1));
            previous = helper.getLevel().getBlockState(table);
            if (workbench) {
                helper.getLevel().setBlockAndUpdate(table, MiteWorkbenches.TABLES.get("flint").get().defaultBlockState());
                menu = new CraftingMenu(49, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), table));
            } else menu = player.inventoryMenu;
            player.containerMenu = menu;
            grid = (CraftingContainer)menu.getSlot(1).container;
        }

        private void clear() {
            TimedCraftingController.forget(player);
            grid.clearContent();
            player.getInventory().clearContent();
            menu.setCarried(ItemStack.EMPTY);
        }

        private void bundle(Item binding, Item fuel, int batches) {
            clear();
            grid.setItem(0, new ItemStack(Items.OAK_LOG, batches));
            grid.setItem(1, new ItemStack(binding, batches));
            grid.setItem(2, new ItemStack(fuel, batches));
            grid.setItem(3, new ItemStack(fuel, batches));
            menu.slotsChanged(grid);
            helper.assertTrue(menu.getSlot(0).getItem().is(ExtremeContent.TORCH_BUNDLE.get()), "The real grid previews the source torch bundle");
            var holder = player.level().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid.asCraftInput(), player.level()).orElseThrow();
            helper.assertValueEqual(TimedCraftingRecipes.get(holder.id()).difficulty(), 195F, "All four source bundle recipes retain the full 195-difficulty batch");
            helper.assertValueEqual(period(), menu == player.inventoryMenu ? 138 : 114,
                    "The unskilled bundle period matches the source's inventory or workbench formula");
        }

        private void unpack(int batches) {
            clear();
            grid.setItem(0, new ItemStack(ExtremeContent.TORCH_BUNDLE.get(), batches));
            menu.slotsChanged(grid);
            helper.assertTrue(menu.getSlot(0).getItem().is(Items.TORCH) && menu.getSlot(0).getItem().getCount() == 16,
                    "The loaded unpacking recipe previews exactly sixteen torches");
        }

        private void unpackSlots(int[] positions, int mask, int batches) {
            clear();
            for (int index = 0; index < positions.length; index++) {
                if ((mask & (1 << index)) != 0) grid.setItem(positions[index], new ItemStack(ExtremeContent.TORCH_BUNDLE.get(), batches));
            }
            menu.slotsChanged(grid);
            int bundles = Integer.bitCount(mask);
            helper.assertTrue(menu.getSlot(0).getItem().is(Items.TORCH) && menu.getSlot(0).getItem().getCount() == bundles * 16,
                    "The real result slot previews the complete multi-bundle batch");
            var holder = player.level().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid.asCraftInput(), player.level()).orElseThrow();
            helper.assertValueEqual(holder.id(), ResourceLocation.parse("modern_ite:unpack_torches_" + bundles),
                    "Shapeless matching selects the recipe for the number of occupied slots");
        }

        private void assertLegalTorchStacks() {
            for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                ItemStack stack = player.getInventory().getItem(slot);
                if (stack.is(Items.TORCH)) helper.assertTrue(stack.getMaxStackSize() == 16 && stack.getCount() <= 16,
                        "The complete output is split into normal sixteen-torch inventory stacks");
            }
            ItemStack carried = menu.getCarried();
            if (carried.is(Items.TORCH)) helper.assertTrue(carried.getMaxStackSize() == 16 && carried.getCount() <= 16,
                    "The cursor never receives an over-limit torch stack");
        }

        private int period() { return TimedCraftingController.period(player, menu); }
        private void tick(int ticks) { for (int index = 0; index < ticks; index++) TimedCraftingController.tick(player); }
        private int outputs(Item item) { return count(player.getInventory(), item) + (menu.getCarried().is(item) ? menu.getCarried().getCount() : 0); }

        private void finishBatch(int completed, Item output, int amount) {
            int period = period();
            helper.assertTrue(period >= 25, "The matched recipe retains at least the legacy minimum period");
            var inputs = TimedCraftingController.snapshot(grid);
            tick(period - 1);
            helper.assertTrue(TimedCraftingController.matches(inputs, grid), "All ingredients remain intact through the penultimate production tick");
            helper.assertValueEqual(TimedCraftingController.progress(player), period - 1, "The server advances exactly one progress tick per production tick");
            helper.assertValueEqual(outputs(output), completed * amount, "No early output escapes through the cursor, hotbar or inventory");
            TimedCraftingController.tick(player);
            helper.assertValueEqual(outputs(output), (completed + 1) * amount, "The final tick delivers exactly one paid output batch");
        }

        @Override public void close() {
            TimedCraftingController.forget(player);
            grid.clearContent();
            menu.setCarried(ItemStack.EMPTY);
            player.getInventory().clearContent();
            player.containerMenu = player.inventoryMenu;
            player.server.getPlayerList().remove(player);
            helper.getLevel().setBlockAndUpdate(table, previous);
            channel.finishAndReleaseAll();
        }
    }
}
