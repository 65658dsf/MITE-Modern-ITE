package io.github.ningmeng123.modernite.entity;

import io.github.ningmeng123.mite.entity.*;
import io.github.ningmeng123.mite.enchantment.SourceEnchantmentCombat;
import io.github.ningmeng123.mite.item.EquipmentDurability;
import io.github.ningmeng123.modernite.ModernIte;
import io.github.ningmeng123.modernite.advancement.LegacyAchievements;
import io.github.ningmeng123.modernite.config.IteConfig;
import io.github.ningmeng123.modernite.content.wither.WitherEncounters;
import io.github.ningmeng123.modernite.enchantment.ExtremeEnchantments;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.*;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.*;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** ITE/Extreme deltas on existing species; the base remains the sole calendar multiplier. @author NingMeng123 */
@EventBusSubscriber(modid=ModernIte.MOD_ID)
public final class ExtremeNativeMobs {
    private static final String PROFILE="modern_ite:source_profile";
    private static final String SKELETON_HEALTH_PROFILE="modern_ite:skeleton_health_v2";
    public static final double WITHER_MAX_HEALTH=1300;
    public static final double DRAGON_MAX_HEALTH=3500;
    private ExtremeNativeMobs(){}
    private static String id(Entity e){return BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString();}
    private static void stat(Mob m,Holder<Attribute> key,double value){var a=m.getAttribute(key);if(a!=null)a.setBaseValue(value);}
    private static void body(Mob m,double hp,double attack,double speed,double follow){stat(m,Attributes.MAX_HEALTH,hp);stat(m,Attributes.ATTACK_DAMAGE,attack);stat(m,Attributes.MOVEMENT_SPEED,speed);stat(m,Attributes.FOLLOW_RANGE,follow);}
    @SubscribeEvent(priority=EventPriority.HIGH)
    public static void join(EntityJoinLevelEvent event){
        if(event.isCanceled()||event.getLevel().isClientSide)return;
        if(event.getEntity() instanceof Mob m&&!(m instanceof ExtremeMob)){initialize(m);IteMobSettingsRules.synchronizeBoneLordProfile(m);syncGolemBoost(m);if(m.getType()==EntityType.GIANT&&m.getPersistentData().getBoolean(PROFILE))installGiant(m);}
        if(event.getEntity() instanceof LargeFireball ball&&!(ball instanceof InfernalFireball)&&ball.getOwner() instanceof Ghast ghast&&ghast.getType()==EntityType.GHAST){
            event.setCanceled(true);int count=ghast.level().dimension()==Level.NETHER?5:1;
            for(int i=0;i<count;i++){
                InfernalFireball copy=InfernalFireball.NB.get().create(ghast.level());if(copy==null)continue;
                copy.setOwner(ghast);copy.setPos(ball.position());
                copy.setDeltaMovement(ball.getDeltaMovement().add(count==1?Vec3.ZERO:new Vec3((ghast.getRandom().nextDouble()-.5)*.08,0,(ghast.getRandom().nextDouble()-.5)*.08)));
                copy.accelerationPower=ball.accelerationPower*1.15;
                float power=ghast.level().dimension()==Level.OVERWORLD?Math.round(6*IteConfig.number("Entities.ghast_overworld_boost"))*2:6;
                if(ghast.getPersistentData().getBoolean("modern_ite:dragon_summoned"))power*=3;
                copy.normalPower(power);ghast.level().addFreshEntity(copy);
            }
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void combatGoals(EntityJoinLevelEvent event){
        if(event.isCanceled()||event.getLevel().isClientSide||!(event.getEntity() instanceof Mob m)||m instanceof ExtremeMob)return;
        if(m.getType()==EntityType.ZOMBIFIED_PIGLIN&&m instanceof ZombifiedPiglin pig){
            var data=pig.getPersistentData();
            if(!data.getBoolean("modern_ite:pigman_rolls")){
                data.putBoolean("modern_ite:pigman_rolls",true);data.putBoolean("modern_ite:pigman_boosted",pig.getRandom().nextDouble()<IteConfig.number("Entities.zombie_pigman_boost_chance"));
                if(!BloodMoonEquipment.spawnEquipmentLocked(pig)&&IteConfig.bool("Entities.zombie_pigman_use_bow")&&pig.getRandom().nextInt(10)>8)pig.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.BOW));
            }
            if(R196DiggerGoal.first(pig)==null)pig.goalSelector.addGoal(1,new R196DiggerGoal(pig));
            var attacks=pig.goalSelector.getAvailableGoals().stream().filter(w->w.getGoal() instanceof SourceMeleeGoal
                ||w.getGoal() instanceof net.minecraft.world.entity.ai.goal.MeleeAttackGoal||w.getGoal() instanceof PigmanBowGoal).toList();
            for(var attack:attacks)pig.goalSelector.removeGoal(attack.getGoal());
            // The bow goal claims movement first; losing the bow immediately releases it to melee.
            pig.goalSelector.addGoal(4,new PigmanBowGoal(pig));
            pig.goalSelector.addGoal(5,new SourceMeleeGoal(pig,1,true));
            // The source default zombie_pigman_attack_animails is false.
            pig.targetSelector.removeAllGoals(g->true);
            pig.targetSelector.addGoal(1,new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(pig));
            pig.targetSelector.addGoal(2,new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(pig,Player.class,true));
            pig.targetSelector.addGoal(3,new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(pig,net.minecraft.world.entity.npc.Villager.class,false));
            pig.targetSelector.addGoal(4,new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(pig,net.minecraft.world.entity.animal.Animal.class,true){
                @Override public boolean canUse(){return IteConfig.bool("Entities.zombie_pigman_attack_animails")&&super.canUse();}
                @Override public boolean canContinueToUse(){return IteConfig.bool("Entities.zombie_pigman_attack_animails")&&super.canContinueToUse();}
            });
        }
        if(m instanceof AbstractSkeleton skeleton){
            var data=m.getPersistentData();
            if(BloodMoonEquipment.spawnEquipmentLocked(m)){clearEarlySpawnEquipment(m);return;}
            if(!data.contains("modern_ite:melee_roll"))data.putBoolean("modern_ite:melee_roll",m.getRandom().nextInt(100)<15);
            data.remove("modern_ite:forced_melee_active");syncSkeletonMelee(skeleton);
            if(m instanceof R196Skeleton bones&&bones.miteKind()!=MobKind.LONGDEAD_GUARDIAN&&(bones.isLongdead()||bones.isLord())&&!data.contains("modern_ite:stock_roll")){
                data.putBoolean("modern_ite:stock_roll",true);data.putBoolean("modern_ite:switch_weapon",m.getRandom().nextFloat()<IteConfig.number("Entities.bone_lord_and_longdead_change_weapon_chance"));
                if(data.getBoolean("modern_ite:switch_weapon")){
                    ItemStack spare=m.getMainHandItem().getItem() instanceof BowItem?MobAbilities.firstItem("mite:ancient_metal_sword","minecraft:iron_sword"):new ItemStack(Items.BOW);
                    data.put("modern_ite:stocked_weapon",spare.save(m.registryAccess()));
                }
            }
        }
    }
    public static void initialize(Mob m){
        if(m instanceof WitherBoss wither){initializeWither(wither);return;}
        CompoundTag t=m.getPersistentData();
        if(t.getBoolean(PROFILE)){
            migrateSkeletonHealth(m);
            return;
        }
        t.putBoolean(PROFILE,true);
        float ratio=m.getHealth()/Math.max(1,m.getMaxHealth());String key=id(m);
        if(m instanceof EnderDragon){t.putBoolean("modern_ite:boss",true);stat(m,Attributes.MAX_HEALTH,DRAGON_MAX_HEALTH);}
        else if(key.equals("minecraft:zombie")||key.equals("minecraft:zombie_villager"))body(m,15,8,.23,64);
        else if(key.equals("minecraft:zombified_piglin"))body(m,40,12,.25,64);
        else if(key.equals("minecraft:skeleton")){
            body(m,6,8,.3,64);
            t.putBoolean(SKELETON_HEALTH_PROFILE,true);
        }
        else if(key.equals("minecraft:wither_skeleton"))body(m,45,13,.25,64);
        else if(key.equals("minecraft:enderman"))body(m,60,15,.3,64);
        // Player.hurt rejects zero before the fixed 25/28 incoming-damage rule can run.
        else if(key.equals("minecraft:iron_golem"))body(m,200,25,.25,64);
        else if(key.equals("minecraft:giant")){body(m,100,25,.3,64);stat(m,Attributes.KNOCKBACK_RESISTANCE,1);}
        else if(key.equals("minecraft:ghast"))stat(m,Attributes.MAX_HEALTH,15);
        else if(key.equals("minecraft:blaze")){stat(m,Attributes.MAX_HEALTH,40);stat(m,Attributes.ATTACK_DAMAGE,6);}
        else if(key.equals("minecraft:creeper"))body(m,20,0,.25,64);
        else if(key.equals("minecraft:spider"))body(m,15,6,1,64);
        else if(key.equals("minecraft:cave_spider"))body(m,16,6,1,28);
        else if(m instanceof R196Elemental earth&&!earth.isClay())body(m,m.level().dimension()==Level.NETHER?60:30,12,.2,20);
        else if(key.equals("mite:invisible_stalker"))body(m,20,6,.23,40);
        else if(key.equals("mite:revenant"))body(m,35,12,.28,64);
        else if(key.equals("mite:longdead"))body(m,15,8,.29,40);
        else if(key.equals("mite:longdead_guardian"))body(m,26,10,.29,40);
        else if(key.equals("mite:bone_lord"))body(m,IteConfig.bool("bone_lord_tweak")?35:22,IteConfig.bool("bone_lord_tweak")?10:3.5,.27,44);
        else if(key.equals("mite:ancient_bone_lord"))body(m,IteConfig.bool("bone_lord_tweak")?40:25,IteConfig.bool("bone_lord_tweak")?13:8,.3,48);
        if(m instanceof Slime&&!(m instanceof MagmaCube)){var attack=m.getAttribute(Attributes.ATTACK_DAMAGE);if(attack!=null)attack.setBaseValue(attack.getBaseValue()*IteConfig.number("Entities.slime_attack_damage_multiplier")+IteConfig.number("Entities.slime_attack_damage_bonus"));}
        if(m instanceof MagmaCube)stat(m,Attributes.MAX_HEALTH,m.getAttributeBaseValue(Attributes.MAX_HEALTH)+30);
        IteMobSettingsRules.rememberBoneLordProfile(m);
        m.setHealth(Math.min(m.getMaxHealth(),m.getMaxHealth()*ratio));
    }
    /** Correct the former ordinary-skeleton profile while retaining wounds and independent modifiers. */
    private static void migrateSkeletonHealth(Mob mob) {
        if (mob.getType() != EntityType.SKELETON) return;
        var data = mob.getPersistentData();
        if (data.getBoolean(SKELETON_HEALTH_PROFILE)) return;
        data.putBoolean(SKELETON_HEALTH_PROFILE, true);

        var healthAttribute = mob.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttribute == null || healthAttribute.getBaseValue() != 15D) return;
        float healthRatio = mob.getHealth() / Math.max(1F, mob.getMaxHealth());
        healthAttribute.setBaseValue(6D);
        mob.setHealth(Math.min(mob.getMaxHealth(), mob.getMaxHealth() * healthRatio));
        MonsterDayScaling.refresh(mob);
    }
    private static void initializeWither(WitherBoss wither){
        var data=wither.getPersistentData();boolean enhanced=WitherEncounters.isEnhanced(wither);
        // Both variants use the legacy Extreme health; only special summons gain its combat behavior.
        bossHealth(wither,WITHER_MAX_HEALTH);
        if(!data.getBoolean("modern_ite:wither_profile_v2")&&wither.getInvulnerableTicks()>0)
            wither.setInvulnerableTicks(enhanced?600:Math.min(220,wither.getInvulnerableTicks()));
        data.putBoolean(PROFILE,true);data.putBoolean("modern_ite:wither_profile_v2",true);
    }
    private static void bossHealth(Mob boss,double maximum){
        float ratio=boss.getHealth()/Math.max(1,boss.getMaxHealth());
        boss.getPersistentData().putBoolean("modern_ite:boss",true);
        stat(boss,Attributes.MAX_HEALTH,maximum);
        boss.setHealth(Math.min(boss.getMaxHealth(),boss.getMaxHealth()*ratio));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void bossJoined(EntityJoinLevelEvent event){
        if(event.isCanceled()||event.getLevel().isClientSide)return;
        // WitherPlus and EnderDragonPlus set their own defaults at NORMAL priority, including reloads.
        if(event.getEntity() instanceof WitherBoss wither)initializeWither(wither);
        else if(event.getEntity() instanceof EnderDragon dragon)bossHealth(dragon,DRAGON_MAX_HEALTH);
    }
    private static void syncSkeletonMelee(AbstractSkeleton skeleton){
        var data=skeleton.getPersistentData();
        boolean before=data.getBoolean("modern_ite:forced_melee_active");
        boolean desired=!BloodMoonEquipment.spawnEquipmentLocked(skeleton)&&IteConfig.bool("Entities.skeleton_force_melee_attack")&&data.getBoolean("modern_ite:melee_roll")&&skeleton.getMainHandItem().getItem() instanceof BowItem;
        if(before==desired)return;
        if(before){
            skeleton.goalSelector.removeAllGoals(g->g instanceof SourceMeleeGoal);
            skeleton.reassessWeaponGoal();
        }
        if(desired){
            skeleton.goalSelector.removeAllGoals(g->g instanceof SourceRangedAttackGoal||g instanceof net.minecraft.world.entity.ai.goal.RangedBowAttackGoal<?>);
            skeleton.goalSelector.addGoal(4,new SourceMeleeGoal(skeleton,1.2,false));
        }
        data.putBoolean("modern_ite:forced_melee_active",desired);
    }
    /** Remove internal backup weapons and their forced-melee goal without washing visible inventory. */
    public static void clearEarlySpawnEquipment(Mob mob){
        var data=mob.getPersistentData();
        data.remove("modern_ite:stocked_weapon");data.remove("modern_ite:switch_weapon");data.putBoolean("modern_ite:stock_roll",true);
        boolean forced=data.getBoolean("modern_ite:forced_melee_active");data.remove("modern_ite:forced_melee_active");
        if(mob instanceof AbstractSkeleton skeleton){
            if(forced||BloodMoonEquipment.earlyEquipmentArcher(mob))skeleton.goalSelector.getAvailableGoals().stream().map(w->w.getGoal())
                    .filter(g->g instanceof SourceMeleeGoal||g instanceof net.minecraft.world.entity.ai.goal.MeleeAttackGoal)
                    .toList().forEach(skeleton.goalSelector::removeGoal);
            skeleton.reassessWeaponGoal();
        }
    }
    private static boolean golemBoosted(Mob mob){return IteConfig.bool("Entities.can_boost_iron_golem")&&mob.getPersistentData().getBoolean("modern_ite:golem_boost");}
    private static void syncGolemBoost(Mob mob){
        if(mob.getType()!=EntityType.IRON_GOLEM)return;
        // Repair saved zero-damage profiles on join and periodic sync, retaining nonzero custom values.
        var attack=mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if(attack!=null&&attack.getBaseValue()==0D)attack.setBaseValue(25D);
        if(!mob.getPersistentData().getBoolean("modern_ite:golem_boost"))return;
        var data=mob.getPersistentData();
        // Existing boosted saves already include the original +20 health.
        boolean before=!data.contains("modern_ite:golem_boost_effective")||data.getBoolean("modern_ite:golem_boost_effective");
        boolean desired=golemBoosted(mob);
        if(before!=desired){stat(mob,Attributes.MAX_HEALTH,Math.max(1,mob.getAttributeBaseValue(Attributes.MAX_HEALTH)+(desired?20:-20)));mob.setHealth(Math.min(mob.getHealth(),mob.getMaxHealth()));mob.refreshDimensions();}
        data.putBoolean("modern_ite:golem_boost_effective",desired);
    }
    private static void installGiant(Mob m){
        if(!(m instanceof PathfinderMob path))return;
        m.goalSelector.addGoal(0,new net.minecraft.world.entity.ai.goal.FloatGoal(path));
        m.goalSelector.addGoal(2,new net.minecraft.world.entity.ai.goal.MeleeAttackGoal(path,1.1,true));
        m.goalSelector.addGoal(6,new net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal(path,1));
        m.targetSelector.addGoal(2,new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(m,Player.class,true));
        m.targetSelector.addGoal(3,new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(m,net.minecraft.world.entity.npc.Villager.class,false));
        m.targetSelector.addGoal(4,new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(m,net.minecraft.world.entity.animal.Animal.class,true));
    }
    @SubscribeEvent(priority=EventPriority.LOW)
    public static void spawned(FinalizeSpawnEvent event){
        Mob m=event.getEntity();if(event.isCanceled()||event.isSpawnCancelled()||m.level().isClientSide)return;
        if(m instanceof Zombie z&&!(m instanceof ExtremeMob)&&MobAbilities.day(m.level())>32&&m.getRandom().nextInt(5)==0){z.setBaby(true);stat(m,Attributes.ATTACK_DAMAGE,m.getAttributeBaseValue(Attributes.ATTACK_DAMAGE)*.5);stat(m,Attributes.MOVEMENT_SPEED,.35);}
        BatRiders.finalizeRider(event);
        if(!IteReferenceSpawns.enabled()&&id(m).equals("mite:phase_spider")&&m.getRandom().nextInt(100)==0){
            String[] riders={"minecraft:skeleton","mite:longdead_guardian","mite:longdead","modern_ite:skeleton_blaze","mite:bone_lord","mite:ancient_bone_lord","modern_ite:skeleton_elite_lord","modern_ite:skeleton_fast_arrow","modern_ite:skeleton_zombie"};
            if(m.level() instanceof ServerLevel level){
                var allowed=java.util.Arrays.stream(riders).filter(type->SpawnPopulation.automaticAllowed(level,BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(type)))).toList();
                if(!allowed.isEmpty()){Mob rider=MobAbilities.summonId(m,allowed.get(m.getRandom().nextInt(allowed.size())),1);if(rider!=null)rider.startRiding(m,true);}
            }
        }
    }
    @SubscribeEvent public static void tick(EntityTickEvent.Post event){
        if(event.getEntity() instanceof Player p&&!p.level().isClientSide&&p.getPersistentData().getLong("modern_ite:boss_strength_suppression")>p.level().getGameTime())p.removeEffect(MobEffects.DAMAGE_BOOST);
        if(!(event.getEntity() instanceof Mob m)||!(m.level() instanceof ServerLevel level)||!m.isAlive())return;
        if(m.tickCount%10==0){if(m instanceof AbstractSkeleton skeleton&&!(m instanceof ExtremeMob))syncSkeletonMelee(skeleton);syncGolemBoost(m);}
        if(m instanceof Zombie zombie&&m.getPersistentData().getBoolean("modern_ite:siege_rider")&&!zombie.isBaby())zombie.setBaby(true);
        if(m instanceof Witch&&!(m instanceof ExtremeMob))MobAbilities.witchSupportTick(m);
        if(m instanceof WitherBoss wither&&WitherEncounters.isEnhanced(wither)){
            var t=m.getPersistentData();int invul=wither.getInvulnerableTicks();
            if(invul>0){t.putBoolean("modern_ite:wither_charging",true);if(m.tickCount%10==0)wither.heal(10);}
            else{
                if(t.getBoolean("modern_ite:wither_charging")&&!t.getBoolean("modern_ite:wither_initial")){t.putBoolean("modern_ite:wither_initial",true);witherWave(wither);}
                if(wither.getHealth()<=wither.getMaxHealth()/2&&!t.getBoolean("modern_ite:wither_half")){t.putBoolean("modern_ite:wither_half",true);witherWave(wither);}
            }
        }
        if(m instanceof EnderDragon dragon)dragonTick(dragon,level);
        if(m instanceof Bat bat&&(bat.isVehicle()||bat.isPassenger()))bat.setResting(false);
        if(m instanceof R196Bat bat&&bat.isVehicle()&&bat.getTarget()!=null){
            var prey=bat.getTarget();Vec3 aim=prey.position().subtract(bat.position()).normalize().scale(.025);bat.setDeltaMovement(bat.getDeltaMovement().add(aim.x,-.025,aim.z));
            if(!(prey instanceof Player))bat.setTarget(null);
        }
        if(m instanceof ZombifiedPiglin pig&&IteConfig.number("Entities.zombie_pigman_boost_chance")>0&&m.getPersistentData().getBoolean("modern_ite:pigman_boosted")&&MobAbilities.day(level)>128&&m.tickCount%30==0){
            int day=MobAbilities.day(level);
            for(var ally:level.getEntitiesOfClass(ZombifiedPiglin.class,m.getBoundingBox().inflate(16,8,16))){
                ally.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,40+day/32*10,pig.getRandom().nextInt(Math.max((day-96)/96,1))));
                ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,day/32*10,0));
            }
        }
        if(m instanceof AbstractSkeleton skeleton&&!BloodMoonEquipment.spawnEquipmentLocked(m)&&!SourceEnchantmentCombat.disarmed(m)&&IteConfig.number("Entities.bone_lord_and_longdead_change_weapon_chance")>0&&m.tickCount%10==0&&m.getTarget()!=null&&m.getSensing().hasLineOfSight(m.getTarget())&&m.getPersistentData().getBoolean("modern_ite:switch_weapon")){
            boolean bow=m.getMainHandItem().getItem() instanceof BowItem;
            if(bow&&m.distanceToSqr(m.getTarget())<25||!bow&&m.distanceToSqr(m.getTarget())>36){
                var data=m.getPersistentData();ItemStack spare=ItemStack.parseOptional(m.registryAccess(),data.getCompound("modern_ite:stocked_weapon"));
                if(!spare.isEmpty()){
                    // A broken weapon leaves a valid empty hand; encode it before changing equipment.
                    var stored=m.getMainHandItem().saveOptional(m.registryAccess());
                    if(MobAbilities.equipNaturalSpare(m,spare)){
                        data.put("modern_ite:stocked_weapon",stored);
                        skeleton.reassessWeaponGoal();
                    }
                }
            }
        }
        int giantCooldown=IteConfig.integer("Entities.giant_zombie_spawn_zombie_cooldown");
        if(id(m).equals("minecraft:giant")&&giantCooldown>0&&m.tickCount%giantCooldown==0)MobAbilities.summonId(m,"minecraft:zombie",1);
    }
    public static void witherWave(WitherBoss wither){
        for(int i=0;i<15;i++){
            Mob troop=MobAbilities.summonId(wither,i<5?"modern_ite:wither_skeleton_arrow":"minecraft:wither_skeleton",1,true);
            if(troop!=null)troop.getPersistentData().putBoolean("modern_ite:wither_minion",true);
        }
    }
    private static void dragonTick(EnderDragon d,ServerLevel level){
        boolean half=d.getHealth()<d.getMaxHealth()/2;var data=d.getPersistentData();
        if(half&&!data.getBoolean("modern_ite:dragon_half")){
            data.putBoolean("modern_ite:dragon_half",true);
            for(int i=0;i<5;i++)for(String type:new String[]{"modern_ite:zombie_elite_lord","modern_ite:skeleton_elite_lord","minecraft:ghast"}){
                Mob troop=MobAbilities.summonId(d,type,1,true);if(troop==null)continue;troop.getPersistentData().putBoolean("modern_ite:dragon_summoned",true);
                stat(troop,Attributes.MAX_HEALTH,troop.getAttributeBaseValue(Attributes.MAX_HEALTH)*3);
                if(troop instanceof Zombie)stat(troop,Attributes.ATTACK_DAMAGE,troop.getAttributeBaseValue(Attributes.ATTACK_DAMAGE)*3);troop.setHealth(troop.getMaxHealth());
            }
        }
        if(half&&d.tickCount%1200==0)for(ServerPlayer p:level.players())if(p.isAlive()&&!p.isSpectator()&&!p.isCreative()){
            p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,600));Mob troop=MobAbilities.summonId(d,"mite:revenant",1,true);if(troop!=null)troop.setTarget(p);
        }
        if(d.tickCount%(half?40:80)==0){
            if (d.getPhaseManager().getCurrentPhase() instanceof DragonFinalNovaPhase nova
                    && nova.modernIte$isPreparingFinalNova()) return;
            Player target=level.getNearestPlayer(d,128);if(target!=null&&!target.isCreative()&&!target.isSpectator()){
                d.getPhaseManager().setPhase(EnderDragonPhase.CHARGING_PLAYER);
                d.getPhaseManager().getPhase(EnderDragonPhase.CHARGING_PLAYER).setTarget(target.position());
            }
        }
    }
    @SubscribeEvent(priority=EventPriority.HIGH)
    public static void incoming(LivingIncomingDamageEvent event){
        if(event.isCanceled()||event.getEntity().level().isClientSide)return;
        LivingEntity victim=event.getEntity();DamageSource src=event.getSource();Entity attacker=src.getEntity();
        if(victim instanceof ElementalMaterial e&&e.modernIteMaterial()==1&&src.is(DamageTypeTags.IS_FIRE))event.setAmount(event.getAmount()*2);
        if(victim instanceof EnderDragon d){
            if(d.getHealth()<d.getMaxHealth()*IteConfig.number("Entities.ender_dragon_immune_to_arrow_health_percent")&&src.is(DamageTypeTags.IS_PROJECTILE)){event.setCanceled(true);return;}
            if(d.getHealth()<150)event.setAmount(event.getAmount()*.8F);
            if(attacker instanceof Player player&&d.getRandom().nextFloat()<IteConfig.number("Entities.ender_dragon_attack_wither_chance"))player.addEffect(new MobEffectInstance(MobEffects.WITHER,200));
        }
        if(attacker instanceof IronGolem golem&&golem.getType()==EntityType.IRON_GOLEM&&src.getDirectEntity()==attacker)event.setAmount(25+(golemBoosted(golem)?3:0));
        if(victim instanceof Bat&&victim.getPersistentData().hasUUID("modern_ite:summoner")&&src.is(DamageTypeTags.WITCH_RESISTANT_TO))event.setCanceled(true);
    }
    @SubscribeEvent public static void damaged(LivingDamageEvent.Post event){
        if(event.getNewDamage()<=0)return;
        if(event.getSource().getEntity() instanceof EnderMan&&event.getSource().getDirectEntity()==event.getSource().getEntity()){event.getEntity().push(0,.6,0);event.getEntity().hurtMarked=true;}
        if(event.getSource().getEntity() instanceof EnderDragon dragon&&event.getEntity() instanceof Player player){
            if(IteConfig.bool("Entities.ender_dragon_attack_slowness"))player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,300));
            if(dragon.level() instanceof ServerLevel level&&dragon.getRandom().nextBoolean()){
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) {
                    bolt.setDamage(bolt.getDamage() * BossSummonedMobs.DRAGON_DAMAGE_MULTIPLIER);
                    BossSummonedMobs.markBossHazard(bolt);
                    bolt.moveTo(player.position().add(dragon.getRandom().nextInt(17) - 8, 0, dragon.getRandom().nextInt(17) - 8));
                    level.addFreshEntity(bolt);
                }
            }
        }
        if(IteConfig.bool("Entities.bat_poison_attack")&&event.getSource().getEntity() instanceof R196Bat bat&&bat.miteKind()!=MobKind.NIGHTWING&&bat.getRandom().nextBoolean())event.getEntity().addEffect(new MobEffectInstance(MobEffects.POISON,480));
        if(event.getSource().getEntity() instanceof ZombifiedPiglin pig&&event.getSource().getDirectEntity()==pig&&pig.getRandom().nextFloat()<IteConfig.number("Entities.nether_mod_attack_fire_chance"))event.getEntity().igniteForSeconds(5);
        if(event.getSource().getEntity() instanceof MagmaCube cube&&cube.getRandom().nextFloat()<IteConfig.number("Entities.nether_mod_attack_fire_chance"))event.getEntity().igniteForSeconds(100);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void death(LivingDeathEvent event){
        if(event.isCanceled()||!(event.getEntity() instanceof Mob m)||m.level().isClientSide)return;
        if(m.getType()==EntityType.SPIDER&&m.getRandom().nextInt(100)<3)MobAbilities.summonId(m,"mite:wood_spider",4);
    }
    @SubscribeEvent public static void drops(LivingDropsEvent event){
        if(!(event.getEntity() instanceof Mob m)||m instanceof ExtremeMob)return;String key=id(m);
        if(m instanceof ElementalMaterial material&&material.modernIteMaterial()==2){
            event.getDrops().removeIf(drop->BuiltInRegistries.ITEM.getKey(drop.getItem().getItem()).toString().equals("mite:ancient_metal_block"));drop(event,"mite:ancient_metal_ingot",1);
        }
        if(!event.isRecentlyHit())return;
        if(key.equals("mite:revenant")){event.getDrops().removeIf(drop->drop.getItem().is(Items.ROTTEN_FLESH));drop(event,"minecraft:lapis_lazuli",1+m.getRandom().nextInt(3));}
        if(key.equals("mite:infernal_creeper")){drop(event,"minecraft:tnt",1+m.getRandom().nextInt(2));if(m.getRandom().nextInt(100)<5)drop(event,"minecraft:blaze_powder",1);}
        if(key.equals("mite:demon_spider")&&m.getRandom().nextInt(100)<5)drop(event,"minecraft:blaze_powder",1);
        if(key.equals("mite:phase_spider")&&m.getRandom().nextInt(100)<5)drop(event,"minecraft:ender_pearl",1);
        if(key.equals("minecraft:giant"))drop(event,MobAbilities.day(m.level())<128?"mite:ancient_metal_nugget":"mite:mithril_ingot",MobAbilities.day(m.level())<128?4+m.getRandom().nextInt(2):1);
    }
    private static void drop(LivingDropsEvent e,String id,int n){var stack=MobAbilities.item(id);if(stack.isEmpty())return;stack.setCount(n);var m=e.getEntity();e.getDrops().add(new net.minecraft.world.entity.item.ItemEntity(m.level(),m.getX(),m.getY(),m.getZ(),stack));}
    @SubscribeEvent public static void effect(MobEffectEvent.Applicable event){
        LivingEntity entity=event.getEntity();
        if(entity instanceof ExtremeMob e&&(e.extremeKind()==ExtremeKind.ANNIHILATION_SKELETON
                ||e.extremeKind()==ExtremeKind.ZOMBIE_BOSS&&event.getEffectInstance()!=null
                    &&!event.getEffectInstance().is(MobEffects.MOVEMENT_SPEED)&&!event.getEffectInstance().is(MobEffects.DAMAGE_BOOST))
                ||entity instanceof Bat&&entity.getPersistentData().hasUUID("modern_ite:summoner"))event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }
    @SubscribeEvent public static void interact(PlayerInteractEvent.EntityInteract event){
        if(event.getLevel().isClientSide||event.getEntity().isSpectator())return;
        if (event.getTarget() instanceof Bat bat && event.getItemStack().isEmpty() && !bat.isVehicle()
                && event.getEntity().startRiding(bat, true)) {
            bat.setResting(false);
            if (event.getEntity() instanceof ServerPlayer player) LegacyAchievements.award(player, "ride_bat");
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
        if(IteConfig.bool("Entities.can_boost_iron_golem")&&event.getTarget() instanceof IronGolem golem&&golem.getType()==EntityType.IRON_GOLEM&&!golem.getPersistentData().getBoolean("modern_ite:golem_boost")
                &&BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem()).toString().equals("mite:mithril_block")){
            golem.getPersistentData().putBoolean("modern_ite:golem_boost",true);golem.getPersistentData().putBoolean("modern_ite:golem_boost_effective",true);stat(golem,Attributes.MAX_HEALTH,golem.getAttributeBaseValue(Attributes.MAX_HEALTH)+20);golem.setHealth(golem.getMaxHealth());golem.refreshDimensions();
            if(!event.getEntity().isCreative())event.getItemStack().shrink(1);event.setCanceled(true);event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }
    @SubscribeEvent public static void size(net.neoforged.neoforge.event.entity.EntityEvent.Size event){
        if(event.getEntity() instanceof IronGolem g&&g.getType()==EntityType.IRON_GOLEM&&golemBoosted(g))event.setNewSize(EntityDimensions.scalable(1.9F,3.5F));
    }
    @SubscribeEvent public static void witherBlast(ExplosionEvent.Start event){
        if(!(event.getExplosion().getDirectSourceEntity() instanceof WitherBoss wither)||!WitherEncounters.isEnhanced(wither)||wither.getPersistentData().getBoolean("modern_ite:wither_blast"))return;
        event.setCanceled(true);wither.getPersistentData().putBoolean("modern_ite:wither_blast",true);
        try{wither.level().explode(wither,Explosion.getDefaultDamageSource(wither.level(),wither),new R196ExplosionCalculator(wither,event.getExplosion().radius()*2),wither.getX(),wither.getY()+wither.getEyeHeight(),wither.getZ(),event.getExplosion().radius(),false,Level.ExplosionInteraction.MOB);}
        finally{wither.getPersistentData().remove("modern_ite:wither_blast");}
    }
}
