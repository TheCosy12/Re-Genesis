package com.cosy.regenesisid.client;

import com.cosy.regenesisid.accessory.AccessoryEvents;
import com.cosy.regenesisid.accessory.AccessoryType;
import com.cosy.regenesisid.util.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@EventBusSubscriber(modid = Reference.MODID, value = Side.CLIENT)
public class AccessoryClientHandler {

    private static final ResourceLocation SLOT_FRAME =
            new ResourceLocation(Reference.MODID, "textures/gui/accessory_slot.png");

    // Rejestrujemy ikony pustych slotów, żeby gra je załadowała
    @SubscribeEvent
    public static void onTextureStitch(TextureStitchEvent.Pre event) {
        for (AccessoryType type : AccessoryType.values()) {
            event.getMap().registerSprite(type.getIconLocation());
        }
    }

    // Rysujemy panel i ramki slotów po lewej stronie ekwipunku
    @SubscribeEvent
    public static void onBackgroundDrawn(GuiScreenEvent.BackgroundDrawnEvent event) {
        if (!(event.getGui() instanceof GuiInventory)) {
            return;
        }
        GuiInventory gui = (GuiInventory) event.getGui();
        int count = AccessoryType.values().length;
        int spacing = AccessoryEvents.SLOT_SPACING;

        int frameX = gui.getGuiLeft() + AccessoryEvents.SLOT_X - 1;
        int frameY = gui.getGuiTop() + AccessoryEvents.SLOT_Y - 1;

        drawPanel(frameX - 5, frameY - 5, 18 + 10, spacing * count + 10);

        Minecraft.getMinecraft().getTextureManager().bindTexture(SLOT_FRAME);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        for (int i = 0; i < count; i++) {
            Gui.drawModalRectWithCustomSizedTexture(frameX, frameY + i * spacing, 0.0F, 0.0F, 18, 18, 18.0F, 18.0F);
        }
    }

    // Panel w stylu okna ekwipunku (czarny obrys, jasna i ciemna krawędź, szare wypełnienie)
    private static void drawPanel(int x, int y, int w, int h) {
        Gui.drawRect(x, y, x + w, y + h, 0xFF000000);
        Gui.drawRect(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFFFFFFF);
        Gui.drawRect(x + 2, y + 2, x + w - 1, y + h - 1, 0xFF555555);
        Gui.drawRect(x + 2, y + 2, x + w - 2, y + h - 2, 0xFFC6C6C6);
    }
}
