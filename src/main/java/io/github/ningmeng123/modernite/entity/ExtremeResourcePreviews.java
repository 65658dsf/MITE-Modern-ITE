package io.github.ningmeng123.modernite.entity;

import io.github.ningmeng123.mite.api.ResourcePreviews;
import io.github.ningmeng123.mite.entity.MobEquipmentDrops;
import io.github.ningmeng123.mite.entity.MobKind;
import io.github.ningmeng123.mite.entity.R196Mob;
import io.github.ningmeng123.modernite.content.ExtremeContent;
import io.github.ningmeng123.modernite.content.wither.WitherEncounters;
import io.github.ningmeng123.modernite.content.wither.WitherTreasureContent;
import io.github.ningmeng123.modernite.content.wither.WitherTreasureRewards;
import io.github.ningmeng123.modernite.gear.ExtremeGear;
import io.github.ningmeng123.modernite.gear.GemType;
import io.github.ningmeng123.modernite.economy.EconomyRules;
import io.github.ningmeng123.modernite.economy.ExtremeEconomy;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/** Event rewards in addition to each species' own table, without rolling a death in a client world. @author NingMeng123 */
public enum ExtremeResourcePreviews implements ResourcePreviews {
    INSTANCE;

    @Override public boolean replacesPlayerDrop(Mob mob, Item item) {
        return mob instanceof R196Mob source && source.miteKind() == MobKind.REVENANT && item == Items.ROTTEN_FLESH;
    }

