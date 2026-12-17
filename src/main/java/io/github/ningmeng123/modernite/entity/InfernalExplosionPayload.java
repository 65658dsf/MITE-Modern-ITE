package io.github.ningmeng123.modernite.entity;

import io.github.ningmeng123.modernite.ModernIte;
import io.github.ningmeng123.modernite.client.InfernalDeathView;
import io.github.ningmeng123.modernite.client.InfernalExplosionEffects;
import io.github.ningmeng123.modernite.client.InfernalImpact;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Each observer gets either the local eruption or just the distant flash. @author NingMeng123 */
@EventBusSubscriber(modid = ModernIte.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public record InfernalExplosionPayload(ResourceLocation dimension, double x, double y, double z,
                                      float radius, long seed) implements CustomPacketPayload {
    private static final double CLOUD_RANGE = 256;
    private static final double FLASH_RANGE = 1000;
    public static final Type<InfernalExplosionPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(ModernIte.MOD_ID, "infernal_explosion"));
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, ModernIte.MOD_ID);
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> CLOUD = PARTICLES.register(
            "infernal_cloud", () -> new SimpleParticleType(true));
    public static final StreamCodec<RegistryFriendlyByteBuf, InfernalExplosionPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override public InfernalExplosionPayload decode(RegistryFriendlyByteBuf buffer) {
            return new InfernalExplosionPayload(buffer.readResourceLocation(), buffer.readDouble(), buffer.readDouble(),
                    buffer.readDouble(), buffer.readFloat(), buffer.readLong());
        }
        @Override public void encode(RegistryFriendlyByteBuf buffer, InfernalExplosionPayload value) {
            buffer.writeResourceLocation(value.dimension());
            buffer.writeDouble(value.x()); buffer.writeDouble(value.y()); buffer.writeDouble(value.z());
            buffer.writeFloat(value.radius()); buffer.writeLong(value.seed());
        }
    };

    public static void register(IEventBus bus) { PARTICLES.register(bus); }
    @Override public Type<InfernalExplosionPayload> type() { return TYPE; }

    @SubscribeEvent public static void registerPayload(RegisterPayloadHandlersEvent event) {
        // NeoForge dispatches these on the main thread in order, including before the vanilla kill packet.
        var registrar = event.registrar("1");
        registrar.playToClient(TYPE, STREAM_CODEC, (payload, context) -> {
            if (Double.isFinite(payload.x()) && Double.isFinite(payload.y()) && Double.isFinite(payload.z())
                    && Float.isFinite(payload.radius()) && payload.radius() > 0 && payload.radius() <= 40)
                InfernalExplosionEffects.start(payload);
        });
        registrar.optional()
                .playToClient(DistantFlash.TYPE, StreamCodec.composite(ResourceLocation.STREAM_CODEC,
                        DistantFlash::dimension, DistantFlash::new), (flash, context) -> InfernalImpact.flash(flash.dimension))
                .playToClient(Fatal.TYPE, StreamCodec.composite(ByteBufCodecs.VAR_LONG, Fatal::seed, Fatal::new),
                        (fatal, context) -> InfernalDeathView.prepare(fatal.seed));
    }

    private record DistantFlash(ResourceLocation dimension) implements CustomPacketPayload {
        static final Type<DistantFlash> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ModernIte.MOD_ID, "infernal_flash"));
        @Override public Type<DistantFlash> type() { return TYPE; }
    }

    private record Fatal(long seed) implements CustomPacketPayload {
        static final Type<Fatal> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ModernIte.MOD_ID, "infernal_fatal"));
        @Override public Type<Fatal> type() { return TYPE; }
    }

    public static void fatal(ServerPlayer player, long seed) {
        if (player.connection != null && player.connection.hasChannel(Fatal.TYPE))
            PacketDistributor.sendToPlayer(player, new Fatal(seed));
    }

    public static void send(ServerLevel level, Vec3 center, float radius, long seed) {
        var payload = new InfernalExplosionPayload(level.dimension().location(), center.x, center.y, center.z, radius, seed);
        var flash = new DistantFlash(payload.dimension);
        for (var player : level.players()) {
            if (player.connection == null) continue;
            double distanceSq = player.distanceToSqr(center);
            if (distanceSq <= CLOUD_RANGE * CLOUD_RANGE && player.connection.hasChannel(TYPE))
                PacketDistributor.sendToPlayer(player, payload);
            else if (distanceSq <= FLASH_RANGE * FLASH_RANGE && player.connection.hasChannel(DistantFlash.TYPE))
                PacketDistributor.sendToPlayer(player, flash);
        }
    }
}
