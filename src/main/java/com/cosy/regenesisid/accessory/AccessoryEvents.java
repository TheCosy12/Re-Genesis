package com.cosy.regenesisid.accessory;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.items.ItemStackHandler;

@EventBusSubscriber(modid = Reference.MODID)
public class AccessoryEvents {

    // Pozycja pierwszego slotu względem lewego górnego rogu okna ekwipunku
    public static final int SLOT_X = -23;
    public static final int SLOT_Y = 12;
    public static final int SLOT_SPACING = 18;

    // Tyle slotów ma zwykły ekwipunek gracza (wynik craftingu 1 + siatka 4 + zbroja 4 + 27 + 9 + druga ręka 1)
    private static final int VANILLA_SLOT_COUNT = 46;

    // 1) Każdy gracz dostaje swoje 4 sloty akcesoriów
    @SubscribeEvent
    public static void onAttach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityPlayer) {
            event.addCapability(new ResourceLocation(Reference.MODID, "accessories"), new AccessoriesProvider());
        }
    }

    // 2) Po śmierci przenosimy akcesoria do nowego ciała gracza.
    //    Jeśli wypadły (patrz onPlayerDrops), sloty są już puste, więc nic się nie skopiuje.
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        IAccessories oldAcc = event.getOriginal().getCapability(AccessoryCapability.ACCESSORIES, null);
        IAccessories newAcc = event.getEntityPlayer().getCapability(AccessoryCapability.ACCESSORIES, null);
        if (oldAcc != null && newAcc != null) {
            newAcc.getHandler().deserializeNBT(oldAcc.getHandler().serializeNBT());
        }
    }

    // 3) Po śmierci akcesoria wypadają na ziemię (chyba że włączone jest keepInventory)
    @SubscribeEvent
    public static void onPlayerDrops(PlayerDropsEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player.world.isRemote || player.world.getGameRules().getBoolean("keepInventory")) {
            return;
        }
        IAccessories acc = player.getCapability(AccessoryCapability.ACCESSORIES, null);
        if (acc == null) {
            return;
        }
        ItemStackHandler handler = acc.getHandler();
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack stack = handler.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            EntityItem item = new EntityItem(player.world, player.posX, player.posY + 0.5D, player.posZ, stack.copy());
            item.setDefaultPickupDelay();
            event.getDrops().add(item);
            handler.setStackInSlot(i, ItemStack.EMPTY);
        }
    }

    // 4) Dokładamy nasze sloty do ekwipunku gracza (po stronie serwera i klienta)
    @SubscribeEvent
    public static void onJoin(EntityJoinWorldEvent event) {
        if (!(event.getEntity() instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) event.getEntity();
        Container container = player.inventoryContainer;

        // Jeśli sloty są już dodane (np. zmiana wymiaru), nie dodajemy drugi raz
        if (container.inventorySlots.size() != VANILLA_SLOT_COUNT) {
            return;
        }
        IAccessories acc = player.getCapability(AccessoryCapability.ACCESSORIES, null);
        if (acc == null) {
            return;
        }

        AccessoryType[] types = AccessoryType.values();
        for (int i = 0; i < types.length; i++) {
            Slot slot = new SlotAccessory(acc.getHandler(), i, SLOT_X, SLOT_Y + i * SLOT_SPACING, types[i]);
            slot.setBackgroundName(types[i].getIconLocation().toString());
            slot.slotNumber = container.inventorySlots.size();
            container.inventorySlots.add(slot);
            container.inventoryItemStacks.add(ItemStack.EMPTY);
        }
    }
}