    @Override public void mobDrops(Mob mob, Consumer<Drop> out) {
        if (mob instanceof ExtremeMob extreme) {
            switch (extreme.extremeKind()) {
                case SKELETON_FAST_ARROW, SKELETON_LIGHTNING, SKELETON_FLOATING, SKELETON_BLAZE -> equipment(out, Items.BOW);
                case SKELETON_KNOCKBACK -> equipment(out, Items.WOODEN_SWORD);
                case SKELETON_ZOMBIE -> {
                    equipment(out, Items.BOW);
                    equipment(out, item("mite:rusted_iron_sword"));
                }
                case ZOMBIE_PUMPKIN -> equipment(out, Items.CARVED_PUMPKIN);
                default -> { }
            }
            switch (extreme.extremeKind()) {
                case MIRROR_SKELETON, MIRROR_ZOMBIE, ZOMBIE_DOOR -> out.accept(scaled(Items.EMERALD, 0));
                case MINER_ZOMBIE -> out.accept(scaled(Items.IRON_NUGGET, 0));
                case EXCHANGER -> {
                    out.accept(new Drop(Items.ENDER_PEARL, 1, 1, 1F, false));
                    out.accept(player(item("mite:iron_arrow"), 3, 3));
                }
                case DRAGON_ZOMBIE -> out.accept(new Drop(ExtremeContent.YELLOW_HEART.get(), 1, 1, 1F, false));
                case ZOMBIE_LORD, SKELETON_ELITE_LORD -> out.accept(scaled(Items.DIAMOND, 1));
                case ZOMBIE_ELITE_LORD -> out.accept(scaled(Items.EMERALD, 1));
                case ZOMBIE_PIGMAN_LORD -> out.accept(scaled(Items.QUARTZ, 1));
                case UNDYING_ZOMBIE_EMPEROR -> {
                    out.accept(player(Items.DIAMOND, 2, 4));
                    out.accept(player(item("mite:mithril_ingot"), 2, 2));
                    out.accept(player(item("mite:adamantium_ingot"), 1, 1));
                    out.accept(player(item("mite:vibranium_nugget"), 1, 4));
                }
                case ANNIHILATION_SKELETON -> {
                    out.accept(player(item("mite:vibranium_nugget"), 2, 2));
                    out.accept(player(Items.DIAMOND, 2, 2));
                }
                case DARK_IRON_GOLEM -> {
                    out.accept(player(Items.DIAMOND, 1, 2));
                    out.accept(player(item("mite:adamantium_nugget"), 1, 8));
                }
                case ZOMBIE_CALLER -> {
                    out.accept(player(Items.ROTTEN_FLESH, 2, 3));
                    out.accept(player(Items.IRON_NUGGET, 1, 8));
                    for (Item food : List.of(Items.BREAD, Items.APPLE, Items.COOKED_BEEF, Items.COOKED_CHICKEN, Items.PUMPKIN_PIE))
                        out.accept(new Drop(food, 1, 1, .2F, true));
                }
                case BLACK_INFERNAL_CREEPER -> out.accept(player(item("modern_ite:resurrection_array"), 1, 1));
                case RANDOM_ZOMBIE -> out.accept(new Drop(Items.EMERALD, 1, 1, 1, false));
                case WITCH_LORD, WANDERING_WITCH -> {
                    if (extreme.extremeKind() == ExtremeKind.WITCH_LORD)
                        out.accept(new Drop(Items.ENCHANTED_GOLDEN_APPLE, 2, 2, 1, false));
                    out.accept(new Drop(item("mite:adamantium_nugget"), 1, 3, 1, false));
                    out.accept(new Drop(Items.NETHER_WART, 4, 4, 1, false));
                }
                case SKELETON_ZOMBIE -> out.accept(new Drop(Items.ROTTEN_FLESH, 1, 1, .5F, false, "mite.jer.flesh"));
                case WITHER_SKELETON_ARROW -> {
                    out.accept(new Drop(Items.COAL, 1, 1, 1F / 3, false));
                    out.accept(new Drop(Items.WITHER_SKELETON_SKULL, 1, 1, .05F, true));
                }
                case ZOMBIE_GHAST -> out.accept(new Drop(Items.GHAST_TEAR, 1, 1, .08F, false));
                case SKELETON_BLAZE -> out.accept(new Drop(Items.BLAZE_POWDER, 1, 1, .05F, false));
                case ZOMBIE_BOSS -> {
                    out.accept(new Drop(Items.DIAMOND, 1, 1, 1, false, "mite.jer.boss_diamond"));
                    out.accept(new Drop(Items.ENCHANTED_BOOK, 1, 1, 1, false, "mite.jer.boss_book"));
                }
                default -> { }
            }
        }
        if (mob instanceof R196Mob source) {
            switch (source.miteKind()) {
                case REVENANT -> out.accept(player(Items.LAPIS_LAZULI, 1, 3));
                case INFERNAL_CREEPER -> {
                    out.accept(player(Items.TNT, 1, 2));
                    out.accept(new Drop(Items.BLAZE_POWDER, 1, 1, .05F, true));
                }
                case DEMON_SPIDER -> out.accept(new Drop(Items.BLAZE_POWDER, 1, 1, .05F, true));
                case PHASE_SPIDER -> out.accept(new Drop(Items.ENDER_PEARL, 1, 1, .05F, true));
                case EARTH_ELEMENTAL -> {
                    out.accept(new Drop(Items.OAK_PLANKS, 1, 1, 1, false, "mite.jer.material"));
                    out.accept(new Drop(item("mite:ancient_metal_ingot"), 1, 1, 1, false, "mite.jer.material"));
                }
                default -> { }
            }
        }
        if (mob.getType() == EntityType.GIANT) {
            out.accept(new Drop(item("mite:ancient_metal_nugget"), 4, 5, 1, true, "mite.jer.before_128"));
            out.accept(new Drop(item("mite:mithril_ingot"), 1, 1, 1, true, "mite.jer.after_128"));
        }
        if (mob.getType() == EntityType.VILLAGER)
            out.accept(new Drop(ExtremeContent.VILLAGER_VOUCHER.get(), 1, 1, .15F, false, "mite.jer.trade_bonus"));
        if (mob.getType() == EntityType.WITHER)
            out.accept(new Drop(WitherTreasureContent.TREASURE.get(), WitherEncounters.TREASURE_COUNT,
                    WitherEncounters.TREASURE_COUNT, 1, false, "mite.jer.enhanced"));
        if (LordTrimDrops.isLord(mob)) {
            float chance = LordTrimDrops.DROP_CHANCE_PERCENT / (100F * LordTrimDrops.TEMPLATES.size());
            for (Item trim : LordTrimDrops.TEMPLATES) out.accept(new Drop(trim, 1, 1, chance, false, "mite.jer.trim"));
        }
        Item head = mob instanceof WitherSkeleton ? Items.WITHER_SKELETON_SKULL
                : mob instanceof AbstractSkeleton ? Items.SKELETON_SKULL
                : mob instanceof Zombie ? Items.ZOMBIE_HEAD : mob instanceof Creeper ? Items.CREEPER_HEAD : null;
        if (head != null) out.accept(new Drop(head, 0, 1, 1, true, "mite.jer.beheading"));
    }

