package io.github.ningmeng123.modernite.entity;

import io.github.ningmeng123.mite.api.MiteExtensions;
import io.github.ningmeng123.mite.entity.MobKind;
import io.github.ningmeng123.mite.registry.MiteMobs;
import io.github.ningmeng123.mite.rules.R196SpawnRules;
import io.github.ningmeng123.mite.worldgen.R196MobSpawning;
import io.github.ningmeng123.modernite.config.IteConfig;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import static io.github.ningmeng123.modernite.entity.ExtremeKind.*;

/** Real reference biome additions, positioned exclusions and retaliation summons. @author NingMeng123 */
@GameTestHolder("modern_ite")
@PrefixGameTestTemplate(false)
public final class IteReferenceSpawnGameTests {
    private IteReferenceSpawnGameTests() {}

    @GameTest(template="gear_empty",batch="reference_ite_spawns")
    public static void constructorAdditionsRetainUnderworldDuplicatesAndUseNetherHabitats(GameTestHelper h) {
        try(Fixture f=new Fixture(h)) {
            var site=f.site;site.date(224,224,true);
            for(ServerLevel level:site.level.getServer().getAllLevels()) {
                List<R196MobSpawning.Entry> entries=new ArrayList<>();
                BlockPos pos=BlockPos.containing(site.origin);
                if(level.dimension()==Level.NETHER)pos=pos.atY(150);
                IteReferenceSpawns.addEntries(context(level),pos,entries);
                if(level.dimension()==Level.OVERWORLD) {
                    h.assertTrue(originalEntries(entries)==6,"The six old ITE additions survive alongside the unlocked Extra candidates");
                    assertEntry(h,entries,EntityType.GIANT,10,1,1,4);
                    assertEntry(h,entries,EntityType.ZOMBIFIED_PIGLIN,2,1,1,4);
                    assertEntry(h,entries,ExtremeMobs.type(ZOMBIE_IRON_BUCKET),20,1,1,4);
                    assertEntry(h,entries,ExtremeMobs.type(EXCHANGER),7,1,1,1);
                    assertEntry(h,entries,EntityType.GHAST,10,1,1,1);
                    assertEntry(h,entries,MiteMobs.type(MobKind.ANCIENT_BONE_LORD),10,1,1,1);
                    assertEntry(h,entries,ExtremeMobs.type(ZOMBIE_LORD),2,1,1,1);
                }else if(MobAbilities.underground(level)) {
                    h.assertTrue(originalEntries(entries)==10,"Underworld retains the six parent additions and four child additions");
                    for(var kind:List.of(ZOMBIE_LORD,ANNIHILATION_SKELETON,WANDERING_WITCH))
                        h.assertTrue(entries.stream().filter(entry->entry.type()==ExtremeMobs.type(kind)).count()==2,"Both constructor additions survive: "+kind);
                    assertEntry(h,entries,MiteMobs.type(MobKind.HELLHOUND),15,1,2,8);
                    assertEntry(h,entries,ExtremeMobs.type(ZOMBIE_IRON_BUCKET),40,1,1,4);
                    assertEntry(h,entries,ExtremeMobs.type(EXCHANGER),12,1,1,1);
                    assertEntry(h,entries,ExtremeMobs.type(ZOMBIE_CALLER),2,1,1,2);
                    assertEntry(h,entries,ExtremeMobs.type(SKELETON_FLOATING),3,1,1,4);
                }else if(level.dimension()==Level.NETHER) {
                    h.assertTrue(originalEntries(entries)==5,"The Nether pool includes all four reference identities and a hellhound entry");
                    var hellhound=MiteMobs.type(MobKind.HELLHOUND);
                    assertEntry(h,entries,hellhound,20,1,2,8);
                    assertEntry(h,entries,ExtremeMobs.type(ZOMBIE_GHAST),6,1,1,4);
                    assertEntry(h,entries,ExtremeMobs.type(EXCHANGER),5,1,1,1);
                    assertEntry(h,entries,ExtremeMobs.type(ZOMBIE_LORD),2,1,1,1);
                    assertEntry(h,entries,ExtremeMobs.type(WANDERING_WITCH),1,1,1,1);
                    var hostEntry=entries.stream().filter(entry->entry.type()==hellhound).findFirst().orElseThrow();
                    var merged=IteReferenceSpawns.pool(context(level),pos,List.of(hostEntry));
                    h.assertTrue(merged.stream().filter(entry->entry.type()==hellhound).count()==1,
                            "The host hellhound entry keeps one natural slot when ITE is loaded");
                }else if(level.dimension()==Level.END)h.assertTrue(entries.isEmpty(),"End clears the parent additions");
            }
        }
        h.succeed();
    }

