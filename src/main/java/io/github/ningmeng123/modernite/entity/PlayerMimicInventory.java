package io.github.ningmeng123.modernite.entity;

import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

/** The real death drops are escrowed separately from the mimic's disposable display equipment. @author NingMeng123 */
final class PlayerMimicInventory {
    private static final String CONTENTS="modern_ite:player_death_inventory";
    private static final Map<ServerPlayer, Map<ItemStack, EquipmentSlot>> DYING_EQUIPMENT = new WeakHashMap<>();
    private PlayerMimicInventory(){}

    static void rememberEquipment(ServerPlayer player) {
        // Inventory.dropAll passes the original stack to the item entity, then empties its slot.
        Map<ItemStack, EquipmentSlot> slots = new IdentityHashMap<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty()) slots.put(stack, slot);
        }
        DYING_EQUIPMENT.put(player, slots);
    }

    static Map<ItemStack, EquipmentSlot> takeEquipment(ServerPlayer player) {
        var slots = DYING_EQUIPMENT.remove(player);
        return slots == null ? Map.of() : slots;
    }

    static void capture(Mob mimic,Collection<ItemEntity> drops,Map<ItemStack,EquipmentSlot> equipment){
        ListTag contents=new ListTag();
        for(ItemEntity entity:drops){
            ItemStack stack=entity.getItem();if(stack.isEmpty())continue;
            contents.add(stack.save(mimic.registryAccess()).copy());
            EquipmentSlot slot=equipment.get(stack);
            if(slot!=null)mimic.setItemSlot(slot,stack.copy());
        }
        mimic.getPersistentData().put(CONTENTS,contents);
        for(EquipmentSlot slot:EquipmentSlot.values())mimic.setDropChance(slot,0);
    }

    /** Announce only a completed transfer, keeping its recovery location in the player's chat. */
    static void notifyOwner(Mob mimic,ServerPlayer player){
        if(player.connection==null||mimic.getPersistentData().getList(CONTENTS,Tag.TAG_COMPOUND).isEmpty())return;
        var pos=mimic.blockPosition();
        player.sendSystemMessage(Component.translatable("message.modern_ite.player_mimic_inventory",
                pos.getX(),pos.getY(),pos.getZ()));
    }

    static void release(Mob mimic,Collection<ItemEntity> drops){
        ListTag contents=mimic.getPersistentData().getList(CONTENTS,Tag.TAG_COMPOUND);
        for(int i=0;i<contents.size();i++){
            ItemStack stack=ItemStack.parseOptional(mimic.registryAccess(),contents.getCompound(i));
            if(!stack.isEmpty())drops.add(new ItemEntity(mimic.level(),mimic.getX(),mimic.getY(),mimic.getZ(),stack));
        }
        // LivingDropsEvent is raised even with doMobLoot=false. Consume once to prevent duplicate callbacks.
        mimic.getPersistentData().remove(CONTENTS);
    }
}