    private static void equipment(Consumer<Drop> out, Item item) {
        if (!MobEquipmentDrops.blocksNaturalDrop(new ItemStack(item)))
            out.accept(new Drop(item, 0, 1, 1, false, "jer.equipmentDrop.text"));
    }

    private static Drop player(Item item, int min, int max) { return new Drop(item, min, max, 1, true); }
    private static Drop scaled(Item item, int min) {
        return new Drop(item, min, 3, 1, true, min == 0 ? "mite.jer.day_32" : "mite.jer.lord_days");
    }
    private static Item item(String id) { return MobAbilities.item(id).getItem(); }

    @Override public List<RewardPool> rewardPools() {
        var gems = new ArrayList<Drop>();
        var treasure = new ArrayList<Drop>();
        var types = GemType.values();
        for (var type : types) gems.add(new Drop(ExtremeGear.gem(type, 1).getItem(), 1, 1, 1F / types.length, false));
        var tickets = new java.util.EnumMap<WitherTreasureRewards.Reward, Integer>(WitherTreasureRewards.Reward.class);
        for (int i = 0; i < 100; i++) tickets.merge(WitherTreasureRewards.reward(i), 1, Integer::sum);
        tickets.forEach((reward, count) -> {
            float chance = count / 100F;
            switch (reward) {
                case DIAMONDS -> treasure.add(new Drop(Items.DIAMOND, 10, 20, chance, false));
                case ENCHANTED_BOOK -> treasure.add(new Drop(Items.ENCHANTED_BOOK, 1, 1, chance, false, "mite.jer.max_book"));
                case GEM_3, GEM_4, GEM_5, GEM_6 -> {
                    int rank = switch (reward) { case GEM_3 -> 3; case GEM_4 -> 4; case GEM_5 -> 5; default -> 6; };
                    for (var type : types) treasure.add(new Drop(ExtremeGear.gem(type, rank).getItem(), 1, 1, chance / types.length, false));
                }
            }
        });
        return List.of(new RewardPool(ExtremeGear.GEM_BOX.get().getDescriptionId(), gems),
                new RewardPool(WitherTreasureContent.TREASURE.get().getDescriptionId(), treasure));
    }

    @Override public void fishingDrops(Consumer<Drop> out) {
        for (var row : EconomyRules.CATCHES)
            out.accept(new Drop(item(row.id()), 1, 1, (float)row.weight() / EconomyRules.TOTAL_CATCH_WEIGHT, false));
    }
    @Override public void cropDrops(Consumer<Drop> out) {
        out.accept(new Drop(ExtremeContent.PLANTING_VOUCHER.get(), 1, 1, 1F / 50, false));
    }
    @Override public void adjustTrades(MerchantOffers offers) { IteMobSettingsRules.adjustWoolTrades(offers); }
    @Override public void additionalTrades(Villager villager, Consumer<MerchantOffer> output) {
        ExtremeEconomy.preview(villager, output);
    }
}
