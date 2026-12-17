package io.github.ningmeng123.modernite.entity;

import com.mojang.authlib.GameProfile;
import io.github.ningmeng123.mite.api.ResourcePreviews;
import io.github.ningmeng123.mite.config.MiteConfig;
import io.github.ningmeng123.mite.entity.HostileIdleDespawn;
import io.github.ningmeng123.mite.entity.MonsterDayScaling;
import io.github.ningmeng123.mite.rules.MonsterGrowthRules;
import io.github.ningmeng123.mite.worldgen.BloodMoonInvasionData;
import io.github.ningmeng123.modernite.config.IteConfig;
import io.github.ningmeng123.modernite.config.IteSpawnConfig;
import io.github.ningmeng123.modernite.content.ExtremeContent;
import io.github.ningmeng123.modernite.content.ExtremeEffects;
import io.github.ningmeng123.modernite.world.ExtremeWorldState;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Real explosion, serialized inventory escrow and vanilla crossbow integration regressions. @author NingMeng123 */
@GameTestHolder("modern_ite")
@PrefixGameTestTemplate(false)
public final class ExtremeDeathAndExplosionGameTests {
    private ExtremeDeathAndExplosionGameTests(){}
    private static Mob mob(GameTestHelper h,ExtremeKind kind){
        Mob mob=ExtremeMobs.type(kind).create(h.getLevel());
        h.assertTrue(mob!=null,"Registered entity creates: "+kind);
        mob.moveTo(h.absolutePos(new BlockPos(2,2,2)).getCenter());
        MobAbilities.initialize(mob,(ExtremeMob)mob);mob.setNoAi(true);return mob;
    }
    private static void mimicRoll(ServerPlayer player,int roll){
        for(long seed=0;seed<10_000;seed++){
            player.getRandom().setSeed(seed);
            if(player.getRandom().nextInt(20)==roll){player.getRandom().setSeed(seed);return;}
        }
        throw new IllegalStateException("No deterministic player random seed for mimic roll "+roll);
    }

    @GameTest(template="gear_empty")
    public static void exchangerAndDragonRewardsAreGuaranteedOnceAndMatchThePreview(GameTestHelper h) {
        var level = h.getLevel();
        for (var kind : List.of(ExtremeKind.EXCHANGER, ExtremeKind.DRAGON_ZOMBIE)) {
            var monster = mob(h, kind);
            var reward = kind == ExtremeKind.EXCHANGER ? Items.ENDER_PEARL : ExtremeContent.YELLOW_HEART.get();
            var preview = new ArrayList<ResourcePreviews.Drop>();
            ExtremeResourcePreviews.INSTANCE.mobDrops(monster, preview::add);
            var rows = preview.stream().filter(row -> row.item() == reward).toList();
            h.assertTrue(rows.size() == 1 && rows.getFirst().min() == 1 && rows.getFirst().max() == 1
                    && rows.getFirst().chance() == 1F && !rows.getFirst().playerKill(), "One guaranteed reward in the preview");
            var player = h.makeMockPlayer(GameType.SURVIVAL);
            player.setPos(monster.position().add(1, 0, 0));
            var playerHit = level.damageSources().playerAttack(player);
            assertReward(h, kind, playerHit, 0F, reward);
            assertReward(h, kind, level.damageSources().generic(), 0F, reward);
            if (kind == ExtremeKind.EXCHANGER) assertReward(h, kind, playerHit, 2F, reward);
            var loot = level.getGameRules().getRule(GameRules.RULE_DOMOBLOOT);
            boolean previous = loot.get();
            try {
                loot.set(false, level.getServer());
                var drops = new ArrayList<ItemEntity>();
                ExtremeMobEvents.drops(new LivingDropsEvent(monster, level.damageSources().generic(), drops, false));
                h.assertTrue(drops.isEmpty(), "Disabling mob loot also disables the new rewards");
            } finally {
                loot.set(previous, level.getServer());
                monster.discard();
            }
        }
        h.succeed();
    }

