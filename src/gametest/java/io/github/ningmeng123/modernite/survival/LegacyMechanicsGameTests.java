package io.github.ningmeng123.modernite.survival;

import com.mojang.authlib.GameProfile;
import io.github.ningmeng123.mite.enchantment.R196Enchantments;
import io.github.ningmeng123.mite.enchantment.SourceEnchantmentCombat;
import io.github.ningmeng123.mite.registry.MiteTools;
import io.github.ningmeng123.mite.worldgen.MiteWorldDimensions;
import io.github.ningmeng123.modernite.config.IteConfig;
import io.github.ningmeng123.modernite.content.ExtremeLifeEvents;
import io.github.ningmeng123.modernite.enchantment.ExtremeEnchantments;
import io.github.ningmeng123.modernite.entity.ExtremeKind;
import io.github.ningmeng123.modernite.entity.ExtremeMob;
import io.github.ningmeng123.modernite.entity.ExtremeMobs;
import io.github.ningmeng123.modernite.entity.InfernalFireball;
import io.github.ningmeng123.modernite.entity.MobAbilities;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Real damage, catch XP, disarm transactions and persistent environmental thresholds. @author NingMeng123 */
@GameTestHolder("modern_ite") @PrefixGameTestTemplate(false)
public final class LegacyMechanicsGameTests {
    private LegacyMechanicsGameTests() {}

    @GameTest(template="gear_empty",batch="ite_config")
    public static void nativePlayerSuffocationUsesItsConfiguredDamage(GameTestHelper h) {
        try(ConfigRestore config=new ConfigRestore();Session session=new Session(h)) {
            var player=session.player;BlockPos feet=h.absolutePos(new BlockPos(2,3,2));
            player.moveTo(Vec3.atBottomCenterOf(feet));h.getLevel().setBlockAndUpdate(feet.above(),Blocks.STONE.defaultBlockState());
            config.set("in_wall_damage_for_player",3.5D);player.setHealth(1000);player.invulnerableTime=0;
            player.baseTick();h.assertTrue(Math.abs((1000-player.getHealth())-3.5F)<.001F,"The actual living base tick uses configured suffocation damage");
            config.set("in_wall_damage_for_player",0D);player.setHealth(1000);player.invulnerableTime=0;player.baseTick();
            h.assertTrue(player.getHealth()==1000,"Zero suppresses native player suffocation without changing the wall");
            h.getLevel().removeBlock(feet.above(),false);
        }h.succeed();
    }

    @GameTest(template="gear_empty",batch="ite_config")
    public static void dragonBreathSharesTheOwnersHistoryButHasNoCalendarMultiplier(GameTestHelper h) {
        var level = h.getLevel();
        long time = level.getDayTime();
        var zombie = ExtremeMobs.type(ExtremeKind.DRAGON_ZOMBIE).create(level);
        try (Session target = new Session(h); var clouds = new JoinedEntities<>(level, AreaEffectCloud.class)) {
            zombie.moveTo(target.player.position().add(3, 0, 0));
            MobAbilities.dragonBreath(zombie, target.player);
            var cloud = clouds.live().getFirst();
            h.assertTrue(cloud.getOwner() == zombie, "The breath has a monster owner");
            int hits = 0;
            for (long day : new long[]{1, 65, 161}) {
                level.setDayTime((day - 1) * 24000L + 6000L);
                for (int pulse = 0; pulse < 2; pulse++) {
                    target.player.setHealth(1000);
                    target.player.invulnerableTime = 0;
                    MobEffects.HARM.value().applyInstantenousEffect(cloud, zombie, target.player, 1, .5D);
                    h.assertValueEqual(1000F - target.player.getHealth(), Math.min(6F + hits++, 9F),
                            "Breath damage stops at nine points regardless of the day " + day);
                }
            }
            h.assertValueEqual(count(target.player, zombie), hits, "A cloud uses its mob owner as the responsible entity");
        } finally {
            level.setDayTime(time);
            zombie.discard();
        }
        h.succeed();
    }

    @GameTest(template="gear_empty",batch="ite_config")
    public static void ghastZombieBroadcastsNativeWarningBeforeEachVolley(GameTestHelper h) {
        var level = h.getLevel();
        var zombie = ExtremeMobs.type(ExtremeKind.ZOMBIE_GHAST).create(level);
        var abilities = (ExtremeMob)zombie;
        try (Session target = new Session(h); var shots = new JoinedEntities<>(level, InfernalFireball.class)) {
            zombie.moveTo(target.player.position().add(3, 0, 0));
            zombie.setTarget(target.player);
            var sounds = new ArrayList<Integer>();
            for (int tick = 0; tick < 130; tick++) {
                if (tick == 70) zombie.setSilent(true);
                MobAbilities.tick(zombie, abilities);
                sounds.addAll(target.levelEvents(zombie.blockPosition()));
                if (tick == 0) h.assertTrue(sounds.equals(List.of(LevelEvent.SOUND_GHAST_WARNING)) && shots.live().isEmpty(),
                        "Players hear the ghast warning before the projectile launches");
                if (tick == 9) h.assertTrue(shots.live().size() == 1 && sounds.size() == 2, "Launch follows the warning");
            }
            h.assertValueEqual(shots.live().size(), 3, "The silent third volley retains the sixty-tick cadence");
            h.assertValueEqual(sounds, List.of(LevelEvent.SOUND_GHAST_WARNING, LevelEvent.SOUND_GHAST_FIREBALL,
                    LevelEvent.SOUND_GHAST_WARNING, LevelEvent.SOUND_GHAST_FIREBALL), "One pair per audible volley");
        } finally { zombie.discard(); }
        h.succeed();
    }