    @GameTest(template="gear_empty",batch="reference_ite_spawns")
    public static void unlockedNetherCandidatesQualifyAndJoinNaturally(GameTestHelper h) {
        try(Fixture f=new Fixture(h)) {
            var site=f.site;
            var nether=site.level.getServer().getLevel(Level.NETHER);
            var pos=BlockPos.containing(site.origin.x,150,site.origin.z);
            var lord=ExtremeMobs.type(ZOMBIE_LORD);
            f.preset.set("wandering_witch_spawn_chance_overworld",100);
            site.date(64,64,true);
            h.assertFalse(IteReferenceSpawns.naturalAllowed(nether,lord,pos),"The Nether shares the configured species date");
            site.date(224,224,true);
            var pool=IteReferenceSpawns.pool(context(nether),pos,List.of());
            for(var kind:List.of(ZOMBIE_LORD,WANDERING_WITCH,SKELETON_FLOATING,MINER_ZOMBIE,BLACK_INFERNAL_CREEPER,
                    UNDYING_ZOMBIE_EMPEROR,WITCH_LORD,TIME_LORD)) {
                h.assertTrue(pool.stream().anyMatch(entry->entry.type()==ExtremeMobs.type(kind)),"Unlocked Nether candidate: "+kind);
            }
            for(var kind:List.of(MIMIC_ZOMBIE,ZOMBIE_BOSS))
                h.assertFalse(pool.stream().anyMatch(entry->entry.type()==ExtremeMobs.type(kind)),"Scripted identity stays outside natural pools: "+kind);

            var floor=pos.below();
            var previous=nether.getBlockState(floor);
            nether.setBlockAndUpdate(floor,Blocks.NETHERRACK.defaultBlockState());
            try {
                site.player(nether,Vec3.atBottomCenterOf(pos).add(32,0,0));
                h.assertFalse(R196MobSpawning.eligibleChunks(nether,true).isEmpty(),
                        "A Nether player supplies the scheduler's eligible chunks and hostile capacity");
                var remaining=new HashSet<EntityType<?>>(List.of(lord,MiteMobs.type(MobKind.GHOUL)));
                var random=RandomSource.create(58_748L);
                for(int draw=0;draw<4096&&!remaining.isEmpty();draw++) {
                    var selected=R196MobSpawning.select(nether,pos,R196SpawnRules.Category.MONSTER,random,false,true);
                    if(selected!=null)remaining.remove(selected.type());
                }
                h.assertTrue(remaining.isEmpty(),"The combined scheduler selects Nether mobs from both mods: "+remaining);
                for(var type:List.of(lord,ExtremeMobs.type(WANDERING_WITCH),ExtremeMobs.type(SKELETON_FLOATING),RabidDogContent.RABID_DOG.get())) {
                    h.assertTrue(pool.stream().anyMatch(entry->entry.type()==type),"The live ITE pool contains "+type);
                    Mob mob=type.create(nether);
                    h.assertTrue(mob!=null,"Registered Nether candidate creates: "+type);
                    site.mobs.add(mob);
                    mob.moveTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);
                    h.assertTrue(R196MobSpawning.qualifiesWithEvent(mob,nether,MobSpawnType.NATURAL,true,true),
                            "The actual Nether placement predicate accepts "+type);
                    var result=R196MobSpawning.finalizeNaturalMonster(nether,mob,null,1);
                    h.assertTrue(result.monsters()==1&&mob.isAddedToLevel()&&mob.getSpawnType()==MobSpawnType.NATURAL,
                            "The scheduler admits one real natural Nether spawn for "+type);
                    mob.discard();
                    SpawnPopulation.release(mob);
                }
            } finally {
                nether.setBlockAndUpdate(floor,previous);
                SpawnPopulation.clearReservations(nether);
            }
        }
        h.succeed();
    }

    @GameTest(template="gear_empty",batch="reference_ite_spawns")
    public static void defaultIteFloorPreservesLaterBaseDatesAndAddsUnlockedExtraSpecies(GameTestHelper h) {
        try(Fixture f=new Fixture(h)) {
            var site=f.site;var pos=net.minecraft.core.BlockPos.containing(site.origin);
            site.date(32,32,true);
            h.assertFalse(IteReferenceSpawns.naturalAllowed(site.level,ExtremeMobs.type(ZOMBIE_LORD),pos),"ITE zombie lord waits for 64 complete days");
            h.assertFalse(IteReferenceSpawns.naturalAllowed(site.level,ExtremeMobs.type(ANNIHILATION_SKELETON),pos),"Overworld annihilation skeleton waits until after day 32");
            site.date(33,33,true);
            h.assertFalse(IteReferenceSpawns.naturalAllowed(site.level,ExtremeMobs.type(ANNIHILATION_SKELETON),pos),"The ITE floor also delays the old day-33 species");
            site.date(64,64,true);
            h.assertFalse(IteReferenceSpawns.naturalAllowed(site.level,ExtremeMobs.type(ZOMBIE_LORD),pos),"Day 64 is still inside the complete-day floor");
            h.assertFalse(IteReferenceSpawns.naturalAllowed(site.level,ExtremeMobs.type(WANDERING_WITCH),pos),"Wandering witch's strict >64 comparison is preserved");
            site.date(65,65,true);
            h.assertTrue(IteReferenceSpawns.naturalAllowed(site.level,ExtremeMobs.type(ZOMBIE_LORD),pos),"Zombie lord unlocks on day 65");
            h.assertTrue(IteReferenceSpawns.naturalAllowed(site.level,ExtremeMobs.type(ANNIHILATION_SKELETON),pos),"Annihilation skeleton unlocks on day 65");
            h.assertTrue(IteReferenceSpawns.naturalAllowed(site.level,ExtremeMobs.type(WANDERING_WITCH),pos),"Wandering witch unlocks on day 65");
            site.date(160,160,true);site.level.setDayTime(159*24_000L+18_000L);
            h.assertTrue(IteReferenceSpawns.naturalAllowed(site.level,EntityType.GHAST,pos),"A late blood night permits the overworld ghast");
            h.assertFalse(IteReferenceSpawns.naturalAllowed(site.level,MiteMobs.type(MobKind.ANCIENT_BONE_LORD),pos),"Ancient bone lord still waits for day 192");
            site.date(192,192,true);
            h.assertTrue(IteReferenceSpawns.naturalAllowed(site.level,MiteMobs.type(MobKind.ANCIENT_BONE_LORD),pos),"Ancient bone lord permits the full blood date from day 192");
            for(var kind:List.of(ZOMBIE_IRON_BUCKET,RUN_CREEPER,WITCH_LORD,UNDYING_ZOMBIE_EMPEROR)) {
                h.assertTrue(IteReferenceSpawns.naturalAllowed(site.level,ExtremeMobs.type(kind),pos),"Unlocked Extra identity has its eligible reference natural entry: "+kind);
                h.assertTrue(IteReferenceSpawns.automaticAllowed(site.level,ExtremeMobs.type(kind)),"Scripted event remains available: "+kind);
            }
        }
        h.succeed();
    }

    @GameTest(template="gear_empty",batch="reference_ite_spawns")
    public static void giantAndAncientKeepTheirPositionedExclusionRadii(GameTestHelper h) {
        try(Fixture f=new Fixture(h)) {
            var site=f.site;site.date(224,224,true);var pos=net.minecraft.core.BlockPos.containing(site.origin);site.player(0);
            for(var type:List.of(EntityType.GIANT,MiteMobs.type(MobKind.ANCIENT_BONE_LORD))) {
                h.assertTrue(IteReferenceSpawns.naturalAllowed(site.level,type,pos),"The unoccupied blood-date candidate is available: "+type);
                Mob existing=site.mob(type);existing.moveTo(site.origin.add(type==EntityType.GIANT?95:63,0,0));
                h.assertTrue(site.level.addFreshEntity(existing),"Existing exclusion control joins");
                h.assertFalse(IteReferenceSpawns.naturalAllowed(site.level,type,pos),"Same species inside its original 96/64 radius blocks a candidate");
                existing.discard();SpawnPopulation.clearReservations(site.level);
                Mob pending=site.mob(type);
                h.assertTrue(SpawnPopulation.reserveNatural(pending),"A rare candidate reserves before it becomes section-visible");
                h.assertTrue(IteReferenceSpawns.naturalAllowed(site.level,pending),"Rechecking the reserved candidate excludes its own transaction");
                h.assertFalse(IteReferenceSpawns.naturalAllowed(site.level,type,pos),"The pool sees the pending rare candidate in the same tick");
                h.assertFalse(SpawnPopulation.reserveNatural(site.mob(type)),"A second pending rare candidate is rejected in the same tick");
                SpawnPopulation.release(pending);
                h.assertTrue(IteReferenceSpawns.naturalAllowed(site.level,type,pos),"A canceled or failed reservation releases the rare slot");
                pending.discard();SpawnPopulation.clearReservations(site.level);
            }
        }
        h.succeed();
    }

    @GameTest(template="gear_empty",batch="reference_ite_spawns")
    public static void liveSpeciesDatesAndWanderingChanceApplyToSourceCandidates(GameTestHelper h) {
        try(Fixture f=new Fixture(h)) {
            var site=f.site;var pos=net.minecraft.core.BlockPos.containing(site.origin);
            f.preset.set("extreme_mob_spawn_limit_day",1);site.date(32,32,true);site.level.setDayTime(31*24_000L+18_000L);
            site.level.updateSkyBrightness();
            h.assertFalse(IteReferenceSpawns.naturalAllowed(site.level,EntityType.GHAST,pos),"The default ghast date still excludes an early blood night");
            f.preset.set("ghast_spawn_limit_day",32);
            h.assertTrue(IteReferenceSpawns.naturalAllowed(site.level,EntityType.GHAST,pos),"Editing the ghast date immediately permits the existing blood-night candidate");
            f.preset.set("ghast_spawn_limit_day",33);
            h.assertFalse(IteReferenceSpawns.naturalAllowed(site.level,EntityType.GHAST,pos),"Raising the same live ghast date immediately relocks it");
            var ancient=MiteMobs.type(MobKind.ANCIENT_BONE_LORD);
            f.preset.set("ancient_bone_lord_spawn_limit_day",32);
            h.assertTrue(IteReferenceSpawns.naturalAllowed(site.level,ancient,pos),"The ancient lord now consumes its editable date while keeping its blood-date condition");
            f.preset.set("ancient_bone_lord_spawn_limit_day",33);
            h.assertFalse(IteReferenceSpawns.naturalAllowed(site.level,ancient,pos),"Raising the ancient-lord date relocks only new candidates");
            f.preset.set("wandering_witch_spawn_limit_day_overworld",32);
            h.assertTrue(IteReferenceSpawns.naturalAllowed(site.level,ExtremeMobs.type(WANDERING_WITCH),pos),"The wandering-witch date is editable below the old hard-coded day 65");
            Mob witch=site.mob(ExtremeMobs.type(WANDERING_WITCH));witch.setPos(site.origin.x,-49,site.origin.z);
            f.preset.set("wandering_witch_spawn_chance_overworld",0);
            for(int seed=0;seed<32;seed++) {
                witch.getRandom().setSeed(seed);
                h.assertFalse(witch.checkSpawnRules(site.level,net.minecraft.world.entity.MobSpawnType.NATURAL),"A zero configured chance blocks the real species predicate");
            }
            f.preset.set("wandering_witch_spawn_chance_overworld",100);
            h.assertTrue(hasQualifiedSeed(witch,site.level),"A hundred-percent configured chance permits a candidate when the independent source sky/light rolls pass");
            f.preset.set("wandering_witch_spawn_limit_day_overworld",33);
            h.assertFalse(witch.checkSpawnRules(site.level,net.minecraft.world.entity.MobSpawnType.NATURAL),"The live species date also reaches its actual qualification predicate");
            ServerLevel underworld=null;
            for(ServerLevel level:site.level.getServer().getAllLevels())if(MobAbilities.underground(level)){underworld=level;break;}
            // The minimal GameTest server creates three vanilla dimensions. Exercise the real
            // Underworld path too when the configured server includes that optional dimension.
            if(underworld!=null){
            f.preset.set("wandering_witch_spawn_limit_day_other",32);
            h.assertTrue(IteReferenceSpawns.naturalAllowed(underworld,ExtremeMobs.type(WANDERING_WITCH),pos),"The independent Underworld date permits its own source candidate");
            Mob underWitch=(Mob)ExtremeMobs.type(WANDERING_WITCH).create(underworld);site.mobs.add(underWitch);
            underWitch.moveTo(pos.getX()+.5,-49,pos.getZ()+.5,0,0);
            f.preset.set("wandering_witch_spawn_chance_underworld",0);
            h.assertFalse(underWitch.checkSpawnRules(underworld,net.minecraft.world.entity.MobSpawnType.NATURAL),"The Underworld chance independently blocks the real species predicate");
            f.preset.set("wandering_witch_spawn_chance_underworld",100);
            h.assertTrue(hasQualifiedSeed(underWitch,underworld),"The Underworld chance permits a candidate when its other source rolls pass without changing the overworld date");
            f.preset.set("wandering_witch_spawn_limit_day_other",33);
            h.assertFalse(underWitch.checkSpawnRules(underworld,net.minecraft.world.entity.MobSpawnType.NATURAL),"Raising the Underworld date reaches its actual qualification predicate");
            }
        } finally { h.getLevel().updateSkyBrightness(); }
        h.succeed();
    }

    @GameTest(template="gear_empty",batch="reference_ite_spawns")
    public static void passiveWitchesDoNotMakeTroopsAndWanderingRetaliationWaits160Ticks(GameTestHelper h) {
        try(Fixture f=new Fixture(h)) {
            var site=f.site;site.date(224,224,true);var player=site.player(20);
            Mob ordinary=site.mob(EntityType.WITCH);ordinary.setTarget(player);
            h.assertTrue(site.level.addFreshEntity(ordinary),"Ordinary witch control joins");
            for(int tick=0;tick<200;tick++)MobAbilities.witchSupportTick(ordinary);
            h.assertTrue(SpawnPopulation.supportCount(ordinary)==0,"A target alone never starts the old modern eight-second mixed troop loop");
            ordinary.setLastHurtByMob(player);MobAbilities.witchSupportTick(ordinary);
            h.assertTrue(ordinary.getPersistentData().getInt("modern_ite:reference_wolf_countdown")==60,"Ordinary retaliation schedules the R196 sixty-tick wolf call");
            Mob wandering=site.mob(ExtremeMobs.type(WANDERING_WITCH));var state=(ExtremeMob)wandering;
            wandering.setTarget(player);state.extremeMemory().cursed=true;
            h.assertTrue(site.level.addFreshEntity(wandering),"Wandering witch control joins");
            for(int tick=0;tick<200;tick++)MobAbilities.tick(wandering,state);
            h.assertTrue(SpawnPopulation.supportCount(wandering)==0,"A distant target without player injury cannot summon bats");
            wandering.setLastHurtByMob(player);MobAbilities.tick(wandering,state);
            for(int tick=0;tick<159;tick++)MobAbilities.tick(wandering,state);
            h.assertTrue(SpawnPopulation.supportCount(wandering)==0,"Retaliation does not fire before its 160-tick countdown finishes");
            MobAbilities.tick(wandering,state);
            var bats=f.support(wandering);
            h.assertTrue(bats.size()==4 && state.extremeMemory().supportCooldown==150,"First retaliation calls four bats and starts a 7.5-second cooldown: "+bats.size());
            h.assertTrue(bats.stream().allMatch(bat->bat.getType()==MiteMobs.type(MobKind.GIANT_VAMPIRE_BAT)||bat.getType()==MiteMobs.type(MobKind.NIGHTWING)),"Wandering witch summons only its original large bats/nightwings");
            h.assertTrue(bats.stream().allMatch(bat->bat.getTarget()==player),"All summoned bats inherit the valid retaliation target");
            bats.forEach(Mob::discard);
            player.moveTo(site.origin.add(2,0,0));
            MobAbilities.tick(wandering,state);
            h.assertTrue(state.extremeMemory().fleeingPotion==80 && f.support(wandering).isEmpty(),
                    "Escaping still throws a potion but cannot bypass the retaliation cooldown");
            player.moveTo(site.origin.add(20,0,0));
            for(int tick=2;tick<150;tick++)MobAbilities.tick(wandering,state);
            h.assertTrue(state.extremeMemory().supportCooldown==1 && f.support(wandering).isEmpty(),"Cooldown still applies at tick 149");
            player.moveTo(site.origin.add(2,0,0));
            MobAbilities.tick(wandering,state);
            var second=f.support(wandering);
            h.assertTrue(second.size()==4,"Close-range escape can call four more bats at tick 150");
            second.forEach(Mob::discard);
            player.moveTo(site.origin.add(20,0,0));
            for(int tick=0;tick<11;tick++)MobAbilities.tick(wandering,state);
            h.assertTrue(f.support(wandering).isEmpty(),"Pending retaliation cannot bypass the escape cooldown");
            for(int tick=0;tick<161;tick++)MobAbilities.tick(wandering,state);
            h.assertTrue(f.support(wandering).size()==4,"A wandering witch can summon again after eight previous bats");
        }
        h.succeed();
    }

    @GameTest(template="gear_empty",batch="reference_ite_spawns")
    public static void witchLordLimitsOnlyBatsAndSpiders(GameTestHelper h) {
        try(Fixture f=new Fixture(h)) {
            var site=f.site;site.date(224,224,true);
            Mob lord=site.mob(ExtremeMobs.type(WITCH_LORD));
            var state=(ExtremeMob)lord;var memory=state.extremeMemory();
            lord.setTarget(site.player(20));memory.cursed=true;
            h.assertTrue(site.level.addFreshEntity(lord),"Witch lord joins");
            for(int wave=1;wave<=4;wave++){
                MobAbilities.tick(lord,state);
                var troops=f.support(lord).stream().filter(m->m.getType()!=ExtremeMobs.type(WANDERING_WITCH)).toList();
                h.assertTrue(troops.size()==4 && memory.supportCooldown==150,"Four mixed troops start a 150-tick cooldown, wave "+wave);
                h.assertTrue(troops.stream().filter(m->m.getType()==MiteMobs.type(MobKind.VAMPIRE_BAT)).count()==2
                        &&troops.stream().filter(m->m.getType()==EntityType.SPIDER||m.getType()==EntityType.CAVE_SPIDER).count()==2,
                        "Bats and spiders share a single four-mob wave");
                troops.forEach(Mob::discard);
                if(wave==1){
                    var saved=new CompoundTag();lord.saveWithoutId(saved);
                    Mob copy=site.mob(ExtremeMobs.type(WITCH_LORD));copy.load(saved);
                    var loaded=((ExtremeMob)copy).extremeMemory();
                    h.assertTrue(loaded.supportCooldown==150 && loaded.summons==1,
                            "The independent wandering-witch count and bat/spider cooldown survive reload");
                    var legacy=saved.getCompound("ModernIteAbilities");
                    legacy.putInt("BatSpiderSummons",12);
                    legacy.putInt("SupportCooldown",300);
                    copy.load(saved);
                    h.assertTrue(loaded.supportCooldown==150,"Old witch cooldowns cannot exceed 150 ticks after loading");
                    var updated=new CompoundTag();copy.saveWithoutId(updated);
                    h.assertFalse(updated.getCompound("ModernIteAbilities").contains("BatSpiderSummons"),"Old lifetime counts are dropped");
                    var ally=f.support(lord).getFirst();
                    ally.setTarget(null);
                    lord.getPersistentData().putLong("modern_ite:witch_next_summon",site.level.getGameTime());
                    MobAbilities.witchSupportTick(lord);
                    h.assertTrue(ally.getTarget()==lord.getTarget() && f.support(lord).size()==1,
                            "An ally can reacquire the lord's target during bat/spider cooldown");
                }
                for(int tick=1;tick<150;tick++){
                    MobAbilities.tick(lord,state);
                    if(wave==1&&tick==20)h.assertTrue(memory.summons==2,"The second wandering witch arrives during bat/spider cooldown");
                }
                var remaining=f.support(lord);
                h.assertTrue(remaining.size()==2 && remaining.stream().allMatch(m->m.getType()==ExtremeMobs.type(WANDERING_WITCH)),
                        "No bat or spider returns before tick 150");
            }
            h.assertTrue(memory.summons==2,"Four mixed waves do not change the two-witch limit");
        }
        h.succeed();
    }

    @GameTest(template="gear_empty",batch="reference_ite_spawns")
    public static void mixedSummonsRespectLivePopulationAndRefillVacatedSlots(GameTestHelper h) {
        try(Fixture f=new Fixture(h)){
            var site=f.site;site.date(224,224,true);
            Mob lord=site.mob(ExtremeMobs.type(WITCH_LORD));
            var memory=((ExtremeMob)lord).extremeMemory();
            lord.setTarget(site.player(20));
            h.assertTrue(site.level.addFreshEntity(lord),"Witch lord joins");
            f.preset.set("local_hostile_limit",3);
            f.preset.set("blood_moon_local_hostile_limit",3);
            MobAbilities.witchSupportTick(lord);
            var first=f.support(lord);
            h.assertTrue(first.size()==2 && memory.supportCooldown==150,"A partial wave still starts the cooldown");
            f.preset.set("local_hostile_limit",32);
            f.preset.set("blood_moon_local_hostile_limit",48);
            for(int expected:List.of(6,8,8)){
                memory.supportCooldown=0;
                MobAbilities.witchSupportTick(lord);
                h.assertTrue(f.support(lord).size()==expected,"At most eight followers can be alive, expected "+expected);
            }
            first.forEach(Mob::discard);
            memory.supportCooldown=0;
            MobAbilities.witchSupportTick(lord);
            h.assertTrue(f.support(lord).size()==8,"Vacated slots can be filled on a later wave");
        }
        h.succeed();
    }

    private static MiteExtensions.SpawnContext context(ServerLevel level) {return new MiteExtensions.SpawnContext(level,R196SpawnRules.Category.MONSTER,null);}
    private static boolean hasQualifiedSeed(Mob mob,ServerLevel level){
        for(int seed=0;seed<1024;seed++){
            mob.getRandom().setSeed(seed);
            if(mob.checkSpawnRules(level,net.minecraft.world.entity.MobSpawnType.NATURAL))return true;
        }
        return false;
    }
    private static long originalEntries(List<R196MobSpawning.Entry> entries) {
        return entries.stream().filter(entry->entry.type()==EntityType.GIANT||entry.type()==EntityType.GHAST
                ||entry.type()==MiteMobs.type(MobKind.ANCIENT_BONE_LORD)||entry.type()==MiteMobs.type(MobKind.HELLHOUND)
                ||entry.type()==ExtremeMobs.type(ZOMBIE_LORD)||entry.type()==ExtremeMobs.type(ZOMBIE_PIGMAN_LORD)
                ||entry.type()==ExtremeMobs.type(ANNIHILATION_SKELETON)||entry.type()==ExtremeMobs.type(WANDERING_WITCH)).count();
    }
    private static void assertEntry(GameTestHelper h,List<R196MobSpawning.Entry> entries,EntityType<?> type,int weight,int min,int max,int pack) {
        h.assertTrue(entries.stream().anyMatch(entry->entry.type()==type&&entry.weight()==weight&&entry.minimum()==min&&entry.maximum()==max&&entry.pack()==pack),"Old entry preserves weight/group/pack: "+type);
    }
    private static final class Fixture implements AutoCloseable {
        final SpawnBalanceGameTests.Site site;final Settings preset;
        Fixture(GameTestHelper h) {
            preset=new Settings();
            preset.set("extreme_mob_spawn_limit_day",65);
            site=new SpawnBalanceGameTests.Site(h);
        }
        List<Mob> support(Mob owner) {
            var mobs=site.level.getEntitiesOfClass(Mob.class,owner.getBoundingBox().inflate(48),mob->mob.isAlive()
                    &&mob.getPersistentData().hasUUID(SpawnPopulation.SUMMONER)
                    &&mob.getPersistentData().getUUID(SpawnPopulation.SUMMONER).equals(owner.getUUID()));
            for(var mob:mobs)if(!site.mobs.contains(mob))site.mobs.add(mob);
            return mobs;
        }
        @Override public void close() {site.close();preset.close();}
    }
    /** Test snapshots must override a previously received server snapshot, not just the local config cache. */
    static final class Settings implements AutoCloseable {
        private final java.util.Map<String,Object> previous=IteConfig.effectiveSnapshot();
        private final boolean hadRemote=previous!=IteConfig.localSnapshot();
        Settings() {IteConfig.receiveServerSnapshot(previous);}
        void set(String key,Object value) {
            var values=new java.util.LinkedHashMap<>(IteConfig.effectiveSnapshot());
            values.put(key.substring(key.lastIndexOf('.')+1),value);IteConfig.receiveServerSnapshot(values);
        }
        @Override public void close() {if(hadRemote)IteConfig.receiveServerSnapshot(previous);else IteConfig.clearServerSnapshot();}
    }
}
