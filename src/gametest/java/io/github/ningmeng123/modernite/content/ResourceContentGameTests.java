package io.github.ningmeng123.modernite.content;

import io.github.ningmeng123.mite.entity.MobEquipmentDrops;
import io.github.ningmeng123.mite.furnace.FurnaceThermalController;
import io.github.ningmeng123.mite.registry.MiteFurnaces;
import io.github.ningmeng123.mite.registry.MiteTools;
import io.github.ningmeng123.mite.survival.PlacementCosts;
import io.github.ningmeng123.modernite.ModernIte;
import io.github.ningmeng123.modernite.entity.ExtremeKind;
import io.github.ningmeng123.modernite.entity.ExtremeMob;
import io.github.ningmeng123.modernite.entity.ExtremeMobs;
import io.github.ningmeng123.modernite.entity.MobAbilities;
import io.github.ningmeng123.modernite.gear.EnhanceGemItem;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Loaded recipes, resource reachability and actual ore/leaf drops. @author NingMeng123 */
@GameTestHolder("modern_ite") @PrefixGameTestTemplate(false)
public final class ResourceContentGameTests {
    private ResourceContentGameTests() {}
    private static Item item(String id) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        if (item == Items.AIR) throw new IllegalStateException("Missing registered material: " + id);
        return item;
    }
    private static ItemStack stack(String id) { return new ItemStack(item(id)); }

    @GameTest(template="gear_empty")
    public static void mapleAndGemSettingUseTaggedSourcePlacementPrices(GameTestHelper h) {
        var pos = h.absolutePos(new BlockPos(1, 1, 1));
        var expected = Map.of("maple_log", 1.2F, "maple_planks", .8F, "maple_stairs", .8F, "maple_slab", .4F,
                "gem_setting", 1.6F, "vibranium_furnace", 8F, "nether_adamantium_ore", 4F);
        expected.forEach((name, cost) -> {
            var block = (BlockItem)item("modern_ite:" + name);
            h.assertValueEqual(PlacementCosts.exhaustion(block, h.getLevel(), pos), cost, "Placement cost for " + name);
        });
        h.succeed();
    }

    private static void craft(GameTestHelper h, String recipe, String result, int count, String[] pattern, Map<Character,String> keys) {
        var ingredients = new ArrayList<ItemStack>();
        for (String row : pattern) for (char cell : row.toCharArray()) ingredients.add(cell == ' ' ? ItemStack.EMPTY : stack(keys.get(cell)));
        CraftingInput input = CraftingInput.of(pattern[0].length(), pattern.length, ingredients);
        var manager = h.getLevel().getRecipeManager();
        var authored = manager.byKey(ResourceLocation.fromNamespaceAndPath(ModernIte.MOD_ID, recipe)).orElseThrow();
        h.assertTrue(authored.value() instanceof CraftingRecipe source && source.matches(input,h.getLevel()), "The authored source recipe really matches its full material grid: " + recipe);
        var selected = manager.getRecipeFor(RecipeType.CRAFTING,input,h.getLevel()).orElseThrow();
        ItemStack assembled = selected.value().assemble(input,h.getLevel().registryAccess());
        h.assertTrue(assembled.is(item(result)) && assembled.getCount() == count, "The actual RecipeManager yields the intended result: " + recipe);
    }
    private static void smelt(GameTestHelper h,String input,String result) {
        var recipe = h.getLevel().getRecipeManager().getRecipeFor(RecipeType.SMELTING,new SingleRecipeInput(stack(input)),h.getLevel()).orElseThrow();
        h.assertTrue(recipe.value().getResultItem(h.getLevel().registryAccess()).is(item(result)), "The real furnace recipe resolves " + input);
    }

    @GameTest(template="gear_empty")
    public static void loadedSourceCraftingRecipesMatchCoreClubFurnaceChestAndMapleInputs(GameTestHelper h) {
        craft(h,"light_core","modern_ite:light_core",1,new String[]{"ABA","BCB","ABA"},
                Map.of('A',"minecraft:glowstone",'B',"minecraft:golden_carrot",'C',"minecraft:ghast_tear"));
        craft(h,"dynamic_core_mithril","modern_ite:dynamic_core_mithril",1,new String[]{"ADA","BCB","ADA"},
                Map.of('A',"mite:mithril_ingot",'B',"minecraft:blaze_rod",'C',"minecraft:nether_star",'D',"modern_ite:light_core"));
        craft(h,"dynamic_core_adamantium","modern_ite:dynamic_core_adamantium",1,new String[]{"ADA","BCB","ADA"},
                Map.of('A',"minecraft:glowstone",'B',"mite:vibranium_ingot",'C',"modern_ite:dynamic_core_mithril",'D',"mite:adamantium_ingot"));
        craft(h,"dynamic_core_vibranium","modern_ite:dynamic_core_vibranium",1,new String[]{"ADA","BCB","ADA"},
                Map.of('A',"minecraft:glowstone",'B',"mite:vibranium_ingot",'C',"modern_ite:dynamic_core_adamantium",'D',"mite:adamantium_ingot"));
        var manager = h.getLevel().getRecipeManager();
        for (String metal : new String[]{"copper","silver","gold","iron","ancient_metal"})
            h.assertTrue(manager.byKey(ExtremeContent.id("dynamic_core_"+metal)).isEmpty(),
                    "Removed lantern tiers have no loaded crafting recipe: "+metal);
        for (String metal : new String[]{"copper","silver","gold","iron"}) {
            String ns = metal.equals("silver") ? "mite:" : "minecraft:";
            String nugget = metal.equals("copper") ? "mite:copper_nugget" : ns + metal + "_nugget";
            craft(h,"club_"+metal,"modern_ite:club_"+metal,1,new String[]{"#*#","#*#"," * "},Map.of('#',nugget,'*',ns+metal+"_ingot"));
        }
        craft(h,"vibranium_furnace","modern_ite:vibranium_furnace",1,new String[]{"VOA","DND","AOV"},
                Map.of('V',"mite:vibranium_ingot",'O',"minecraft:netherite_ingot",'A',"mite:adamantium_ingot",'D',"minecraft:diamond",'N',"mite:netherrack_furnace"));
        craft(h,"vibranium_blast_furnace","modern_ite:vibranium_blast_furnace",1,new String[]{" N ","NFN"," N "},
                Map.of('N',"minecraft:netherite_ingot",'F',"modern_ite:vibranium_furnace"));
        craft(h,"vibranium_chest","modern_ite:vibranium_chest",1,new String[]{"VVV","V V","VVV"},Map.of('V',"mite:vibranium_ingot"));
        craft(h,"maple_planks","modern_ite:maple_planks",4,new String[]{"L"},Map.of('L',"modern_ite:maple_log"));
        craft(h,"maple_slab","modern_ite:maple_slab",6,new String[]{"PPP"},Map.of('P',"modern_ite:maple_planks"));
        craft(h,"maple_stairs","modern_ite:maple_stairs",4,new String[]{"P  ","PP ","PPP"},Map.of('P',"modern_ite:maple_planks"));
        craft(h,"voucher_club_core","modern_ite:voucher_club_core",1,new String[]{"FPV"},
                Map.of('F',"modern_ite:voucher_fishing",'P',"modern_ite:voucher_planting",'V',"modern_ite:voucher_villager"));
        smelt(h,"minecraft:coal_block","modern_ite:diamond_chunk");smelt(h,"modern_ite:maple_log","minecraft:charcoal");
        smelt(h,"modern_ite:nether_adamantium_ore","mite:adamantium_ingot");h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void vibraniumFurnaceRequiresNetheriteInBothFormerObsidianSlots(GameTestHelper h) {
        var ingredients = new ArrayList<ItemStack>();
        for (String id : new String[]{"mite:vibranium_ingot", "minecraft:netherite_ingot", "mite:adamantium_ingot",
                "minecraft:diamond", "mite:netherrack_furnace", "minecraft:diamond",
                "mite:adamantium_ingot", "minecraft:netherite_ingot", "mite:vibranium_ingot"})
            ingredients.add(stack(id));
        var recipe = (CraftingRecipe)h.getLevel().getRecipeManager().byKey(ExtremeContent.id("vibranium_furnace"))
                .orElseThrow().value();
        h.assertTrue(recipe.matches(CraftingInput.of(3, 3, ingredients), h.getLevel()),
                "Both netherite ingots match the registered furnace recipe");
        for (int slot : new int[]{1, 7}) {
            ingredients.set(slot, new ItemStack(Items.OBSIDIAN));
            h.assertTrue(!recipe.matches(CraftingInput.of(3, 3, ingredients), h.getLevel()),
                    "Either former obsidian slot independently requires a netherite ingot");
            ingredients.set(slot, new ItemStack(Items.NETHERITE_INGOT));
        }
        ingredients.set(1, new ItemStack(Items.OBSIDIAN));
        ingredients.set(7, new ItemStack(Items.OBSIDIAN));
        h.assertTrue(!recipe.matches(CraftingInput.of(3, 3, ingredients), h.getLevel()),
                "The old two-obsidian furnace recipe no longer matches");
        h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void netherAdamantiumDropsRawMetalWithSourceFortuneAndSilkTouch(GameTestHelper h) {
        var state = ExtremeContent.NETHER_ADAMANTIUM.get().defaultBlockState();
        BlockPos pos = h.absolutePos(new BlockPos(1, 1, 1));
        ItemStack pick = stack("mite:mithril_pickaxe");
        Item raw = item("mite:raw_adamantium");
        var enchantments = h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        for (int sample = 0; sample < 24; sample++) {
            var ordinary = Block.getDrops(state, h.getLevel(), pos, null, null, pick);
            h.assertTrue(ordinary.size() == 1 && ordinary.getFirst().is(raw) && ordinary.getFirst().getCount() == 1,
                    "Ordinary nether adamantium mining returns one existing raw adamantium");
        }
        pick.enchant(enchantments.getHolderOrThrow(Enchantments.FORTUNE), 10);
        for (int sample = 0; sample < 24; sample++) {
            var fortune = Block.getDrops(state, h.getLevel(), pos, null, null, pick);
            h.assertTrue(fortune.size() == 1 && fortune.getFirst().is(raw) && fortune.getFirst().getCount() == 2,
                    "The shared source fortune rule grants one guaranteed extra raw metal at level ten");
        }
        var explosion = state.getDrops(new LootParams.Builder(h.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, pick)
                .withParameter(LootContextParams.EXPLOSION_RADIUS, 1F));
        h.assertTrue(explosion.size() == 1 && explosion.getFirst().is(raw) && explosion.getFirst().getCount() == 1,
                "Explosion loot receives no fortune copies even when a tool is supplied");
        pick.enchant(enchantments.getHolderOrThrow(Enchantments.SILK_TOUCH), 1);
        var silk = Block.getDrops(state, h.getLevel(), pos, null, null, pick);
        h.assertTrue(silk.size() == 1 && silk.getFirst().is(ExtremeContent.NETHER_ADAMANTIUM.get().asItem())
                && silk.getFirst().getCount() == 1, "Silk touch takes precedence and returns one nether ore block");
        h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void netherAdamantiumNativeDropEventsRetainHarvestExperience(GameTestHelper h) {
        var level = h.getLevel();
        var state = ExtremeContent.NETHER_ADAMANTIUM.get().defaultBlockState();
        BlockPos pos = h.absolutePos(new BlockPos(1, 1, 1));
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var enchantments = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        ItemStack ordinary = stack("mite:mithril_pickaxe");
        ItemStack fortune = ordinary.copy();
        fortune.enchant(enchantments.getHolderOrThrow(Enchantments.FORTUNE), 10);
        ItemStack silk = fortune.copy();
        silk.enchant(enchantments.getHolderOrThrow(Enchantments.SILK_TOUCH), 1);
        var observations = new ArrayList<BlockDropsEvent>();
        Consumer<BlockDropsEvent> observe = event -> {
            if (event.getLevel() == level && event.getPos().equals(pos)) {
                observations.add(event);
                event.setCanceled(true);
            }
        };
        boolean previousDrops = level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS);
        level.getGameRules().getRule(GameRules.RULE_DOBLOCKDROPS).set(true, level.getServer());
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, BlockDropsEvent.class, observe);
        try {
            for (ItemStack tool : new ItemStack[]{ordinary, fortune, silk}) for (int sample = 0; sample < 16; sample++) {
                observations.clear();
                Block.dropResources(state, level, pos, null, player, tool);
                h.assertValueEqual(observations.size(), 1, "Each real drop transaction fires one native event");
                var event = observations.getFirst();
                h.assertValueEqual(event.getDrops().size(), 1, "The native event contains one material stack");
                ItemStack drop = event.getDrops().getFirst().getItem();
                if (tool == silk) {
                    h.assertTrue(drop.is(ExtremeContent.NETHER_ADAMANTIUM.get().asItem()) && drop.getCount() == 1,
                            "The native silk transaction returns its one ore block");
                    h.assertValueEqual(event.getDroppedExperience(), 0, "Silk touch suppresses native harvest XP");
                } else {
                    h.assertTrue(drop.is(item("mite:raw_adamantium")) && drop.getCount() == (tool == fortune ? 2 : 1),
                            "The native mining transaction delivers the expected raw-metal quantity");
                    h.assertTrue(event.getDroppedExperience() >= 3 && event.getDroppedExperience() <= 7,
                            "Ordinary and fortune mining retain the ore's original three-to-seven harvest XP");
                }
            }
        } finally {
            NeoForge.EVENT_BUS.unregister(observe);
            level.getGameRules().getRule(GameRules.RULE_DOBLOCKDROPS).set(previousDrops, level.getServer());
        }
        h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void netherAdamantiumRawMetalSmeltsAtHeatFourInTheExistingFurnace(GameTestHelper h) {
        BlockPos orePos = h.absolutePos(new BlockPos(1, 1, 1));
        var drops = Block.getDrops(ExtremeContent.NETHER_ADAMANTIUM.get().defaultBlockState(), h.getLevel(),
                orePos, null, null, stack("mite:mithril_pickaxe"));
        ItemStack raw = drops.getFirst().copy();
        h.assertTrue(raw.is(item("mite:raw_adamantium")), "The actual mined output enters the smelting regression");
        smelt(h, "mite:raw_adamantium", "mite:adamantium_ingot");
        h.assertValueEqual(FurnaceThermalController.requiredHeat(raw), 4,
                "The reused raw metal retains the base adamantium heat tier");
        h.assertValueEqual(FurnaceThermalController.requiredHeat(stack("modern_ite:nether_adamantium_ore")), 4,
                "Silk-touched nether ore retains the same heat tier");
        BlockPos furnacePos = h.absolutePos(new BlockPos(2, 2, 2));
        h.getLevel().setBlockAndUpdate(furnacePos.north(), Blocks.AIR.defaultBlockState());
        h.getLevel().setBlockAndUpdate(furnacePos, MiteFurnaces.NETHERRACK_FURNACE.get().defaultBlockState());
        var furnace = (AbstractFurnaceBlockEntity)h.getLevel().getBlockEntity(furnacePos);
        furnace.setItem(0, raw);
        furnace.setItem(1, new ItemStack(Items.COAL));
        for (int tick = 0; tick < 200; tick++)
            AbstractFurnaceBlockEntity.serverTick(h.getLevel(), furnacePos, h.getLevel().getBlockState(furnacePos), furnace);
        h.assertTrue(furnace.getItem(0).getCount() == 1 && furnace.getItem(2).isEmpty()
                && furnace.getItem(1).is(Items.COAL), "Cold fuel cannot consume or smelt the mined raw metal");
        furnace.setItem(1, new ItemStack(Items.BLAZE_ROD));
        for (int tick = 0; tick < 199; tick++)
            AbstractFurnaceBlockEntity.serverTick(h.getLevel(), furnacePos, h.getLevel().getBlockState(furnacePos), furnace);
        h.assertTrue(furnace.getItem(0).getCount() == 1 && furnace.getItem(2).isEmpty(),
                "Heat-four raw metal smelting waits for the complete source furnace cycle");
        AbstractFurnaceBlockEntity.serverTick(h.getLevel(), furnacePos, h.getLevel().getBlockState(furnacePos), furnace);
        h.assertTrue(furnace.getItem(0).isEmpty() && furnace.getItem(2).is(item("mite:adamantium_ingot"))
                && furnace.getItem(2).getCount() == 1, "One mined raw adamantium completes as one ingot on tick 200");
        h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void bothNewOresEnforceSourceHarvestLevelFourThroughTheRealEventBus(GameTestHelper h) {
        var player=h.makeMockPlayer(GameType.SURVIVAL);
        for (var ore : new Block[]{ExtremeContent.RED_ORE.get(),ExtremeContent.NETHER_ADAMANTIUM.get()}) {
            var state=ore.defaultBlockState();
            h.assertTrue(state.is(BlockTags.MINEABLE_WITH_PICKAXE)&&state.is(BlockTags.NEEDS_DIAMOND_TOOL),"New ore has its actual modern mining tags");
            for (String tool : new String[]{"minecraft:iron_pickaxe","mite:ancient_metal_pickaxe","mite:mithril_pickaxe","mite:adamantium_pickaxe","mite:vibranium_pickaxe","mite:mithril_war_hammer","mite:mithril_axe"}) {
                ItemStack held=stack(tool);var definition=MiteTools.definition(held);
                boolean qualifies=definition.harvestLevel()>=4&&(tool.endsWith("_pickaxe")||tool.endsWith("_war_hammer"));
                player.setItemInHand(InteractionHand.MAIN_HAND,held);
                var event=NeoForge.EVENT_BUS.post(new PlayerEvent.HarvestCheck(player,state,h.getLevel(),h.absolutePos(new BlockPos(1,1,1)),true));
                h.assertTrue(event.canHarvest()==qualifies,"Actual ore harvest gate matches source level4 and mining family: "+tool);
            }
        }h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void placedRedDiamondOreCannotMultiplyItsGemEvenWithFortuneTen(GameTestHelper h) {
        var enchants=h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        ItemStack pick=stack("mite:mithril_pickaxe");pick.enchant(enchants.getHolderOrThrow(Enchantments.FORTUNE),10);
        BlockPos pos=h.absolutePos(new BlockPos(1,1,1));
        var natural=ExtremeContent.RED_ORE.get().defaultBlockState();
        var context=new BlockPlaceContext(h.getLevel(),h.makeMockPlayer(GameType.SURVIVAL),InteractionHand.MAIN_HAND,
                new ItemStack(ExtremeContent.RED_ORE.get()),new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false));
        var placed=ExtremeContent.RED_ORE.get().getStateForPlacement(context);
        h.assertTrue(placed.getValue(RedDiamondOreBlock.PLACED)&&!natural.getValue(RedDiamondOreBlock.PLACED),"Actual player placement marks the ore while generated defaults remain natural");
        for (int i=0;i<24;i++) {
            var nativeDrops=Block.getDrops(natural,h.getLevel(),pos,null,null,pick);
            var placedDrops=Block.getDrops(placed,h.getLevel(),pos,null,null,pick);
            h.assertTrue(nativeDrops.size()==1&&nativeDrops.getFirst().is(ExtremeContent.FANCY_RED.get())&&nativeDrops.getFirst().getCount()==2,
                    "Natural source fortune10 guarantees two gems using its 10-percent-per-level curve");
            h.assertTrue(placedDrops.size()==1&&placedDrops.getFirst().is(ExtremeContent.FANCY_RED.get())&&placedDrops.getFirst().getCount()==1,
                    "A player-placed ore returns exactly its one original gem on every roll");
        }
        pick.enchant(enchants.getHolderOrThrow(Enchantments.SILK_TOUCH),1);
        var silk=Block.getDrops(placed,h.getLevel(),pos,null,null,pick);
        h.assertTrue(silk.size()==1&&silk.getFirst().is(ExtremeContent.RED_ORE.get().asItem())&&silk.getFirst().getCount()==1,"Silk touch still returns exactly one ore item");h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void everyAvailableItemHasARealRecipeOrAnExplicitRuntimeOrWorldRoute(GameTestHelper h) {
        Set<Item> results=new HashSet<>();
        for(var holder:h.getLevel().getRecipeManager().getRecipes()) {
            ItemStack result=holder.value().getResultItem(h.getLevel().registryAccess());if(!result.isEmpty())results.add(result.getItem());
            if(holder.id().getNamespace().equals(ModernIte.MOD_ID))for(var ingredient:holder.value().getIngredients())
                if(!ingredient.isEmpty())h.assertTrue(ingredient.getItems().length>0,"Loaded source recipe has a resolved item/tag ingredient: "+holder.id());
        }
        Set<String> worldOrRuntime=Set.of("fancy_red_ore","nether_adamantium_ore","maple_log","maple_leaves","maple_sapling",
                "voucher_fishing","voucher_planting","voucher_villager","crossbow","wither_treasure","yellow_heart");
        // ExtremeDeathAndExplosionGameTests verifies the dragon zombie's guaranteed yellow heart.
        // WitherEncounterGameTests audits the treasure's enhanced-only death-event acquisition route.
        for(var entry:BuiltInRegistries.ITEM.entrySet()) {
            ResourceLocation id=entry.getKey().location();Item item=entry.getValue();if(!id.getNamespace().equals(ModernIte.MOD_ID)||item instanceof SpawnEggItem)continue;
            if (item == ExtremeContent.BUCKET_HELMET.get()) continue; // Worn by the bucket zombie.
            h.assertTrue(results.contains(item)||worldOrRuntime.contains(id.getPath())||item instanceof EnhanceGemItem gem&&gem.rank==1,
                    "Every available extension item has a loaded recipe or a specifically audited runtime route: "+id);
        }
        // These exceptions are backed by the actual loaded biome data, leaf loot and monster equipment.
        var forest=h.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.FOREST).value();
        boolean maple=forest.getGenerationSettings().features().stream().flatMap(set->set.stream())
                .anyMatch(holder->holder.unwrapKey().map(key->key.location().equals(ExtremeContent.id("maple"))).orElse(false));
        h.assertTrue(maple,"The maple placed feature is really added to forest generation");
        var underworld=h.getLevel().registryAccess().registryOrThrow(Registries.BIOME).get(ResourceLocation.fromNamespaceAndPath("mite","underworld"));
        var nether=h.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(Biomes.NETHER_WASTES).value();
        h.assertTrue(underworld!=null&&underworld.getGenerationSettings().features().stream().flatMap(set->set.stream())
                .anyMatch(holder->holder.unwrapKey().map(key->key.location().equals(ExtremeContent.id("fancy_red_ore"))).orElse(false)),"Red diamond ore really enters the underworld's generation");
        h.assertTrue(nether.getGenerationSettings().features().stream().flatMap(set->set.stream())
                .anyMatch(holder->holder.unwrapKey().map(key->key.location().equals(ExtremeContent.id("nether_adamantium_ore"))).orElse(false)),"Nether adamantium ore really enters nether biome generation");
        h.assertTrue(stack("modern_ite:maple_log").is(ItemTags.LOGS)&&stack("modern_ite:maple_planks").is(ItemTags.PLANKS),"Maple enters existing wood crafting tags");
        ItemStack mapleLeaves=stack("modern_ite:maple_leaves");
        h.assertValueEqual(mapleLeaves.getItem().components().get(DataComponents.MAX_STACK_SIZE),8,"The real maple-leaf item receives the shared eight-leaf registry default");
        h.assertValueEqual(mapleLeaves.getMaxStackSize(),8,"Actual maple-leaf inventory operations use the eight-item cap");
        mapleLeaves.setCount(8);
        ItemStack loadedLeaves=ItemStack.parse(h.getLevel().registryAccess(),mapleLeaves.save(h.getLevel().registryAccess())).orElseThrow();
        h.assertTrue(loadedLeaves.is(mapleLeaves.getItem())&&loadedLeaves.getCount()==8,"Saving and loading preserves the complete maple-leaf stack");
        h.assertValueEqual(loadedLeaves.getMaxStackSize(),8,"Saved maple leaves retain the same shared eight-item cap");
        var leaves=ExtremeContent.MAPLE_LEAVES.get().defaultBlockState();BlockPos pos=h.absolutePos(new BlockPos(1,1,1));int saplings=0;
        for(int i=0;i<400;i++)for(ItemStack drop:Block.getDrops(leaves,h.getLevel(),pos,null))if(drop.is(ExtremeContent.MAPLE_SAPLING.get().asItem()))saplings+=drop.getCount();
        h.assertTrue(saplings>0,"Actual natural maple-leaf loot can renew the tree from saplings");
        var mob = ExtremeMobs.type(ExtremeKind.ZOMBIE_IRON_BUCKET).create(h.getLevel());
        MobAbilities.initialize(mob, (ExtremeMob) mob);
        var helmet = mob.getItemBySlot(EquipmentSlot.HEAD);
        h.assertTrue(helmet.is(ExtremeContent.BUCKET_HELMET.get()) && !MobEquipmentDrops.canDrop(mob, 1F, helmet),
                "The bucket zombie wears its iron helmet but cannot drop it as natural equipment");
        mob.discard();
        h.succeed();
    }
}
