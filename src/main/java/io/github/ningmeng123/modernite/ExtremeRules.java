package io.github.ningmeng123.modernite;

import java.util.*;
import io.github.ningmeng123.mite.api.MiteExtensions;
import io.github.ningmeng123.mite.rules.*;
import io.github.ningmeng123.mite.worldgen.*;
import io.github.ningmeng123.modernite.content.*;
import io.github.ningmeng123.modernite.entity.ExtremeMob;
import io.github.ningmeng123.modernite.entity.ExtremeMobs;
import io.github.ningmeng123.modernite.entity.ExtremeKind;
import io.github.ningmeng123.modernite.entity.RabidDog;
import io.github.ningmeng123.modernite.entity.SpawnPopulation;
import io.github.ningmeng123.modernite.entity.IteReferenceSpawns;
import io.github.ningmeng123.modernite.config.IteSpawnConfig;
import io.github.ningmeng123.mite.worldgen.ConfiguredMonsterSpawns;
import io.github.ningmeng123.modernite.world.ExtremeWorldState;
import io.github.ningmeng123.modernite.gear.ExtremeGear;
import io.github.ningmeng123.modernite.enchantment.ExtremeEnchantments;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;

/** One provider owns all extension decisions; the base scheduler remains authoritative. @author NingMeng123 */
public final class ExtremeRules implements MiteExtensions.Policy {
    @Override public io.github.ningmeng123.mite.api.ResourcePreviews resourcePreviews() {
        return io.github.ningmeng123.modernite.entity.ExtremeResourcePreviews.INSTANCE;
    }
    private static final Set<String> DAMAGE_ENCHANTMENTS = Set.of(
            "minecraft:sharpness", "minecraft:smite", "minecraft:bane_of_arthropods");
    @Override public int gemSacrificeExperience(ItemStack stack,int original) { return io.github.ningmeng123.modernite.item.IteItemRules.gemSacrificeExperience(stack,original); }
    @Override public boolean canSacrificeGem(Player player,ItemStack stack,boolean original) { return io.github.ningmeng123.modernite.item.IteItemRules.canSacrificeGem(player,stack,original); }
    @Override public int foodUseDuration(ItemStack stack,LivingEntity user,int original) { return io.github.ningmeng123.modernite.item.IteItemRules.foodUseDuration(stack,user,original); }
    @Override public void portalUsed(net.minecraft.server.level.ServerPlayer player,BlockPos entry) { io.github.ningmeng123.modernite.item.IteItemRules.portalUsed(player,entry); }
    @Override public int breedingExperience(net.minecraft.world.entity.animal.Animal parent,int original) { return io.github.ningmeng123.modernite.entity.IteMobSettingsRules.breedingExperience(parent,original); }
    @Override public float creeperExplosionRadius(net.minecraft.world.entity.monster.Creeper creeper,float original) { return io.github.ningmeng123.modernite.entity.IteMobSettingsRules.creeperExplosionRadius(creeper,original); }
    @Override public void villagerOffers(net.minecraft.world.entity.npc.Villager villager,net.minecraft.world.item.trading.MerchantOffers offers) { io.github.ningmeng123.modernite.entity.IteMobSettingsRules.villagerOffers(villager,offers); }
    @Override public boolean mobDefense(Mob mob,boolean original) { return original && io.github.ningmeng123.modernite.config.IteConfig.bool("mob_defense"); }
    @Override public boolean alwaysHostileVariant(Mob mob) {
        return mob instanceof RabidDog || mob instanceof ExtremeMob extreme
                && (extreme.extremeKind()==ExtremeKind.ZOMBIE_PIGMAN_LORD || extreme.extremeKind()==ExtremeKind.DARK_IRON_GOLEM);
    }
    @Override public boolean huntsVillagers(Mob mob) {
        return mob.getType()==EntityType.GIANT || mob.getType()==EntityType.ZOMBIFIED_PIGLIN
                || mob instanceof ExtremeMob extreme && (extreme.extremeKind()==ExtremeKind.ZOMBIE_PIGMAN_LORD
                || extreme.extremeKind()==ExtremeKind.DARK_IRON_GOLEM);
    }
    @Override public boolean earlyEquipmentArcher(Mob mob,boolean original) {
        if(!(mob instanceof io.github.ningmeng123.modernite.entity.ExtremeMob extreme))return original;
        return switch(extreme.extremeKind()) {
            case MIRROR_SKELETON,SKELETON_FAST_ARROW,SKELETON_LIGHTNING,SKELETON_FLOATING,
                    SKELETON_BLAZE,WITHER_SKELETON_ARROW,SKELETON_ZOMBIE -> true;
            default -> false;
        };
    }
    @Override public void clearEarlySpawnEquipment(Mob mob) { io.github.ningmeng123.modernite.entity.MobAbilities.clearEarlySpawnEquipment(mob); }
    @Override public float playerInWallDamage(Player player,float original) { return (float)io.github.ningmeng123.modernite.config.IteConfig.number("in_wall_damage_for_player"); }
    @Override public int fishingExperience(Player player,int original) { return io.github.ningmeng123.modernite.config.IteConfig.integer("fishing_xp"); }
    @Override public boolean canDisarmPlayer(Player attacker,Player target,boolean original) { return original || io.github.ningmeng123.modernite.config.IteConfig.bool("player_disarm_player"); }
    public static void register(IEventBus bus) { MiteExtensions.register(new ExtremeRules()); }
    public static long currentDay(ServerLevel level) { return ExtremeCalendar.day(level.getServer().overworld().getDayTime()); }
    public static boolean blood(ServerLevel level) { return level.dimension().equals(Level.OVERWORLD)&&ExtremeCalendar.blood(currentDay(level)); }
    @Override public LunarCalendar.State calendar(LunarCalendar.State state) {
        if(!state.overworld())return state;
        long day=state.day();
        var event=day==128?LunarCalendar.Event.BLUE:ExtremeCalendar.blood(day)?LunarCalendar.Event.BLOOD:day==120?LunarCalendar.Event.MOON_DOG:ExtremeCalendar.blood(day+3)?LunarCalendar.Event.HARVEST:LunarCalendar.Event.ORDINARY;
        return new LunarCalendar.State(day,state.phase(),true,state.night(),event);
    }
    @Override public long bloodMoonCount(long day,long original) { return ExtremeCalendar.bloodCount(day); }
    @Override public boolean referenceSpawningSettings(boolean original) { return IteReferenceSpawns.enabled(); }
    @Override public boolean referenceHostileSpawning(ServerLevel level,boolean original) { return referenceSpawningSettings(original); }
    @Override public boolean extremeHostileSpawning() { return true; }
    @Override public boolean configurableHostileSpawningSettings() { return true; }
    private static List<io.github.ningmeng123.modernite.config.IteConfig.Option> spawningOptions() {
        var priority=List.of("extreme_mob_spawn_limit_day","hostile_spawn_grace_ticks","natural_local_hostile_limit","full_moon_natural_local_hostile_limit",
                "blood_moon_natural_local_hostile_limit","local_hostile_limit","blood_moon_local_hostile_limit",
                "mob_max_spawn_count_chunk_base","mob_max_spawn_count_day_minimum","mob_max_spawn_count_day_maximum",
                "mob_max_spawn_count_increase_per_day","blood_moon_max_hostile_fraction","deep_hostile_cap_multiplier");
        return io.github.ningmeng123.modernite.config.IteConfig.options().stream().filter(option->option.path().contains("MobSpawning")
                ||Set.of("mob_spawner_speed_up_with_players","mob_spawner_extra_delay_reduction","giant_zombie_spawn_zombie_cooldown").contains(option.key()))
                .sorted(Comparator.comparingInt(option->priority.contains(option.key())?priority.indexOf(option.key()):priority.size())).toList();
    }
    @Override public List<MiteExtensions.SpawningControl> spawningControls() {
        return spawningOptions().stream().map(option->new MiteExtensions.SpawningControl(option.key(),"modern_ite.config."+option.key(),
                option.defaultValue(),option.minimum(),option.maximum())).toList();
    }
    @Override public Map<String,Object> spawningControlValues() {
        var result=new LinkedHashMap<String,Object>();
        spawningOptions().forEach(option->result.put(option.key(),io.github.ningmeng123.modernite.config.IteConfig.value(option.key())));
        return Map.copyOf(result);
    }
    @Override public boolean saveSpawningControls(Map<String,Object> values) {
        var options=spawningOptions();
        if(values==null||!values.keySet().equals(spawningControlValues().keySet()))return false;
        var validated=new LinkedHashMap<io.github.ningmeng123.modernite.config.IteConfig.Option,Object>();
        for(var option:options) {
            Object value=values.get(option.key());
            if(option.defaultValue() instanceof Boolean) {if(!(value instanceof Boolean))return false;}
            else if(!(value instanceof Number number)||!Double.isFinite(number.doubleValue())||number.doubleValue()<option.minimum()
                    ||number.doubleValue()>option.maximum()||option.defaultValue() instanceof Integer&&number.doubleValue()!=Math.rint(number.doubleValue()))return false;
            validated.put(option,option.validated(value));
        }
        return io.github.ningmeng123.modernite.config.IteConfig.saveOptions(validated);
    }
    @Override public MonsterSpawningSettings.Settings hostileSpawningSettings(MonsterSpawningSettings.Settings original) {
        var values=new HashMap<>(original.values());
        values.put(MonsterSpawningSettings.Option.HOSTILE_INTERVAL_TICKS.key(),io.github.ningmeng123.modernite.config.IteConfig.number("hostile_spawn_interval_ticks"));
        values.put(MonsterSpawningSettings.Option.DEEP_CHANCE_PERCENT.key(),io.github.ningmeng123.modernite.config.IteConfig.number("deep_spawn_chance_percent"));
        values.put(MonsterSpawningSettings.Option.SURFACE_CHANCE_PERCENT.key(),io.github.ningmeng123.modernite.config.IteConfig.number("surface_spawn_chance_percent"));
        values.put(MonsterSpawningSettings.Option.BLOOD_CHANCE_MULTIPLIER.key(),io.github.ningmeng123.modernite.config.IteConfig.number("blood_moon_spawn_chance_multiplier"));
        values.put(MonsterSpawningSettings.Option.DIMENSION_CHANCE_MULTIPLIER.key(),io.github.ningmeng123.modernite.config.IteConfig.number("other_dimension_spawn_chance_multiplier"));
        return MonsterSpawningSettings.Settings.from(values);
    }
    @Override public boolean independentHostileBudgets(ServerLevel level,boolean original) { return IteReferenceSpawns.enabled(); }
    public static int hostileCap(ServerLevel level,int chunks,boolean deep) {
        return ExtremeWorldState.graceActive(level)?0:ExtremeCalendar.configuredCap(currentDay(level),chunks,blood(level),deep,
                io.github.ningmeng123.modernite.config.IteConfig.number("blood_moon_max_hostile_fraction"),
                io.github.ningmeng123.modernite.config.IteConfig.number("mob_max_spawn_count_increase_per_day"),
                io.github.ningmeng123.modernite.config.IteConfig.integer("mob_max_spawn_count_chunk_base"),
                io.github.ningmeng123.modernite.config.IteConfig.integer("mob_max_spawn_count_day_minimum"),
                io.github.ningmeng123.modernite.config.IteConfig.integer("mob_max_spawn_count_day_maximum"),
                io.github.ningmeng123.modernite.config.IteConfig.number("deep_hostile_cap_multiplier"));
    }
    @Override public int monsterCap(ServerLevel level,boolean deep,int chunks,int original) { return hostileCap(level,chunks,deep); }
    @Override public float hostilePassProbability(ServerLevel level,boolean deep,float original) { return ExtremeWorldState.graceActive(level)?0:original; }
    public static int localHostileLimit(ServerLevel level) {
        return io.github.ningmeng123.modernite.config.IteConfig.integer(blood(level)?"blood_moon_local_hostile_limit":"local_hostile_limit");
    }
    @Override public int localDensity(ServerLevel level,Player player,int original) {
        int base=io.github.ningmeng123.modernite.config.IteConfig.integer("natural_local_hostile_limit");
        var moon=LunarCalendar.state(level.getDayTime(),level.dimension()==Level.OVERWORLD);
        int minimum=moon.bloodNight()?io.github.ningmeng123.modernite.config.IteConfig.integer("blood_moon_natural_local_hostile_limit"):
                moon.night()&&moon.phase()==0?io.github.ningmeng123.modernite.config.IteConfig.integer("full_moon_natural_local_hostile_limit"):base;
        int sourceY=player==null?64:R196SpawnRules.sourceY(player.getBlockY(),R196MobSpawning.underworld(level));
        double density=level.dimension()==Level.OVERWORLD?Math.max(base*(1D+(64-Math.max(0,sourceY))/32D),minimum):base;
        // The original value includes the base scheduler's stronghold proximity factor.
        int source=R196SpawnRules.referenceDensity(sourceY,level.dimension()==Level.OVERWORLD,!moon.night(),R196SpawnRules.moon(level.getDayTime(),level.dimension()==Level.OVERWORLD),0);
        double stronghold=source>0?Math.clamp((double)original/source,1D,2D):1D;
        return (int)Math.min(Integer.MAX_VALUE,Math.max(0D,density*stronghold));
    }
    @Override public int spawnGroups(MiteExtensions.SpawnContext context,int original) {
        if(context.category()!=R196SpawnRules.Category.MONSTER)return original;
        if(ExtremeWorldState.graceActive(context.level()))return 0;
        boolean blood=blood(context.level());
        int groups=io.github.ningmeng123.modernite.config.IteConfig.integer(blood?"blood_moon_hostile_spawn_groups":"hostile_spawn_groups");
        if(groups>0 && context.level().dimension()==Level.NETHER && context.level().getRandom().nextInt(5)<3)groups++;
        return groups;
    }
    @Override public int spawnAttempts(MiteExtensions.SpawnContext context,EntityType<?> selected,int original) {
        if(context.category()!=R196SpawnRules.Category.MONSTER)return original;
        if(ExtremeWorldState.graceActive(context.level()))return 0;
        int configured=io.github.ningmeng123.modernite.config.IteConfig.integer("hostile_spawn_attempts");
        if(configured==0)return 0;
        boolean blood=blood(context.level());
        // The LH byte counter wraps at 128 for a blood-moon phase spider. Finish this attempt only.
        if(original==64)return blood?0:configured*16;
        if(context.level().dimension()==Level.NETHER)return Math.min(configured+1,16);
        return blood?configured*2:configured;
    }
    private static boolean bloodMonster(MiteExtensions.SpawnContext context) {
        return context.category()==R196SpawnRules.Category.MONSTER&&blood(context.level());
    }
    @Override public int spawnJitter(MiteExtensions.SpawnContext context,int original) { return bloodMonster(context)?8:original; }
    @Override public int distantHostileSkipBound(MiteExtensions.SpawnContext context,int original) { return bloodMonster(context)?4:original; }
    @Override public boolean spawnDistance(MiteExtensions.SpawnContext context,BlockPos pos,double nearestSq,double spawnSq,boolean close,boolean original) {
        if(context.category()!=R196SpawnRules.Category.MONSTER)return original;
        if(!original||ExtremeWorldState.graceActive(context.level()))return false;
        return !blood(context.level())||spawnSq>=576&&nearestSq>=(close?144:1024);
    }
    @Override public boolean outdoorAllows(MiteExtensions.SpawnContext context,Mob mob,boolean original) {
        return bloodMonster(context)||original;
    }
    @Override public boolean ownsMonsterSpawnSettings(String entityId) { return IteSpawnConfig.owns(entityId); }
    @Override public double monsterSpawnMultiplier(EntityType<?> type,double original) {
        String id=BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
        return IteSpawnConfig.owns(id)?IteSpawnConfig.multiplier(id):original;
    }
    @Override public double monsterSpawnWeight(EntityType<?> type,double original) {
        String id=BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
        return IteSpawnConfig.owns(id)?IteSpawnConfig.weight(id,original):original;
    }
    @Override public R196MobSpawning.Entry naturalSpawnVariant(ServerLevel level,R196MobSpawning.Entry entry,net.minecraft.util.RandomSource random) {
        if(entry.type()!=EntityType.ZOMBIFIED_PIGLIN)return entry;
        var lord=ExtremeMobs.type(ExtremeKind.ZOMBIE_PIGMAN_LORD);
        // EXSpawnCondition replaces the selected group before placement, with no extra entity on finalize.
        if(!SpawnPopulation.automaticAllowed(level,lord)||ConfiguredMonsterSpawns.weight(lord,1D)==0D
                ||!ConfiguredMonsterSpawns.replacement(random,.2D,entry.type(),lord,()->random.nextInt(5)==0))return entry;
        return new R196MobSpawning.Entry(lord,null,entry.category(),entry.weight(),1,1,1,true);
    }
    @Override public List<R196MobSpawning.Entry> spawnPool(MiteExtensions.SpawnContext context,BlockPos pos,List<R196MobSpawning.Entry> original) {
        if(IteReferenceSpawns.enabled()) {
            return IteReferenceSpawns.pool(context,pos,original).stream().filter(entry->
                    !ExtremeWorldState.graceActive(context.level())||!SpawnPopulation.hostile(entry.type())).toList();
        }
        var result=new ArrayList<>(original);ExtremeMobs.addSpawnEntries(context,pos,result);
        result.removeIf(entry->!SpawnPopulation.automaticAllowed(context.level(),entry.type()));
        return List.copyOf(result);
    }
    @Override public double maximumHealth(Player player,double original) { return ExtremeGear.health(player,original); }
    @Override public int foodCapacity(Player player,int original) { return ExtremeGear.nutritionCapacity(player,original); }
    @Override public int gearMaximumLevel(ItemStack stack,int original) { return ExtremeGear.maximumGearLevel(stack,original); }
    @Override public float naturalRegeneration(Player player,float original) { return ExtremeGear.naturalRegeneration(player,original); }
    @Override public double armorSpeedBonus(Player player,double original) {
        return original + ExtremeGear.activeRank(player.getItemBySlot(EquipmentSlot.FEET),
                io.github.ningmeng123.modernite.gear.GemType.SPEED) * .05D;
    }
    @Override public float unbreakingNegationChance(ItemStack stack,float original) {
        return io.github.ningmeng123.modernite.gear.GemEffectRules.unbreakingNegationChance(original,
                ExtremeGear.activeRank(stack,io.github.ningmeng123.modernite.gear.GemType.DURABILITY));
    }
    @Override public long gearExperience(ItemStack stack,long original) { return ExtremeGear.gearExperience(stack,original); }
    @Override public int materialUpgradeIngots(ItemStack stack,int original) {
        var itemId=BuiltInRegistries.ITEM.getKey(stack.getItem());
        int cost=itemId.getNamespace().equals("modern_ite")&&itemId.getPath().startsWith("club_")?4:original;
        return io.github.ningmeng123.modernite.crafting.EquipmentSmithingRules.ingots(stack,cost);
    }
    @Override public float craftingDifficulty(ItemStack stack,float original) {
        var itemId=BuiltInRegistries.ITEM.getKey(stack.getItem());
        if(!itemId.getNamespace().equals("modern_ite"))return original;
        // Extreme EXItemsRegistryInit explicitly overrides every club's lowest
        // production difficulty. Recipe batches retain their own component sum.
        return switch(itemId.getPath()) {
            case "club_copper","club_silver","club_gold","club_iron","club_ancient_metal",
                    "club_mithril","club_adamantium","club_vibranium" -> 1F;
            case "iron_knife" -> 850F;
            case "ancient_metal_knife" -> 1650F;
            case "mithril_knife" -> 6450F;
            case "adamantium_knife" -> 25650F;
            default -> original;
        };
    }
    @Override public void preserve(ItemStack source,ItemStack result) { ExtremeGear.preserve(source,result);ExtremeEnchantments.preserveStack(source,result); }
    @Override public boolean isMaintenanceRecipe(net.minecraft.world.item.crafting.CraftingRecipe recipe) { return recipe instanceof io.github.ningmeng123.modernite.gear.ProtectionTomeRecipe; }
    @Override public boolean enchantmentSupported(Holder<Enchantment> enchantment,boolean original) { return ExtremeEnchantments.supported(enchantment,original); }
    @Override public boolean enchantmentApplicable(String id,ItemStack stack,boolean original) { return ExtremeEnchantments.applicable(id,stack,original); }
    @Override public boolean enchantmentsCompatible(String left,String right,boolean original) { return ExtremeEnchantments.compatible(left,right,original); }
    @Override public boolean tableEnchantmentsCompatible(ItemStack stack, Holder<Enchantment> left,
            Holder<Enchantment> right, boolean original) {
        if (original) return true;
        if (left.equals(right) || !io.github.ningmeng123.mite.enchantment.R196EnchantmentTable.vibranium(stack)) return false;
        String first = left.unwrapKey().map(key -> key.location().toString()).orElse("");
        String second = right.unwrapKey().map(key -> key.location().toString()).orElse("");
        return DAMAGE_ENCHANTMENTS.contains(first) && DAMAGE_ENCHANTMENTS.contains(second);
    }
    @Override public boolean anvilEnchantmentsCompatible(ItemStack stack, Holder<Enchantment> left,
            Holder<Enchantment> right, boolean original) {
        float capacity = io.github.ningmeng123.mite.crafting.WorkbenchRules.materialCapacity(
                io.github.ningmeng123.mite.progression.GearProgression.material(stack));
        return !left.equals(right) && (original || capacity >= 256F);
    }
    @Override public float enchantmentPowerMultiplier(float roll, float original) {
        return 1F + (roll - .75F) * .5F;
    }
    @Override public io.github.ningmeng123.mite.progression.GearAffixRules.Definition affixDefinition(ItemStack stack,Holder<Enchantment> enchantment,io.github.ningmeng123.mite.progression.GearAffixRules.Definition original) { return ExtremeEnchantments.affixDefinition(stack,enchantment,original); }
    @Override public boolean scalesMonsterDamage(Mob mob) {
        return !(mob instanceof ExtremeMob extreme) || extreme.extremeKind() != ExtremeKind.SKELETON_LIGHTNING;
    }
    @Override public R196FurnaceRules.Profile furnaceProfile(BlockState state, R196FurnaceRules.Profile original) {
        return state.getBlock() instanceof VibraniumFurnaceBlock furnace ? furnace.profile : original;
    }
    @Override public R196FurnaceRules.Fuel fuel(ItemStack stack,R196FurnaceRules.Fuel original) { return stack.is(ExtremeContent.BLAZE_COAL.get())?new R196FurnaceRules.Fuel(6800,5):original; }
    @Override public int requiredHeat(ItemStack stack,int original) {
        String id=BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        if(id.equals("modern_ite:nether_adamantium_ore"))return 4;
        if(id.equals("mite:vibranium_block")||id.equals("mite:adamantium_block"))return 5;
        if(id.equals("mite:mithril_block")||id.equals("mite:ancient_metal_block"))return 4;
        if(id.equals("minecraft:iron_block")||id.equals("minecraft:gold_block")||id.equals("minecraft:copper_block")||id.equals("mite:silver_block")||id.equals("modern_ite:fancy_red_ore"))return 3;
        if(id.equals("minecraft:coal_block")||id.startsWith("modern_ite:gem_shard"))return 3;
        return original;
    }
    @Override public void furnaceCooked(AbstractFurnaceBlockEntity furnace) {
        if(furnace instanceof VibraniumFurnaceEntity&&furnace.getLevel()!=null&&furnace.getLevel().random.nextFloat()<.05F){var output=furnace.getItem(2);if(!output.isEmpty()&&output.getCount()<output.getMaxStackSize())output.grow(1);}
    }
}
