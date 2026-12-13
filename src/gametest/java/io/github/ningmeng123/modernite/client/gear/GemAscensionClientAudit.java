package io.github.ningmeng123.modernite.client.gear;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.InputConstants;
import io.github.ningmeng123.modernite.ModernIte;
import io.github.ningmeng123.modernite.gear.EquippedGems;
import io.github.ningmeng123.modernite.gear.ExtremeGear;
import io.github.ningmeng123.modernite.gear.GemAscension;
import io.github.ningmeng123.modernite.gear.GemSockets;
import io.github.ningmeng123.modernite.gear.GemType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** Exercise the real chat, X mapping, integrated server, main camera and native player layer. @author NingMeng123 */
@EventBusSubscriber(modid = ModernIte.MOD_ID, value = Dist.CLIENT)
public final class GemAscensionClientAudit {
    private static final int[] FRAMES = {18, 31, 42, 53, 62, 70, 77, 84, 92, 101, 110, 121};
    private static int age, hints, frame, started, restored;
    private static Path folder;
    private static CameraType before;
    private static String message;
    private static IOException failed;
    private static final ArrayDeque<CompletableFuture<Void>> WRITES = new ArrayDeque<>();
    private static Path preview;
    private static int lastFrame = -1;

    private GemAscensionClientAudit() {}

    @SubscribeEvent public static void chat(ClientChatReceivedEvent.System event) {
        if (folder != null && !event.isOverlay() && event.getMessage().getContents() instanceof TranslatableContents text
                && text.getKey().equals("message.modern_ite.gem_ascension")) {
            hints++;
            message = event.getMessage().getString();
        }
    }