    private static void assertReward(GameTestHelper h, ExtremeKind kind, DamageSource source, float handChance,
                                     net.minecraft.world.item.Item reward) {
        var monster = mob(h, kind);
        monster.setDropChance(EquipmentSlot.MAINHAND, handChance);
        var drops = new ArrayList<ItemEntity>();
        Consumer<EntityJoinLevelEvent> record = event -> {
            if (event.getLevel() == h.getLevel() && event.getEntity() instanceof ItemEntity drop) drops.add(drop);
        };
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, EntityJoinLevelEvent.class, record);
        try {
            h.assertTrue(monster.hurt(source, Float.MAX_VALUE) && !monster.isAlive(), "Lethal hit for " + kind);
            h.assertValueEqual(drops.stream().map(ItemEntity::getItem).filter(s -> s.is(reward))
                    .mapToInt(ItemStack::getCount).sum(), 1, "Exactly one reward on death for " + kind);
        } finally {
            NeoForge.EVENT_BUS.unregister(record);
            drops.forEach(ItemEntity::discard);
            monster.discard();
        }
    }

    @GameTest(template="gear_empty")
    public static void mimicRecoversEveryStoredStackAfterReloadWithoutDependingOnMobLoot(GameTestHelper h){
        Mob mimic=mob(h,ExtremeKind.MIMIC_ZOMBIE);
        List<ItemEntity> incoming=new ArrayList<>();List<ItemStack> expected=new ArrayList<>();
        for(int i=0;i<36;i++){
            ItemStack stack=new ItemStack(Items.COBBLESTONE,i+1);
            stack.set(DataComponents.CUSTOM_NAME,Component.literal("Inventory slot "+i));
            incoming.add(new ItemEntity(h.getLevel(),mimic.getX(),mimic.getY(),mimic.getZ(),stack));expected.add(stack.copy());
        }
        ItemStack helmet=new ItemStack(Items.IRON_HELMET);helmet.setDamageValue(37);
        helmet.enchant(h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.PROTECTION),5);
        incoming.add(new ItemEntity(h.getLevel(),mimic.getX(),mimic.getY(),mimic.getZ(),helmet));expected.add(helmet.copy());
        PlayerMimicInventory.capture(mimic,incoming,Map.of(helmet,EquipmentSlot.HEAD));
        mimic.getItemBySlot(EquipmentSlot.HEAD).setDamageValue(200);
        incoming.getFirst().getItem().shrink(1);
        CompoundTag saved=new CompoundTag();mimic.saveWithoutId(saved);
        Mob loaded=ExtremeMobs.type(ExtremeKind.MIMIC_ZOMBIE).create(h.getLevel());loaded.load(saved);
        h.assertTrue(saved.getCompound("NeoForgeData").getList("modern_ite:player_death_inventory",10).size()==expected.size(),"The entity save includes every escrowed stack");
        h.assertTrue(loaded.getPersistentData().getList("modern_ite:player_death_inventory",10).size()==expected.size(),"The loaded entity retains every escrowed stack");
        var inventory=loaded.getPersistentData().getList("modern_ite:player_death_inventory",10);
        for(int i=0;i<inventory.size();i++){
            ItemStack decoded=ItemStack.parseOptional(loaded.registryAccess(),inventory.getCompound(i));
            h.assertTrue(ItemStack.matches(expected.get(i),decoded),"Serialized inventory entry "+i+" decodes unchanged: "+inventory.getCompound(i));
        }
        List<ItemEntity> recovered=new ArrayList<>();boolean loot=h.getLevel().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT);
        try{
            h.getLevel().getGameRules().getRule(GameRules.RULE_DOMOBLOOT).set(false,h.getLevel().getServer());
            ExtremeMobEvents.drops(new LivingDropsEvent(loaded,h.getLevel().damageSources().generic(),recovered,false));
        }finally{h.getLevel().getGameRules().getRule(GameRules.RULE_DOMOBLOOT).set(loot,h.getLevel().getServer());}
        h.assertTrue(recovered.size()==expected.size(),"All inventory stacks survive, including more than the six equipment slots: expected "+expected.size()+", recovered "+recovered.size());
        for(int i=0;i<expected.size();i++)h.assertTrue(ItemStack.matches(expected.get(i),recovered.get(i).getItem()),"Count, wear and enchantments survive unchanged in slot "+i);
        ExtremeMobEvents.drops(new LivingDropsEvent(loaded,h.getLevel().damageSources().generic(),recovered,false));
        h.assertTrue(recovered.size()==expected.size(),"A second death-drop callback cannot duplicate escrowed items");h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void playerDeathTransfersActualDropsToOnePersistentMimic(GameTestHelper h){
        String name="DeathEscrow"+UUID.randomUUID().toString().substring(0,5);
        ServerPlayer player=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(UUID.randomUUID(),name),ClientInformation.createDefault());
        player.setPos(h.absolutePos(new BlockPos(2,2,2)).getCenter());
        List<ItemEntity> incoming=new ArrayList<>();incoming.add(new ItemEntity(h.getLevel(),player.getX(),player.getY(),player.getZ(),new ItemStack(Items.DIAMOND,23)));
        mimicRoll(player,0);
        ExtremeMobEvents.drops(new LivingDropsEvent(player,h.getLevel().damageSources().generic(),incoming,false));
        var mimics=h.getLevel().getEntitiesOfClass(Mob.class,player.getBoundingBox().inflate(2),m->m instanceof ExtremeMob e&&e.extremeKind()==ExtremeKind.MIMIC_ZOMBIE&&name.equals(e.extremeMemory().mimicName));
        h.assertTrue(mimics.size()==1&&incoming.isEmpty(),"Only after the mimic joins does the original drop collection transfer");
        Mob mimic=mimics.getFirst();List<ItemEntity> recovered=new ArrayList<>();
        MonsterDayScaling.refresh(mimic);
        float maximum = mimicMaximum(MonsterDayScaling.currentDay(h.getLevel()));
        h.assertTrue(mimic.getAttributeBaseValue(Attributes.MAX_HEALTH)==10&&Math.abs(mimic.getMaxHealth()-maximum)<1E-4F
                &&mimic.getHealth()==mimic.getMaxHealth(),"The spawned player substitute joins at its current-day maximum with a ten-health base");
        PlayerMimicInventory.release(mimic,recovered);
        h.assertTrue(mimic.isPersistenceRequired()&&recovered.size()==1&&recovered.getFirst().getItem().getCount()==23,"The persistent substitute owns the exact real player drop");
        mimic.discard();h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void emptyDeathDropsNeverCopyThePlayersKeptInventory(GameTestHelper h){
        String name="KeptItems"+UUID.randomUUID().toString().substring(0,5);
        ServerPlayer player=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(UUID.randomUUID(),name),ClientInformation.createDefault());
        player.setPos(h.absolutePos(new BlockPos(2,2,2)).getCenter());player.getInventory().setItem(0,new ItemStack(Items.DIAMOND,11));
        mimicRoll(player,0);
        ExtremeMobEvents.drops(new LivingDropsEvent(player,h.getLevel().damageSources().generic(),new ArrayList<>(),false));
        var mimics=h.getLevel().getEntitiesOfClass(Mob.class,player.getBoundingBox().inflate(2),m->m instanceof ExtremeMob e&&name.equals(e.extremeMemory().mimicName));
        h.assertTrue(mimics.size()==1,"A substitute can spawn for a death with no transferable drops");List<ItemEntity> recovered=new ArrayList<>();
        PlayerMimicInventory.release(mimics.getFirst(),recovered);
        h.assertTrue(recovered.isEmpty()&&player.getInventory().getItem(0).getCount()==11,"keepInventory-style deaths neither steal nor duplicate inventory");
        mimics.getFirst().discard();h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void playerDeathMimicIgnoresConfiguredUnlockAndOpeningGrace(GameTestHelper h){
        var settingsBefore=IteConfig.effectiveSnapshot();boolean localSettings=settingsBefore==IteConfig.localSnapshot();
        var ratesBefore=IteSpawnConfig.effectiveSnapshot();var weightsBefore=IteSpawnConfig.effectiveWeights();
        boolean localSpawns=ratesBefore==IteSpawnConfig.localSnapshot()&&weightsBefore==IteSpawnConfig.localWeights();
        try(var site=new SpawnBalanceGameTests.Site(h)){
            {
                var settings=new java.util.HashMap<>(settingsBefore);
                settings.put("extreme_mob_spawn_limit_day",999);
                settings.put("hostile_spawn_grace_ticks",13000);
                IteConfig.receiveServerSnapshot(settings);
                site.date(33,33,true);
                h.assertFalse(SpawnPopulation.automaticAllowed(site.level,ExtremeMobs.type(ExtremeKind.MIMIC_ZOMBIE)),
                        "An ordinary automatic mimic still obeys the configured day 999 gate");
                site.date(1,1,false);
                h.assertTrue(ExtremeWorldState.graceActive(site.level),"The fixture is inside the real first-day grace period");
                Mob ordinary=site.mob(ExtremeMobs.type(ExtremeKind.MIMIC_ZOMBIE));
                h.assertFalse(site.level.addFreshEntity(ordinary),"A mimic without the actual death-source marker cannot bypass opening grace");
                String name="EarlyDeath"+UUID.randomUUID().toString().substring(0,5);
                ServerPlayer player=new ServerPlayer(site.level.getServer(),site.level,new GameProfile(UUID.randomUUID(),name),ClientInformation.createDefault());
                player.setPos(site.origin);
                List<ItemEntity> incoming=new ArrayList<>(List.of(new ItemEntity(site.level,player.getX(),player.getY(),player.getZ(),new ItemStack(Items.DIAMOND,23))));
                mimicRoll(player,0);ExtremeMobEvents.drops(new LivingDropsEvent(player,site.level.damageSources().generic(),incoming,false));
                var mimics=site.level.getEntitiesOfClass(Mob.class,player.getBoundingBox().inflate(2),
                        m->m instanceof ExtremeMob e&&e.extremeKind()==ExtremeKind.MIMIC_ZOMBIE&&name.equals(e.extremeMemory().mimicName));
                h.assertTrue(mimics.size()==1&&incoming.isEmpty(),"A successful five-percent death roll creates exactly one mimic on day one before day 999");
                Mob mimic=mimics.getFirst();site.mobs.add(mimic);
                h.assertTrue(SpawnPopulation.localCount(site.level,mimic.getBoundingBox().inflate(2))>=1,"A death substitute remains in population accounting");
                List<ItemEntity> recovered=new ArrayList<>();PlayerMimicInventory.release(mimic,recovered);PlayerMimicInventory.release(mimic,recovered);
                h.assertTrue(recovered.size()==1&&recovered.getFirst().getItem().getCount()==23,"The early death transfers the real drops once without duplication");
                mimic.discard();SpawnPopulation.clearReservations(site.level);
            }
        }finally{
            IteConfig.clearServerSnapshot();
            if(!localSettings)IteConfig.receiveServerSnapshot(settingsBefore);
            if(!localSpawns)IteSpawnConfig.receiveServerSnapshot(ratesBefore,weightsBefore);
        }
        h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void unsuccessfulMimicRollLeavesTheOriginalPlayerDropsUntouched(GameTestHelper h){
        for(int roll=1;roll<20;roll++){
            String name="DeathDrops"+UUID.randomUUID().toString().substring(0,5);
            ServerPlayer player=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(UUID.randomUUID(),name),ClientInformation.createDefault());
            player.setPos(h.absolutePos(new BlockPos(2,2,2)).getCenter());
            ItemStack diamonds=new ItemStack(Items.DIAMOND,23);diamonds.set(DataComponents.CUSTOM_NAME,Component.literal("Unclaimed diamonds"));
            ItemStack helmet=new ItemStack(Items.IRON_HELMET);helmet.setDamageValue(37);
            helmet.enchant(h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.PROTECTION),5);
            List<ItemStack> stacks=List.of(diamonds,helmet),expected=stacks.stream().map(ItemStack::copy).toList();
            List<ItemEntity> originals=stacks.stream().map(stack->new ItemEntity(h.getLevel(),player.getX(),player.getY(),player.getZ(),stack)).toList();
            List<ItemEntity> incoming=new ArrayList<>(originals);
            LivingDropsEvent event=new LivingDropsEvent(player,h.getLevel().damageSources().generic(),incoming,false);
            mimicRoll(player,roll);ExtremeMobEvents.drops(event);
            var mimics=h.getLevel().getEntitiesOfClass(Mob.class,player.getBoundingBox().inflate(2),m->m instanceof ExtremeMob e&&e.extremeKind()==ExtremeKind.MIMIC_ZOMBIE&&name.equals(e.extremeMemory().mimicName));
            try{
                h.assertTrue(mimics.isEmpty(),"Mimic roll "+roll+" does not spawn a substitute");
                h.assertTrue(!event.isCanceled()&&event.getDrops()==incoming&&incoming.size()==originals.size(),"Mimic roll "+roll+" preserves the normal death-drop event and collection");
                for(int i=0;i<originals.size();i++)h.assertTrue(incoming.get(i)==originals.get(i)&&!incoming.get(i).isRemoved()&&incoming.get(i).getItem()==stacks.get(i)&&ItemStack.matches(expected.get(i),incoming.get(i).getItem()),"Mimic roll "+roll+" preserves original item entity, stack, count, name, wear and enchantments in drop "+i);
            }finally{mimics.forEach(Mob::discard);}
        }h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void canceledMimicJoinLeavesTheOriginalPlayerDropsUntouched(GameTestHelper h){
        String name="DeniedMimic"+UUID.randomUUID().toString().substring(0,5);
        ServerPlayer player=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),new GameProfile(UUID.randomUUID(),name),ClientInformation.createDefault());
        player.setPos(h.absolutePos(new BlockPos(2,2,2)).getCenter());
        ItemStack stack=new ItemStack(Items.DIAMOND,23);stack.set(DataComponents.CUSTOM_NAME,Component.literal("Unclaimed after denied join"));ItemStack expected=stack.copy();
        ItemEntity original=new ItemEntity(h.getLevel(),player.getX(),player.getY(),player.getZ(),stack);
        List<ItemEntity> incoming=new ArrayList<>(List.of(original));List<Mob> attempts=new ArrayList<>();
        Consumer<EntityJoinLevelEvent> deny=event->{if(event.getEntity() instanceof Mob mimic&&mimic instanceof ExtremeMob e&&e.extremeKind()==ExtremeKind.MIMIC_ZOMBIE&&name.equals(e.extremeMemory().mimicName)){attempts.add(mimic);event.setCanceled(true);}};
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST,EntityJoinLevelEvent.class,deny);
        try{
            LivingDropsEvent event=new LivingDropsEvent(player,h.getLevel().damageSources().generic(),incoming,false);
            mimicRoll(player,0);ExtremeMobEvents.drops(event);
            h.assertTrue(attempts.size()==1,"The successful probability roll attempts exactly one substitute join");
            h.assertTrue(h.getLevel().getEntitiesOfClass(Mob.class,player.getBoundingBox().inflate(2),m->m instanceof ExtremeMob e&&name.equals(e.extremeMemory().mimicName)).isEmpty(),"A canceled substitute join does not leave a substitute in the world");
            h.assertTrue(!event.isCanceled()&&incoming.size()==1&&incoming.getFirst()==original&&!original.isRemoved()&&original.getItem()==stack&&ItemStack.matches(expected,stack),"A failed substitute join preserves the normal player drop, original item entity, stack count and components");
        }finally{NeoForge.EVENT_BUS.unregister(deny);attempts.forEach(Mob::discard);}
        h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void mimicKeepsTenBaseHealthWhileItsMaximumFollowsTheCurrentDay(GameTestHelper h){
        var level=h.getLevel().getServer().overworld();var history=BloodMoonInvasionData.get(level);
        long time=level.getDayTime(),highest=history.highestDay();boolean dirty=history.isDirty();
        try{
            level.setDayTime(0);history.restoreProgress(1);
            Mob mimic=mob(h,ExtremeKind.MIMIC_ZOMBIE);
            h.assertTrue(mimic.getMaxHealth()==10&&mimic.getHealth()==10,"A newly created substitute starts at exactly ten health");
            mimic.setHealth(4);
            for(long day:new long[]{1,32,128,366,10_000,1}){
                level.setDayTime((day-1)*24_000L);history.observeDay(day);
                float maximum = mimicMaximum(day);
                for(int refresh=0;refresh<3;refresh++){
                    MobAbilities.initialize(mimic,(ExtremeMob)mimic);MonsterDayScaling.refresh(mimic);
                    h.assertTrue(mimic.getAttributeBaseValue(Attributes.MAX_HEALTH)==10&&Math.abs(mimic.getMaxHealth()-maximum)<1E-4F
                            &&Math.abs(mimic.getHealth()-maximum*.4F)<1E-4F,"Day "+day+" refresh "+refresh+" recalculates maximum health and preserves injuries");
                }
                CompoundTag saved=new CompoundTag();mimic.saveWithoutId(saved);
                Mob loaded=ExtremeMobs.type(ExtremeKind.MIMIC_ZOMBIE).create(h.getLevel());loaded.load(saved);
                MobAbilities.initialize(loaded,(ExtremeMob)loaded);MonsterDayScaling.refresh(loaded);
                h.assertTrue(Math.abs(loaded.getMaxHealth()-maximum)<1E-4F&&Math.abs(loaded.getHealth()-maximum*.4F)<1E-4F,
                        "A day "+day+" save reload keeps the current maximum health and existing injury");
                mimic=loaded;
            }
        }finally{level.setDayTime(time);history.restoreProgress(highest);history.setDirty(dirty);}
        h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void legacyMimicHealthAndGrowthAreNormalizedWithoutHealing(GameTestHelper h){
        var level=h.getLevel().getServer().overworld();var history=BloodMoonInvasionData.get(level);
        long time=level.getDayTime(),highest=history.highestDay();boolean dirty=history.isDirty();
        try{
            level.setDayTime(365*24_000L);history.restoreProgress(366);
            for(float health:new float[]{80,4}){
                Mob legacy=mob(h,ExtremeKind.MIMIC_ZOMBIE);var attribute=legacy.getAttribute(Attributes.MAX_HEALTH);
                attribute.setBaseValue(80);attribute.addPermanentModifier(new AttributeModifier(MonsterDayScaling.HEALTH_MODIFIER,.5,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));legacy.setHealth(health);
                CompoundTag saved=new CompoundTag();legacy.saveWithoutId(saved);
                Mob loaded=ExtremeMobs.type(ExtremeKind.MIMIC_ZOMBIE).create(h.getLevel());loaded.load(saved);
                h.assertTrue(((ExtremeMob)loaded).extremeMemory().initialized&&loaded.getMaxHealth()==120,"The legacy fixture retains its initialized eighty-health baseline and old calendar modifier");
                MobAbilities.initialize(loaded,(ExtremeMob)loaded);
                h.assertTrue(loaded.getAttributeBaseValue(Attributes.MAX_HEALTH)==10&&loaded.getAttribute(Attributes.MAX_HEALTH).getModifier(MonsterDayScaling.HEALTH_MODIFIER)==null&&loaded.getMaxHealth()==10&&loaded.getHealth()==Math.min(health,10),"Loading an old substitute removes legacy health and growth while clipping excess health without healing");
                MonsterDayScaling.refresh(loaded);MobAbilities.initialize(loaded,(ExtremeMob)loaded);MonsterDayScaling.refresh(loaded);
                float maximum = mimicMaximum(366L);
                h.assertTrue(Math.abs(loaded.getMaxHealth()-maximum)<1E-4F&&Math.abs(loaded.getHealth()-maximum*Math.min(health,10)/10F)<1E-4F,
                        "Repeated initialization applies the current date without redoing the legacy migration or healing injuries");
                Mob joined=ExtremeMobs.type(ExtremeKind.MIMIC_ZOMBIE).create(h.getLevel());joined.load(saved);
                NeoForge.EVENT_BUS.post(new EntityJoinLevelEvent(joined,h.getLevel(),true));
                h.assertTrue(joined.getAttributeBaseValue(Attributes.MAX_HEALTH)==10&&Math.abs(joined.getMaxHealth()-maximum)<1E-4F
                                &&Math.abs(joined.getHealth()-loaded.getHealth())<1E-4F,
                        "The saved entity join migrates the legacy base before applying the date curve");
            }
        }finally{level.setDayTime(time);history.restoreProgress(highest);history.setDirty(dirty);}
        h.succeed();
    }

    private static float mimicMaximum(long day) {
        return (float)MonsterGrowthRules.health(day, MobAbilities.MIMIC_HEALTH, false,
                MiteConfig.monsterGrowthSettings(), MiteConfig.monsterGrowthMultiplier() * MiteConfig.monsterHealthGrowthMultiplier());
    }

    @GameTest(template="gear_empty")
    public static void playerMimicSurvivesExpiredIdleDeadlineEvenWithoutAName(GameTestHelper h) {
        var level = h.getLevel();
        String timer = "mite_hostile_idle_deadline";
        Mob mimic = mob(h, ExtremeKind.MIMIC_ZOMBIE);
        var ordinary = EntityType.ZOMBIE.create(level);
        var loaded = ExtremeMobs.type(ExtremeKind.MIMIC_ZOMBIE).create(level);
        try {
            long expired = level.getGameTime() - 6001L;
            ordinary.getPersistentData().putLong(timer, expired);
            mimic.getPersistentData().putLong(timer, expired);
            ordinary.setPersistenceRequired();
            PlayerMimicInventory.capture(mimic, new ArrayList<>(List.of(
                    new ItemEntity(level, 0, 0, 0, new ItemStack(Items.DIAMOND, 23)))), Map.of());
            var saved = new CompoundTag();
            mimic.saveWithoutId(saved);
            loaded.load(saved);
            h.assertTrue(!loaded.hasCustomName() && loaded.getTarget() == null
                    && loaded.getPersistentData().getLong(timer) == expired, "Unnamed mimic reloaded with an expired idle timer");
            HostileIdleDespawn.tick(new EntityTickEvent.Post(ordinary));
            h.assertTrue(ordinary.isRemoved(), "Persistence alone does not bypass the five-minute cleanup");
            HostileIdleDespawn.tick(new EntityTickEvent.Post(loaded));
            h.assertTrue(loaded.isAlive() && !loaded.isRemoved(), "The player mimic is exempt from idle cleanup");
            var recovered = new ArrayList<ItemEntity>();
            PlayerMimicInventory.release(loaded, recovered);
            h.assertTrue(recovered.size() == 1 && recovered.getFirst().getItem().is(Items.DIAMOND)
                    && recovered.getFirst().getItem().getCount() == 23, "Stored items survive the expired deadline");
            recovered.forEach(ItemEntity::discard);
        } finally {
            ordinary.discard();
            mimic.discard();
            loaded.discard();
        }
        h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void playerMimicPersistsAfterLegacyReloadDistanceAndPeacefulChanges(GameTestHelper h){
        Mob mimic=mob(h,ExtremeKind.MIMIC_ZOMBIE);
        List<ItemEntity> incoming=new ArrayList<>(List.of(new ItemEntity(h.getLevel(),mimic.getX(),mimic.getY(),mimic.getZ(),new ItemStack(Items.DIAMOND,23))));
        PlayerMimicInventory.capture(mimic,incoming,Map.of());
        CompoundTag saved=new CompoundTag();mimic.saveWithoutId(saved);saved.putBoolean("PersistenceRequired",false);
        Mob loaded=ExtremeMobs.type(ExtremeKind.MIMIC_ZOMBIE).create(h.getLevel());loaded.load(saved);
        Difficulty previous=h.getLevel().getServer().getWorldData().getDifficulty();
        try{
            h.assertTrue(loaded.isPersistenceRequired()&&!loaded.removeWhenFarAway(1_000_000),"Legacy reload restores permanent persistence and rejects distance despawn");
            loaded.setNoAi(false);
            h.getLevel().getServer().setDifficulty(Difficulty.NORMAL,true);
            for(int i=0;i<20;i++){loaded.setNoActionTime(100_000);loaded.checkDespawn();}
            h.assertTrue(loaded.isAlive()&&!loaded.isRemoved(),"Repeated native despawn checks retain a far-away player mimic");
            h.getLevel().getServer().setDifficulty(Difficulty.PEACEFUL,true);
            loaded.checkDespawn();
            h.assertTrue(loaded.isAlive()&&!loaded.isRemoved(),"Switching to peaceful cannot discard the stored player inventory");
            h.assertFalse(((ExtremeMobs.ZombieVariant)loaded).isSunBurnTick(),"A player mimic cannot start burning in sunlight");
            List<ItemEntity> recovered=new ArrayList<>();PlayerMimicInventory.release(loaded,recovered);
            h.assertTrue(recovered.size()==1&&recovered.getFirst().getItem().is(Items.DIAMOND)&&recovered.getFirst().getItem().getCount()==23,"Every stored diamond survives save, reload and native despawn checks");
        }finally{
            h.getLevel().getServer().setDifficulty(previous,true);mimic.discard();loaded.discard();
        }
        h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void onlyPlayersCanDamageMimicsAndMeleeOrOwnedArrowsRecoverInventoryOnce(GameTestHelper h){
        var level=h.getLevel();Mob protectedMimic=mob(h,ExtremeKind.MIMIC_ZOMBIE);
        var attacker=EntityType.ZOMBIE.create(level);var hostileArrow=EntityType.ARROW.create(level);hostileArrow.setOwner(attacker);
        var hazards=List.of(level.damageSources().lava(),level.damageSources().onFire(),level.damageSources().drown(),
                level.damageSources().fall(),level.damageSources().inWall(),level.damageSources().starve(),level.damageSources().freeze(),
                level.damageSources().generic(),level.damageSources().genericKill(),level.damageSources().magic(),
                level.damageSources().indirectMagic(hostileArrow,attacker),level.damageSources().lightningBolt(),level.damageSources().fellOutOfWorld(),
                level.damageSources().mobAttack(attacker),level.damageSources().arrow(hostileArrow,attacker),
                level.damageSources().explosion(attacker,attacker),io.github.ningmeng123.mite.entity.MobCombat.source(protectedMimic,"sunlight"));
        try{
            for(DamageSource hazard:hazards){
                h.assertFalse(protectedMimic.hurt(hazard,Float.MAX_VALUE),"A player mimic rejects non-player damage: "+hazard.getMsgId());
                h.assertTrue(protectedMimic.isAlive()&&protectedMimic.getHealth()==10,"A hazard cannot lose the stored inventory: "+hazard.getMsgId());
            }
            h.assertTrue(attacker.hurt(level.damageSources().lava(),1)&&attacker.getHealth()<attacker.getMaxHealth(),"Ordinary zombies retain normal environmental damage");
            var player=h.makeMockPlayer(GameType.SURVIVAL);player.setPos(protectedMimic.position().add(1,0,0));
            for(boolean projectile:new boolean[]{false,true}){
                Mob mimic=mob(h,ExtremeKind.MIMIC_ZOMBIE);
                var stack=new ItemStack(Items.DIAMOND,23);stack.set(DataComponents.CUSTOM_NAME,Component.literal("Recovered player inventory "+projectile));
                PlayerMimicInventory.capture(mimic,new ArrayList<>(List.of(new ItemEntity(level,mimic.getX(),mimic.getY(),mimic.getZ(),stack))),Map.of());
                List<ItemEntity> released=new ArrayList<>();
                Consumer<EntityJoinLevelEvent> record=event->{if(event.getLevel()==level&&event.getEntity() instanceof ItemEntity item&&ItemStack.isSameItemSameComponents(stack,item.getItem()))released.add(item);};
                NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,EntityJoinLevelEvent.class,record);
                try{
                    var arrow=EntityType.ARROW.create(level);arrow.setOwner(player);
                    DamageSource damage=projectile?level.damageSources().arrow(arrow,player):level.damageSources().playerAttack(player);
                    h.assertTrue(mimic.hurt(damage,1000)&&!mimic.isAlive(),"A real player "+(projectile?"owned-arrow":"melee")+" hit can kill the inventory holder");
                    h.assertTrue(released.stream().mapToInt(item->item.getItem().getCount()).sum()==23,"A native player kill returns the exact stored inventory once");
                    List<ItemEntity> duplicate=new ArrayList<>();ExtremeMobEvents.drops(new LivingDropsEvent(mimic,damage,duplicate,true));
                    h.assertTrue(duplicate.stream().noneMatch(item->ItemStack.isSameItemSameComponents(stack,item.getItem())),"A repeated death callback cannot duplicate the player inventory");
                    arrow.discard();
                }finally{NeoForge.EVENT_BUS.unregister(record);released.forEach(ItemEntity::discard);mimic.discard();}
            }
            protectedMimic.kill();
            h.assertTrue(protectedMimic.isAlive(), "An ownerless kill cannot delete the player inventory");
        }finally{protectedMimic.discard();attacker.discard();hostileArrow.discard();}
        h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void runCreeperDetonatesAfterTwoThirdsOfItsBaseFuse(GameTestHelper h) {
        for (ExtremeKind kind : List.of(ExtremeKind.RUN_CREEPER, ExtremeKind.PHASE_CREEPER)) {
            Creeper creeper = (Creeper)mob(h, kind);
            creeper.setSwellDir(1);
            assertCreeperFuse(h, creeper, kind == ExtremeKind.RUN_CREEPER ? 20 : 30);
        }

        Creeper savedRunner = (Creeper)mob(h, ExtremeKind.RUN_CREEPER);
        for (short baseFuse : new short[]{30, 45}) {
            CompoundTag saved = savedRunner.saveWithoutId(new CompoundTag());
            saved.putShort("Fuse", baseFuse);
            Creeper restored = (Creeper)mob(h, ExtremeKind.RUN_CREEPER);
            restored.load(saved);
            h.assertTrue(restored.saveWithoutId(new CompoundTag()).getShort("Fuse") == baseFuse,
                    "Saving preserves the base fuse instead of shortening it on every reload");
            restored.ignite();
            assertCreeperFuse(h, restored, baseFuse * 2 / 3);
        }
        savedRunner.discard();
        h.succeed();
    }

    private static void assertCreeperFuse(GameTestHelper h, Creeper creeper, int ticks) {
        creeper.moveTo(h.absolutePos(new BlockPos(0, 8, 0)).getCenter());
        creeper.setNoGravity(true);
        for (int elapsed = 1; elapsed < ticks; elapsed++) {
            creeper.tick();
            h.assertTrue(!creeper.isRemoved(), "The creeper is still charging on tick " + elapsed);
        }
        h.assertTrue(creeper.getSwelling(1) >= 1, "The swelling animation finishes before detonation");
        creeper.tick();
        h.assertTrue(creeper.isRemoved(), "The creeper detonates on tick " + ticks);
    }

    @GameTest(template="gear_empty",timeoutTicks=40)
    public static void invisibleCreeperExplosionCannotCreateAnInfiniteInvisibilityCloud(GameTestHelper h){
        Creeper creeper=(Creeper)mob(h,ExtremeKind.INVISIBLE_CREEPER);
        // The one-block template only forces its own chunk; keep the ticking creeper inside it.
        creeper.moveTo(h.absolutePos(new BlockPos(0,2,0)).getCenter());
        CompoundTag saved=new CompoundTag();creeper.saveWithoutId(saved);saved.putShort("Fuse",(short)1);saved.putByte("ExplosionRadius",(byte)0);creeper.load(saved);
        creeper.getPersistentData().putBoolean(SpawnPopulation.EXPLICIT_COMMAND,true);
        h.assertTrue(h.getLevel().addFreshEntity(creeper),"The test creeper is admitted");
        creeper.ignite();
        var bounds=creeper.getBoundingBox().inflate(3);
        h.runAfterDelay(5,()->{
            h.assertTrue(creeper.isRemoved(),"The real creeper fuse completes (entity ticks="+creeper.tickCount+", ignited="+creeper.isIgnited()+")");
            h.assertTrue(h.getLevel().getEntitiesOfClass(AreaEffectCloud.class,bounds).isEmpty(),"No lingering potion cloud is created from the permanent invisibility buff");h.succeed();
        });
    }

    @GameTest(template="gear_empty")
    public static void specialCreeperBlastsApplyFlashAndWitherEvenWhenDamageIsResisted(GameTestHelper h){
        for(ExtremeKind kind:List.of(ExtremeKind.FLASH_CREEPER,ExtremeKind.WITHER_CREEPER)){
            Mob creeper=mob(h,kind);var player=h.makeMockPlayer(GameType.SURVIVAL);player.moveTo(creeper.position().add(1,0,0));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,200,4));h.getLevel().addFreshEntity(player);
            h.getLevel().explode(creeper,creeper.getX(),creeper.getY()+.5,creeper.getZ(),2F,Level.ExplosionInteraction.NONE);
            h.assertTrue(player.hasEffect(kind==ExtremeKind.FLASH_CREEPER?ExtremeEffects.VALUES.get("flash"):MobEffects.WITHER),"The real explosion applies "+kind+" independently of health damage");
            player.discard();creeper.discard();
        }h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void witchesRejectFriendlyTargetsAndDamage(GameTestHelper h){
        var witch=EntityType.WITCH.create(h.getLevel());Mob lord=mob(h,ExtremeKind.WITCH_LORD);
        witch.setTarget(lord);lord.setTarget(witch);
        h.assertTrue(witch.getTarget()==null&&lord.getTarget()==null,"Vanilla and extreme witches cannot target each other");
        float health=lord.getHealth();lord.hurt(h.getLevel().damageSources().indirectMagic(witch,witch),8);
        h.assertTrue(lord.getHealth()==health,"Friendly potion damage cannot hurt another witch");h.succeed();
    }

    @GameTest(template="gear_empty")
    public static void vanillaPillagerKeepsItsIdentityAndActuallyFiresTheUpgradedCrossbow(GameTestHelper h){
        var level=h.getLevel();var history=BloodMoonInvasionData.get(level);long day=history.highestDay();boolean dirty=history.isDirty();
        var pillager=EntityType.PILLAGER.create(level);pillager.moveTo(h.absolutePos(new BlockPos(2,2,2)).getCenter());pillager.setNoAi(true);
        try{
            history.observeDay(33);EventHooks.finalizeMobSpawn(pillager,level,level.getCurrentDifficultyAt(pillager.blockPosition()),MobSpawnType.PATROL,null);
            pillager.getMainHandItem().enchant(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.QUICK_CHARGE),1);
            level.addFreshEntity(pillager);
        }finally{history.restoreProgress(day);history.setDirty(dirty);}
        ItemStack weapon=pillager.getMainHandItem();
        h.assertTrue(pillager.getType()==EntityType.PILLAGER&&weapon.is(ExtremeContent.CROSSBOW.get()),"Vanilla patrol identity retains the addon weapon after default spawn equipment runs");
        h.assertTrue(weapon.getEnchantments().getLevel(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.QUICK_CHARGE))==1,"Upgrading retains the original weapon enchantments");
        h.assertTrue(pillager.canFireProjectileWeapon((ProjectileWeaponItem)weapon.getItem()),"Vanilla projectile selection accepts the addon crossbow");
        var target=h.makeMockPlayer(GameType.SURVIVAL);target.moveTo(pillager.position().add(4,0,0));pillager.setTarget(target);
        weapon.set(DataComponents.CHARGED_PROJECTILES,ChargedProjectiles.of(new ItemStack(Items.ARROW)));pillager.performRangedAttack(target,1);
        var arrows=level.getEntitiesOfClass(AbstractArrow.class,pillager.getBoundingBox().inflate(10),arrow->arrow.getOwner()==pillager);
        h.assertTrue(!arrows.isEmpty()&&weapon.getOrDefault(DataComponents.CHARGED_PROJECTILES,ChargedProjectiles.EMPTY).isEmpty(),"The real vanilla firing API emits and consumes its charged projectile");
        arrows.forEach(AbstractArrow::discard);pillager.discard();h.succeed();
    }
}
