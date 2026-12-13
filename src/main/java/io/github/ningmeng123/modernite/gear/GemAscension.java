package io.github.ningmeng123.modernite.gear;

import com.mojang.serialization.Codec;
import io.github.ningmeng123.modernite.ModernIte;
import io.github.ningmeng123.modernite.client.gear.GemAscensionClient;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** A permanent cosmetic unlock. Only the live transition plays the cinematic. @author NingMeng123 */
public final class GemAscension {
    public static final String KEY = "key.modern_ite.ascend_gems";
    private static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ModernIte.MOD_ID);
    // Absent until the first full set, false after the hint, true once ascended.
    private static final Supplier<AttachmentType<Boolean>> ASCENDED = TYPES.register("gem_ascension",
            () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL).copyOnDeath()
                    .sync(ByteBufCodecs.BOOL).build());

    private GemAscension() {}

    static void register(IEventBus bus) {
        TYPES.register(bus);
        bus.addListener(GemAscension::payloads);
    }

    private static void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToServer(Request.TYPE, StreamCodec.unit(new Request()), (payload, context) -> {
                    if (context.player() instanceof ServerPlayer player) ascend(player);
                })
                .playToClient(Reveal.TYPE, StreamCodec.composite(ByteBufCodecs.VAR_INT, Reveal::playerId, Reveal::new),
                        (payload, context) -> GemAscensionClient.reveal(payload.playerId()));
    }

    public record Request() implements CustomPacketPayload {
        public static final Type<Request> TYPE = new Type<>(ExtremeGear.id("ascend_gems"));
        @Override public Type<Request> type() { return TYPE; }
    }

    private record Reveal(int playerId) implements CustomPacketPayload {
        private static final Type<Reveal> TYPE = new Type<>(ExtremeGear.id("gem_reveal"));
        @Override public Type<Reveal> type() { return TYPE; }
    }

    public static boolean unlocked(Player player) {
        return Boolean.TRUE.equals(player.getExistingDataOrNull(ASCENDED));
    }

    static void hint(ServerPlayer player) {
        if (player.hasData(ASCENDED) || player.connection == null || player.isSpectator()
                || !player.isAlive() || !EquippedGems.full(player)) return;
        player.setData(ASCENDED, false);
        player.sendSystemMessage(Component.translatable("message.modern_ite.gem_ascension",
                EquippedGems.FULL_SET, Component.keybind(KEY).withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD))
                .withStyle(ChatFormatting.GOLD));
    }

    private static void ascend(ServerPlayer player) {
        if (!Boolean.FALSE.equals(player.getExistingDataOrNull(ASCENDED)) || !player.isAlive()
                || player.isSleeping() || player.isSpectator() || !EquippedGems.full(player)) return;
        player.setData(ASCENDED, true);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new Reveal(player.getId()));
    }
}