    @GameTest(template="gear_empty",batch="ite_config")
    public static void ghastZombieMeleeAndVolleyShareOneCry(GameTestHelper h) {
        var zombie = ExtremeMobs.type(ExtremeKind.ZOMBIE_GHAST).create(h.getLevel());
        var abilities = (ExtremeMob)zombie;
        try (Session target = new Session(h)) {
            zombie.moveTo(target.player.position().add(1, 0, 0));
            MobAbilities.initialize(zombie, abilities);
            h.assertTrue(zombie.doHurtTarget(target.player), "The close-range attack lands");
            h.assertValueEqual(target.levelEvents(zombie.blockPosition()), List.of(LevelEvent.SOUND_GHAST_WARNING),
                    "A first melee hit immediately plays the ghast cry");
            zombie.setTarget(target.player);
            MobAbilities.tick(zombie, abilities);
            h.assertTrue(target.levelEvents(zombie.blockPosition()).isEmpty(), "Starting a volley does not double the cry");
        } finally { zombie.discard(); }
        h.succeed();
    }

    @GameTest(template="gear_empty",batch="ite_config")
    public static void monsterStepsCountOnePerAttackBeforeDefense(GameTestHelper h) {
        var level = h.getLevel();
        long previousDay = level.getDayTime();
        var first = EntityType.ZOMBIE.create(level);
        var other = EntityType.ZOMBIE.create(level);
        try (var config = new ConfigRestore(); var target = new Session(h); var untouched = new Session(h)) {
            level.setDayTime(6000L);
            config.set("stepped_mob_damage_factor", .5D);
            config.set("stepped_mob_damage_progress_max", 2D);
            var player = target.player;
            first.setTarget(player);
            first.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(5D);
            float baseline = meleeHit(first, player);
            h.assertValueEqual(baseline, 5F, "The first swing has no bonus");
            h.assertValueEqual(meleeHit(first, player), 6F, "A saved 0.5 coefficient still gives a whole point");
            config.set("stepped_mob_damage_progress_max", .25D);
            h.assertValueEqual(meleeHit(first, player), 7F, "The progress cap does not cap the hit count");
            h.assertValueEqual(first.getAttributeValue(Attributes.ATTACK_DAMAGE), 5D, "The mob attribute stays unchanged");
            config.set("stepped_mob_damage_factor", 0D);
            config.set("stepped_mob_damage_progress_increase_day", 1);
            level.setDayTime(160L * 24000L);
            float later = meleeHit(first, untouched.player);
            h.assertTrue(later > baseline, "The base hit can still grow with the calendar");
            h.assertValueEqual(meleeHit(first, player), later + 3F, "Progress only gates the integer count");
            other.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(5D);
            h.assertValueEqual(meleeHit(other, player), later, "A different attacker starts fresh");

            java.util.function.Consumer<LivingIncomingDamageEvent> cancel = event -> {
                if (event.getEntity() == player) event.setCanceled(true);
            };
            NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, LivingIncomingDamageEvent.class, cancel);
            try { h.assertValueEqual(meleeHit(first, player), 0F, "The hit is canceled"); }
            finally { NeoForge.EVENT_BUS.unregister(cancel); }
            h.assertValueEqual(count(player, first), 4, "Rejected hits never enter defense");
            config.set("stepped_mob_damage_progress_max", 0D);
            h.assertValueEqual(meleeHit(first, player), later, "Zero maximum disables stepping");
            h.assertValueEqual(count(player, first), 4, "Disabling pauses the saved counter");
        } finally { level.setDayTime(previousDay); first.discard(); other.discard(); }
        h.succeed();
    }

    @GameTest(template="gear_empty",batch="ite_config")
    public static void mobStepsCapTotalDamageAtOneAndAHalfTimesEachBaseHit(GameTestHelper h) {
        var level = h.getLevel();
        long previousDay = level.getDayTime();
        var zombie = EntityType.ZOMBIE.create(level);
        try (var session = new Session(h)) {
            level.setDayTime(6000L);
            var player = session.player;
            var attack = zombie.getAttribute(Attributes.ATTACK_DAMAGE);
            attack.setBaseValue(5D);
            for (float expected : new float[]{5F, 6F, 7F, 7.5F, 7.5F})
                h.assertValueEqual(meleeHit(zombie, player), expected, "An odd base preserves the fractional cap");
            h.assertValueEqual(attack.getValue(), 5D, "The cap does not compound into the attack attribute");
            attack.setBaseValue(2D);
            h.assertValueEqual(meleeHit(zombie, player), 3F, "A weaker attack immediately gets its own lower cap");
            attack.setBaseValue(20D);
            h.assertValueEqual(meleeHit(zombie, player), 26F, "Hits at the old cap still count toward a stronger attack");
            player.getPersistentData().getCompound("modern_ite:stepped_mobs_v1").putInt(zombie.getStringUUID(), 1_000_000);
            equipIron(player);
            float capped = meleeHit(zombie, player);
            h.assertValueEqual(capped, unsteppedHit(player, zombie.damageSources().mobAttack(zombie), 30F),
                    "A maxed counter turns 20 into a normal 30-point hit before armor");
        } finally { level.setDayTime(previousDay); zombie.discard(); }
        h.succeed();
    }

    @GameTest(template="gear_empty",batch="ite_config")
    public static void mobStepsShareOwnedDamageAndExcludeDragonsAndCubes(GameTestHelper h) {
        var level = h.getLevel();
        long previousDay = level.getDayTime();
        var shooter = EntityType.SKELETON.create(level);
        var arrow = EntityType.ARROW.create(level);
        var slime = EntityType.SLIME.create(level);
        var dragon = EntityType.ENDER_DRAGON.create(level);
        try (var session = new Session(h)) {
            level.setDayTime(6000L);
            var player = session.player;
            shooter.moveTo(player.position().add(1, 0, 0));
            arrow.setOwner(shooter);
            var sources = level.damageSources();
            h.assertValueEqual(hit(player, sources.arrow(arrow, shooter), 5F), 5F, "The arrow starts the counter");
            h.assertValueEqual(hit(player, sources.mobAttack(shooter), 5F), 6F, "Melee shares the shooter's counter");
            h.assertValueEqual(hit(player, sources.explosion(shooter, shooter), 5F), 9.5F, "Explosion starts at 7.5 before two steps");
            h.assertValueEqual(hit(player, sources.indirectMagic(arrow, shooter), 5F), 7.5F, "The next hit caps against its own base of five");
            h.assertValueEqual(count(player, shooter), 4, "Only one entry per accepted hit");
            h.assertValueEqual(hit(player, sources.magic(), 5F), 5F, "Ownerless damage stays independent");
            for (var exempt : List.of(slime, dragon)) {
                exempt.moveTo(player.position().add(1, 0, 0));
                float one = hit(player, sources.mobAttack(exempt), 2F);
                float two = hit(player, sources.mobAttack(exempt), 2F);
                h.assertTrue(one > 0 && one == two && count(player, exempt) == 0, "Dragons and slimes never build a combo");
            }
            equipIron(player);
            var arrowHit = sources.arrow(arrow, shooter);
            h.assertValueEqual(hit(player, arrowHit, 5F), unsteppedHit(player, arrowHit, 7.5F),
                    "A capped arrow goes through the same armor as a regular 7.5-point arrow");
            var explosion = sources.explosion(shooter, shooter);
            h.assertValueEqual(hit(player, explosion, 4F), unsteppedHit(player, explosion, 6F),
                    "The explosion multiplier and armor apply to the combined damage once");
        } finally { level.setDayTime(previousDay); shooter.discard(); arrow.discard(); slime.discard(); dragon.discard(); }
        h.succeed();
    }

    @GameTest(template="gear_empty",batch="ite_config")
    public static void mobStepsUseNormalArmorAndToughnessOnEveryHit(GameTestHelper h) {
        var level = h.getLevel();
        long previousDay = level.getDayTime();
        var zombie = EntityType.ZOMBIE.create(level);
        try (var session = new Session(h)) {
            level.setDayTime(6000L);
            var player = session.player;
            zombie.moveTo(player.position().add(1, 0, 0));
            var source = zombie.damageSources().mobAttack(zombie);
            equipIron(player);
            float first = hit(player, source, 12F);
            h.assertValueEqual(first, unsteppedHit(player, source, 12F), "The first hit uses unchanged armor");
            float second = hit(player, source, 12F);
            h.assertValueEqual(second, unsteppedHit(player, source, 13F), "Armor mitigates the entire second hit");
            h.assertTrue(first > 0F && second > first && second < first + 1F, "Armor mitigates part of the extra point");
            player.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(12D);
            float third = hit(player, source, 11F);
            h.assertValueEqual(third, unsteppedHit(player, source, 13F), "Toughness applies to the entire hit");
            h.assertTrue(third < second, "More toughness reduces damage for the same incoming amount");
            h.assertValueEqual(count(player, zombie), 3, "Control hits do not advance the counter");
        } finally { level.setDayTime(previousDay); zombie.discard(); }
        h.succeed();
    }

    @GameTest(template="gear_empty",batch="ite_config")
    public static void mobStepsRespectFractionalDamageAndAbsorption(GameTestHelper h) {
        var level = h.getLevel();
        long previousDay = level.getDayTime();
        var zombie = EntityType.ZOMBIE.create(level);
        try (var session = new Session(h)) {
            level.setDayTime(6000L);
            var player = session.player;
            zombie.moveTo(player.position().add(1, 0, 0));
            var source = zombie.damageSources().mobAttack(zombie);
            h.assertValueEqual(hit(player, source, .25F), .25F, "A fractional first hit has no damage floor");
            h.assertValueEqual(hit(player, source, .25F), .375F, "The cap also applies below one health point");
            player.getAttribute(Attributes.MAX_ABSORPTION).setBaseValue(20D);
            player.setAbsorptionAmount(20F);
            h.assertValueEqual(hit(player, source, 8F), 0F, "Absorption can cover the entire stepped hit");
            h.assertValueEqual(player.getAbsorptionAmount(), 10F, "Absorption takes the base and bonus exactly once");
        } finally { level.setDayTime(previousDay); zombie.discard(); }
        h.succeed();
    }

    @GameTest(template="gear_empty",batch="ite_config")
    public static void mobStepsApplyGuardProtectionResistanceAndPiercingOnce(GameTestHelper h) {
        var level = h.getLevel();
        long previousDay = level.getDayTime();
        var zombie = EntityType.ZOMBIE.create(level);
        try (var config = new ConfigRestore(); var session = new Session(h)) {
            level.setDayTime(6000L);
            config.set("player_enchant_defense", false);
            config.set("all_protection_v_defence_fraction", .1D);
            var player = session.player;
            player.setYRot(90F);
            player.setXRot(0F);
            zombie.moveTo(player.position().add(-1, 0, 0));
            var source = zombie.damageSources().mobAttack(zombie);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MiteTools.get("vibranium_sword")));
            h.assertTrue(ExtremeEnchantments.beginGuard(player, InteractionHand.MAIN_HAND), "Weapon guard starts");
            h.assertValueEqual(hit(player, source, 10F), 5F, "Guard halves the hit once");
            h.assertValueEqual(hit(player, source, 10F), 5.5F, "Guard also covers the bonus");
            player.stopUsingItem();
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            equipIron(player);
            var enchants = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
            for (var piece : player.getArmorSlots()) piece.enchant(enchants.getHolderOrThrow(Enchantments.PROTECTION), 5);
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0));
            float protectedHit = hit(player, source, 28F);
            h.assertValueEqual(protectedHit, unsteppedHit(player, source, 30F),
                    "Full Protection V and Resistance apply to the combined hit as usual");
            var weapon = new ItemStack(Items.IRON_SWORD);
            weapon.enchant(enchants.getHolderOrThrow(R196Enchantments.key("piercing")), 2);
            zombie.setItemInHand(InteractionHand.MAIN_HAND, weapon);
            float pierced = hit(player, source, 27F);
            h.assertValueEqual(pierced, unsteppedHit(player, source, 30F), "Piercing uses the normal armor calculation");
            h.assertTrue(pierced > protectedHit, "Piercing reduces the armor available to mitigate the hit");
        } finally { level.setDayTime(previousDay); zombie.discard(); }
        h.succeed();
    }

    @GameTest(template="gear_empty",batch="ite_config")
    public static void mobStepsRetainNativeFractionalCooldownDifferences(GameTestHelper h) {
        var level = h.getLevel();
        long previousDay = level.getDayTime();
        var zombie = EntityType.ZOMBIE.create(level);
        try (var session = new Session(h)) {
            level.setDayTime(6000L);
            var player = session.player;
            zombie.moveTo(player.position().add(1, 0, 0));
            var source = zombie.damageSources().mobAttack(zombie);
            h.assertValueEqual(hit(player, source, 12F), 12F, "Baseline attack");
            float health = player.getHealth();
            player.hurt(source, 11.5F); // 12.5 - 12
            h.assertValueEqual(health - player.getHealth(), .5F, "The cooldown accepts fractional differences");
            player.hurt(source, 11F);   // 13 - 12.5
            player.hurt(source, 9F);    // 12 <= 13
            h.assertValueEqual(health - player.getHealth(), 1F, "The next half point applies and the weaker attack is ignored");
            h.assertValueEqual(count(player, zombie), 4, "All three hits counted before the cooldown check");
            player.hurt(source, 10F);   // 14 - 13
            h.assertValueEqual(health - player.getHealth(), 2F, "Only the remaining difference applies");
        } finally { level.setDayTime(previousDay); zombie.discard(); }
        h.succeed();
    }

    @GameTest(template="gear_empty",batch="ite_config")
    public static void playerStepsShareOneSuccessfulHitCounterWithConqueror(GameTestHelper h) {
        var victim=h.spawn(EntityType.COW,new BlockPos(2,2,2));victim.setNoAi(true);victim.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        try(ConfigRestore config=new ConfigRestore();Session session=new Session(h)) {
            config.set("stepped_player_damage_progress",2D);config.set("stepped_player_damage_increase_per_lvl",.1D);
            config.set("conqueror_damage_boost_per_lvl",1D);session.player.experienceLevel=10;
            session.player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.IRON_PICKAXE));
            DamageSource source=session.player.damageSources().playerAttack(session.player);
            float first=hit(victim,source,5),second=hit(victim,source,5),third=hit(victim,source,5);
            h.assertTrue(Math.abs(second-first-1F)<.001F&&Math.abs(third-first-2F)<.001F,"A tool without Conqueror gains level-based stepped damage up to its configured cap");
            String key="modern_ite:conqueror_"+session.player.getUUID();h.assertTrue(victim.getPersistentData().getInt(key)==3,"Each successful tool hit increments the shared history once");
            config.set("stepped_player_damage_progress",0D);var sword=new ItemStack(Items.IRON_SWORD);
            var conqueror=h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                    .getHolderOrThrow(net.minecraft.resources.ResourceKey.create(Registries.ENCHANTMENT,ExtremeEnchantments.key("conqueror")));
            sword.enchant(conqueror,2);session.player.setItemInHand(InteractionHand.MAIN_HAND,sword);
            h.assertTrue(Math.abs(hit(victim,source,5)-first-6F)<.001F&&victim.getPersistentData().getInt(key)==4,"Zero base-step cap leaves Conqueror active and does not double-count hits");
            victim.setInvulnerable(true);victim.invulnerableTime=0;victim.hurt(source,5);victim.setInvulnerable(false);
            h.assertTrue(victim.getPersistentData().getInt(key)==4,"A rejected attack cannot build Conqueror or base-step history");
        }finally{victim.discard();}h.succeed();
    }

    @GameTest(template="gear_empty",batch="ite_config")
    public static void aRealFishingCatchSpawnsTheConfiguredExperience(GameTestHelper h) {
        try(ConfigRestore config=new ConfigRestore();Session session=new Session(h)) {
            config.set("fishing_xp",37);var rod=new ItemStack(Items.FISHING_ROD);session.player.setItemInHand(InteractionHand.MAIN_HAND,rod);
            var hook=new FishingHook(session.player,h.getLevel(),0,0);hook.setPos(session.player.position().add(1,0,0));h.getLevel().addFreshEntity(hook);
            try(var joined=new JoinedEntities<>(h.getLevel(),net.minecraft.world.entity.ExperienceOrb.class)) {
                var nibble=FishingHook.class.getDeclaredField("nibble");nibble.setAccessible(true);nibble.setInt(hook,20);
                h.assertTrue(hook.retrieve(rod)>0,"The actual native retrieve transaction catches loot");
                var experience=joined.live();
                h.assertValueEqual(experience.size(),1,"The one real catch inserts exactly one new XP orb");
                h.assertTrue(experience.stream().allMatch(orb->orb.getValue()==37),"The spawned catch XP orb carries the configured amount");
                h.assertValueEqual(experience.stream().mapToInt(net.minecraft.world.entity.ExperienceOrb::getValue).sum(),37,
                        "The complete catch transaction creates exactly37 total XP without deletion or duplication");
            }catch(ReflectiveOperationException error){throw new IllegalStateException(error);}finally{hook.discard();}
        }h.succeed();
    }

    @GameTest(template="gear_empty",batch="ite_config")
    public static void pvpDisarmOnlyCommitsAfterAllowedUnblockedDamage(GameTestHelper h) {
        boolean pvp=h.getLevel().getServer().isPvpAllowed();
        try(ConfigRestore config=new ConfigRestore();Session attacker=new Session(h);Session target=new Session(h)) {
            h.getLevel().getServer().setPvpAllowed(true);config.set("player_disarm_player",true);
            var sword=new ItemStack(Items.IRON_SWORD);sword.enchant(h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(R196Enchantments.key("disarming")),5);
            attacker.player.setItemInHand(InteractionHand.MAIN_HAND,sword);target.player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.DIAMOND));
            target.player.setInvulnerable(true);melee(attacker.player,target.player);
            h.assertTrue(!target.player.getMainHandItem().isEmpty(),"Rejected native damage cannot disarm a player");target.player.setInvulnerable(false);
            config.set("player_disarm_player",false);melee(attacker.player,target.player);
            h.assertTrue(!target.player.getMainHandItem().isEmpty(),"The configuration switch disables the PvP branch");
            config.set("player_disarm_player",true);target.player.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.SHIELD));target.player.startUsingItem(InteractionHand.OFF_HAND);
            melee(attacker.player,target.player);h.assertTrue(!target.player.getMainHandItem().isEmpty(),"An actively guarding player keeps the held item");target.player.stopUsingItem();
            h.getLevel().getServer().setPvpAllowed(false);melee(attacker.player,target.player);
            h.assertTrue(!target.player.getMainHandItem().isEmpty(),"The native server PvP switch remains authoritative");h.getLevel().getServer().setPvpAllowed(true);
            var scoreboard=h.getLevel().getScoreboard();var team=scoreboard.addPlayerTeam("ite-"+UUID.randomUUID().toString().substring(0,8));
            try {
                team.setAllowFriendlyFire(false);scoreboard.addPlayerToTeam(attacker.player.getScoreboardName(),team);scoreboard.addPlayerToTeam(target.player.getScoreboardName(),team);
                melee(attacker.player,target.player);h.assertTrue(!target.player.getMainHandItem().isEmpty(),"A team that forbids friendly fire also forbids disarming");
            }finally{scoreboard.removePlayerTeam(team);}
            for(var mode:java.util.List.of(GameType.CREATIVE,GameType.SPECTATOR)) {
                target.player.setGameMode(mode);melee(attacker.player,target.player);
                h.assertTrue(!target.player.getMainHandItem().isEmpty(),"Creative and spectator targets retain their item");
            }
            target.player.setGameMode(GameType.SURVIVAL);attacker.player.setGameMode(GameType.CREATIVE);melee(attacker.player,target.player);
            h.assertTrue(!target.player.getMainHandItem().isEmpty(),"Creative attacks do not enter the survival disarm branch");attacker.player.setGameMode(GameType.SURVIVAL);
            try(var joined=new JoinedEntities<>(h.getLevel(),ItemEntity.class)) {
                melee(attacker.player,target.player);
                h.assertTrue(target.player.getMainHandItem().isEmpty(),"A successful unblocked hit with Disarming V performs the real item transfer");
                var drops=joined.live().stream().filter(drop->drop.getItem().is(Items.DIAMOND)).toList();
                h.assertValueEqual(drops.size(),1,"The disarmed diamond is inserted into the real world exactly once");
                h.assertValueEqual(drops.stream().mapToInt(drop->drop.getItem().getCount()).sum(),1,
                        "The item transfer preserves exactly one diamond without deletion or duplication");
            }
        }finally{h.getLevel().getServer().setPvpAllowed(pvp);}h.succeed();
    }

    private static void melee(ServerPlayer attacker,ServerPlayer target) {
        target.invulnerableTime=0;DamageSource source=attacker.damageSources().playerAttack(attacker);
        SourceEnchantmentCombat.melee(attacker,target,source,2F,()->target.hurt(source,2F));
    }

    @GameTest(template="gear_empty",batch="ite_config")
    public static void conquerorRetainsItsExistingPlayerTargetCombo(GameTestHelper h) {
        boolean previousPvp=h.getLevel().getServer().isPvpAllowed();
        try(ConfigRestore config=new ConfigRestore();Session attacker=new Session(h);Session target=new Session(h)) {
            h.getLevel().getServer().setPvpAllowed(true);config.set("conqueror_damage_boost_per_lvl",1D);
            var sword=new ItemStack(Items.IRON_SWORD);sword.enchant(h.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                    .getHolderOrThrow(net.minecraft.resources.ResourceKey.create(Registries.ENCHANTMENT,ExtremeEnchantments.key("conqueror"))),2);
            attacker.player.setItemInHand(InteractionHand.MAIN_HAND,sword);DamageSource source=attacker.player.damageSources().playerAttack(attacker.player);
            float first=hit(target.player,source,3),second=hit(target.player,source,3);
            h.assertTrue(first>0&&Math.abs(second-first-2F)<.001F,"Conqueror keeps its former PvP combo bonus while unenchanted player steps remain Mob-only");
            h.assertTrue(target.player.getPersistentData().getInt("modern_ite:conqueror_"+attacker.player.getUUID())==2,"A PvP Conqueror hit records only one history step");
        }finally{h.getLevel().getServer().setPvpAllowed(previousPvp);}h.succeed();
    }

    @GameTest(template="gear_empty",batch="ite_config")
    public static void bothFatigueStagesAndNetherTimerPersistAndHonorTheirSwitches(GameTestHelper h) {
        try(ConfigRestore config=new ConfigRestore();Session session=new Session(h);Session replacement=new Session(h)) {
            config.set("underworld_debuff",true);config.set("underworld_debuff_period1",2);config.set("underworld_debuff_period2",4);
            config.set("nether_debuff",true);config.set("nether_debuff_time",3);session.player.tickCount=100;
            ExtremeLifeEvents.advanceUnderworldFatigue(session.player,true);
            h.assertTrue(!session.player.hasEffect(MobEffects.MOVEMENT_SLOWDOWN),"The first-stage threshold does not trigger early");
            ExtremeLifeEvents.advanceUnderworldFatigue(session.player,true);
            h.assertTrue(session.player.getEffect(MobEffects.MOVEMENT_SLOWDOWN).getAmplifier()==0,"The first stage applies actual Slowness I");
            ExtremeLifeEvents.advanceUnderworldFatigue(session.player,true);ExtremeLifeEvents.advanceUnderworldFatigue(session.player,true);
            h.assertTrue(session.player.getEffect(MobEffects.MOVEMENT_SLOWDOWN).getAmplifier()==1,"The second stage upgrades the same timer to Slowness II");
            for(int i=0;i<2;i++)SourceSurvivalEvents.advanceNetherFatigue(session.player,true);
            h.assertTrue(!session.player.hasEffect(MobEffects.DIG_SLOWDOWN),"Nether fatigue waits for its configured residence time");
            SourceSurvivalEvents.advanceNetherFatigue(session.player,true);
            h.assertTrue(session.player.getEffect(MobEffects.DIG_SLOWDOWN).getAmplifier()==1,"The real Nether counter now reaches Mining Fatigue II");
            SourceSurvivalEvents.advanceNetherFatigue(session.player,false);
            h.assertTrue(SourceSurvivalEvents.state(session.player).getInt("nether_fatigue")==2,"Leaving the Nether drains one timer tick");
            var clone=new PlayerEvent.Clone(replacement.player,session.player,true);SourceSurvivalEvents.clone(clone);ExtremeLifeEvents.clone(clone);
            h.assertTrue(SourceSurvivalEvents.state(replacement.player).getInt("nether_fatigue")==2
                    &&replacement.player.getPersistentData().getCompound(ExtremeLifeEvents.PENALTY).getInt("elapsed")==4,"Actual player clone handlers preserve both counters");
            var penalty=session.player.getPersistentData().getCompound(ExtremeLifeEvents.PENALTY);penalty.putInt("recovery",23999);session.player.getPersistentData().put(ExtremeLifeEvents.PENALTY,penalty);
            NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(session.player));
            h.assertTrue(!session.player.getPersistentData().getCompound(ExtremeLifeEvents.PENALTY).getBoolean("active"),"The existing player tick still completes recovery after one day outside the underworld");
            config.set("underworld_debuff",false);config.set("nether_debuff",false);
            ExtremeLifeEvents.advanceUnderworldFatigue(replacement.player,true);SourceSurvivalEvents.advanceNetherFatigue(replacement.player,true);
            h.assertTrue(!replacement.player.getPersistentData().contains(ExtremeLifeEvents.PENALTY)
                    &&!SourceSurvivalEvents.state(replacement.player).contains("nether_fatigue"),"Disabling either mechanism clears its own persistent timer");
        }h.succeed();
    }

    @GameTest(template = "gear_empty", batch = "ite_config")
    public static void underworldCooldownHudTracksServerRecovery(GameTestHelper h) {
        try (var config = new ConfigRestore(); var session = new Session(h)) {
            config.set("underworld_debuff", true);
            config.set("underworld_debuff_period1", 2);
            var player = session.player;
            var overworld = player.serverLevel();
            var underworld = player.server.getLevel(MiteWorldDimensions.UNDERWORLD);
            h.assertTrue(underworld != null, "The real Underworld dimension must be loaded");

            List<Integer> countdown = new ArrayList<>();
            var originalListener = player.connection;
            var cookie = CommonListenerCookie.createInitial(player.getGameProfile(), false);
            player.connection = new ServerGamePacketListenerImpl(player.server, originalListener.getConnection(), player, cookie) {
                @Override
                public void send(Packet<?> packet, PacketSendListener listener) {
                    if (packet instanceof ClientboundCustomPayloadPacket custom
                            && custom.payload() instanceof UnderworldCooldownPayload cooldown) {
                        countdown.add(cooldown.secondsRemaining());
                    }
                    originalListener.send(packet, listener);
                }
            };
            try {
                var tick = new PlayerTickEvent.Post(player);
                player.setServerLevel(underworld);
                NeoForge.EVENT_BUS.post(tick);
                player.setServerLevel(overworld);
                NeoForge.EVENT_BUS.post(tick);
                h.assertTrue(countdown.isEmpty(), "Leaving before the fatigue threshold does not show a cooldown");

                player.setServerLevel(underworld);
                NeoForge.EVENT_BUS.post(tick);
                h.assertTrue(countdown.isEmpty(), "Passing the threshold inside the Underworld does not start recovery");
                player.setServerLevel(overworld);
                NeoForge.EVENT_BUS.post(tick);
                NeoForge.EVENT_BUS.post(tick);
                h.assertTrue(countdown.equals(List.of(1200)), "Recovery begins at 20:00 and publishes each whole second once");

                player.getPersistentData().getCompound(ExtremeLifeEvents.PENALTY).putInt("recovery", 2920);
                NeoForge.EVENT_BUS.post(tick);
                h.assertTrue(countdown.getLast() == 1054, "The HUD receives 17:34 from the persisted recovery ticks");
                player.setServerLevel(underworld);
                NeoForge.EVENT_BUS.post(tick);
                h.assertTrue(countdown.getLast() == 0, "Reentering the Underworld hides the recovery countdown");
                player.setServerLevel(overworld);
                NeoForge.EVENT_BUS.post(tick);
                h.assertTrue(countdown.getLast() == 1200, "Leaving again restarts recovery at 20:00");

                config.set("underworld_debuff", false);
                NeoForge.EVENT_BUS.post(tick);
                h.assertTrue(countdown.getLast() == 0, "Disabling Underworld fatigue clears a visible cooldown");
                config.set("underworld_debuff", true);
                var savedPenalty = new CompoundTag();
                savedPenalty.putBoolean("active", true);
                savedPenalty.putInt("elapsed", 2);
                savedPenalty.putInt("recovery", 23_998);
                savedPenalty.putInt("version", 1);
                player.getPersistentData().put(ExtremeLifeEvents.PENALTY, savedPenalty);
                NeoForge.EVENT_BUS.post(tick);
                NeoForge.EVENT_BUS.post(tick);
                h.assertTrue(countdown.equals(List.of(1200, 1054, 0, 1200, 0, 1, 0)),
                        "Existing saves display the last second and clear at the exact completion tick");
            } finally {
                player.connection = originalListener;
                player.setServerLevel(overworld);
            }
        }
        h.succeed();
    }

    private static float unsteppedHit(ServerPlayer player, DamageSource source, float amount) {
        try (var config = new ConfigRestore()) {
            config.set("stepped_mob_damage_progress_max", 0D);
            return hit(player, source, amount);
        }
    }

    private static int count(ServerPlayer player, Mob mob) {
        return player.getPersistentData().getCompound("modern_ite:stepped_mobs_v1").getInt(mob.getStringUUID());
    }

    private static void equipIron(ServerPlayer player) {
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
        player.doTick();
        player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
    }

    private static float meleeHit(Mob attacker, ServerPlayer player) {
        attacker.moveTo(player.position().add(1, 0, 0));
        player.setHealth(player.getMaxHealth());
        player.invulnerableTime = 0;
        float before = player.getHealth();
        attacker.doHurtTarget(player);
        return before - player.getHealth();
    }

    private static float hit(LivingEntity target,DamageSource source,float amount) {
        target.setHealth(1000);target.invulnerableTime=0;target.hurt(source,amount);return 1000-target.getHealth();
    }
    /** Native joins are synchronous even when the random test-grid entity section is not query-visible yet. */
    private static final class JoinedEntities<T extends net.minecraft.world.entity.Entity> implements AutoCloseable {
        private final java.util.List<T> entities=new java.util.ArrayList<>();
        private final java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> listener;
        JoinedEntities(net.minecraft.server.level.ServerLevel level,Class<T> type) {
            listener=event->{if(!event.isCanceled()&&event.getLevel()==level&&type.isInstance(event.getEntity()))entities.add(type.cast(event.getEntity()));};
            NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,net.neoforged.neoforge.event.entity.EntityJoinLevelEvent.class,listener);
        }
        java.util.List<T> live() {return entities.stream().filter(entity->entity.isAddedToLevel()&&!entity.isRemoved()).toList();}
        @Override public void close() {NeoForge.EVENT_BUS.unregister(listener);entities.forEach(net.minecraft.world.entity.Entity::discard);}
    }
    private static final class ConfigRestore implements AutoCloseable {
        private final Map<String,Object> previous=new LinkedHashMap<>();
        void set(String key,Object value){previous.computeIfAbsent(key,ignored->IteConfig.setting(key).get());IteConfig.setting(key).set(value);IteConfig.refresh();}
        @Override public void close(){previous.forEach((key,value)->IteConfig.setting(key).set(value));IteConfig.refresh();}
    }
    private static final class Session implements AutoCloseable {
        final ServerPlayer player;final EmbeddedChannel channel;
        Session(GameTestHelper h) {
            UUID id=UUID.randomUUID();var cookie=CommonListenerCookie.createInitial(new GameProfile(id,"mechanic-"+id.toString().substring(0,6)),false);
            player=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),cookie.gameProfile(),cookie.clientInformation());
            var connection=new Connection(PacketFlow.SERVERBOUND);channel=new EmbeddedChannel(connection);
            net.neoforged.neoforge.network.registration.NetworkRegistry.configureMockConnection(connection);
            player.server.getPlayerList().placeNewPlayer(connection,player,cookie);player.setGameMode(GameType.SURVIVAL);
            player.moveTo(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,3,3))));player.setNoGravity(true);player.setOnGround(true);
            player.getInventory().clearContent();player.removeAllEffects();
            for(int tick=0;tick<61;tick++)player.tick();player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);player.setHealth(1000);player.invulnerableTime=0;
        }
        List<Integer> levelEvents(BlockPos pos) {
            channel.runPendingTasks();
            channel.flushOutbound();
            var events = new ArrayList<Integer>();
            Object packet;
            while ((packet = channel.readOutbound()) != null) {
                if (packet instanceof ClientboundLevelEventPacket sound && sound.getPos().equals(pos))
                    events.add(sound.getType());
            }
            return events;
        }
        @Override public void close(){player.getInventory().clearContent();player.server.getPlayerList().remove(player);channel.finishAndReleaseAll();}
    }
}