    public static boolean tick(Minecraft mc, JsonObject report, Path output) throws IOException {
        if (failed != null) throw failed;
        var player = mc.player;
        if (++age == 1) {
            report.addProperty("scope", "Gem ascension, full-set eligibility, chat, X, camera and movement");
            report.addProperty("render_target_width", mc.getMainRenderTarget().width);
            report.addProperty("render_target_height", mc.getMainRenderTarget().height);
            folder = Files.createDirectories(output);
            if (Boolean.getBoolean("modern_ite.gemAscensionFrames"))
                preview = Files.createTempDirectory(folder.getParent(), "frames-");
            mc.setScreen(null);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            equip(mc, false);
        }
        if (age == 18) {
            report.addProperty("initial_armor", player.getInventory().armor.toString());
            report.addProperty("initial_sockets", ChestGemLayer.visibleSockets(player).size());
            check(ChestGemLayer.visibleSockets(player).size() == 24 && !EquippedGems.full(player), "24 plus offhand");
            PacketDistributor.sendToServer(new GemAscension.Request());
        }
        if (age == 32) {
            check(!GemAscension.unlocked(player) && hints == 0, "24 gems must not unlock the ribbons");
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
            equip(mc, true);
        }
        if (age == 67) {
            before = mc.options.getCameraType();
            report.addProperty("camera_before", before.name());
            report.addProperty("hint", message);
            check(EquippedGems.full(player) && hints == 1 && message.contains("25")
                    && message.toUpperCase(java.util.Locale.ROOT).contains("X"), "Expected one X hint, got " + message);
            KeyMapping.click(InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_X));
        }
        float time = GemAscensionClient.cameraTime(player, 0);
        if (time >= 0 && started == 0) started = age;
        if (age == 85) {
            check(started > 0 && GemAscension.unlocked(player), "Key must activate the synced reveal");
            PacketDistributor.sendToServer(new GemAscension.Request());
        }
        if (started == 0 || time >= 0) {
            check(age < 225, "The camera must return without user input");
            return false;
        }
        if (restored == 0) restored = age;
        int after = age - restored;
        if (after == 12) {
            report.addProperty("camera_ticks", restored - started);
            report.addProperty("frames", frame);
            check(Math.abs(restored - started - GemWeave.DURATION) <= 1 && frame == FRAMES.length, "Cinematic duration");
            report.addProperty("camera_after", mc.options.getCameraType().name());
            check(mc.gameRenderer.getMainCamera().isDetached() != before.isFirstPerson()
                    && mc.options.getCameraType() == before, "The perspective used at keypress must be restored");
            check(ChestGemLayer.visibleSockets(player).size() == 25, "Ascension must preserve the sockets");
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.options.keyUp.setDown(true);
        }
        if (after == 32) mc.options.keyJump.setDown(true);
        if (after == 35) mc.options.keyJump.setDown(false);
        if (after >= 47 && after < 65) player.setYRot(player.getYRot() + 3F);
        if (after == 76) mc.options.keyUp.setDown(false);
        if (after == 109) equip(mc, false);
        if (after == 126) {
            check(GemAscensionClient.weave(player, 0) == null && GemAscension.unlocked(player), "Unequip hides the ribbons");
            equip(mc, true);
        }
        if (after == 135) mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        if (after < 144) return false;
        check(hints == 1 && GemAscensionClient.weave(player, 0) != null && time < 0, "Re-equip without replay");
        if (preview != null) {
            while (!WRITES.isEmpty()) WRITES.removeFirst().join();
            report.addProperty("preview_directory", preview.toString());
            report.addProperty("last_frame", lastFrame);
        }
        report.addProperty("hints", hints);
        report.addProperty("restored_on_reequip", true);
        folder = null;
        return true;
    }

    private static void equip(Minecraft mc, boolean full) {
        var server = mc.getSingleplayerServer();
        var uuid = mc.player.getUUID();
        server.execute(() -> {
            var player = server.getPlayerList().getPlayer(uuid);
            player.setItemSlot(EquipmentSlot.HEAD, armor(Items.IRON_HELMET));
            player.setItemSlot(EquipmentSlot.CHEST, armor(Items.IRON_CHESTPLATE));
            player.setItemSlot(EquipmentSlot.LEGS, armor(Items.IRON_LEGGINGS));
            player.setItemSlot(EquipmentSlot.FEET, armor(Items.IRON_BOOTS));
            ItemStack tool = new ItemStack(Items.IRON_PICKAXE);
            tool.set(ExtremeGear.SOCKETS.get(), GemSockets.EMPTY.with(0, 1));
            player.setItemSlot(EquipmentSlot.OFFHAND, full ? ItemStack.EMPTY : tool);
            player.setItemSlot(EquipmentSlot.MAINHAND, full ? tool : ItemStack.EMPTY);
            player.inventoryMenu.broadcastChanges();
        });
    }

    private static ItemStack armor(Item item) {
        ItemStack stack = new ItemStack(item);
        GemSockets sockets = GemSockets.EMPTY;
        int slot = 0;
        for (GemType type : GemType.values())
            if (ExtremeGear.acceptsGem(stack, type) && slot < 6) sockets = sockets.with(slot++, 6 * type.ordinal() + 1);
        stack.set(ExtremeGear.SOCKETS.get(), sockets);
        return stack;
    }

    @SubscribeEvent public static void capture(RenderFrameEvent.Post event) {
        if (folder == null) return;
        Minecraft mc = Minecraft.getInstance();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float time = GemAscensionClient.cameraTime(mc.player, partial);
        if (preview != null && age >= 35 && (restored == 0 || age - restored < 107)) {
            int index = (int) ((age - 35 + partial) * 1.5F);
            if (index > lastFrame) {
                lastFrame = index;
                if (WRITES.size() >= 6) WRITES.removeFirst().join();
                var shot = Screenshot.takeScreenshot(mc.getMainRenderTarget());
                WRITES.add(CompletableFuture.runAsync(() -> {
                    try (shot) {
                        shot.writeToFile(preview.resolve(index + ".png"));
                    } catch (IOException e) {
                        throw new java.io.UncheckedIOException(e);
                    }
                }));
            }
        }
        String name = null;
        if (frame < FRAMES.length && time >= FRAMES[frame] && mc.gameRenderer.getMainCamera().isDetached())
            name = "weave-" + FRAMES[frame++];
        if (age == 46) name = "hint";
        if (restored > 0 && age - restored == 27) name = "run";
        if (restored > 0 && age - restored == 38) name = "jump";
        if (restored > 0 && age - restored == 58) name = "turn";
        if (restored > 0 && age - restored == 96) name = "rest";
        if (restored > 0 && age - restored == 139) name = "front";
        if (name == null) return;
        try (var image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            image.writeToFile(folder.resolve(name + ".png"));
        } catch (IOException e) {
            failed = e;
        }
    }

    private static void check(boolean ok, String reason) {
        if (!ok) throw new IllegalStateException(reason);
    }
}
