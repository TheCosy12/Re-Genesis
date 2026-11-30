package com.cosy.regenesisid.client.gui;

import com.cosy.regenesisid.inventory.ContainerFastFurnace;
import com.cosy.regenesisid.tileentity.TileEntityBlastFurnace;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

public class GuiBlastFurnace extends GuiContainer {
    // Używa tekstury waniliowego pieca; możesz podmienić na własną w regenesis:textures/gui/...
    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/gui/container/furnace.png");
    private final TileEntityBlastFurnace te;

    public GuiBlastFurnace(InventoryPlayer playerInv, TileEntityBlastFurnace te) {
        super(new ContainerFastFurnace(playerInv, te));
        this.te = te;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRenderer.drawString("Fast Furnace", 8, 6, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(TEXTURE);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

        if (te.burnTime > 0 && te.currentBurnTime > 0) {
            int k = te.burnTime * 13 / te.currentBurnTime;
            drawTexturedModalRect(guiLeft + 56, guiTop + 36 + 12 - k, 176, 12 - k, 14, k + 1);
        }
        int l = te.cookTime * 24 / te.totalCookTime;
        drawTexturedModalRect(guiLeft + 79, guiTop + 34, 176, 14, l + 1, 16);
    }
}