package com.cosy.regenesisid.soul;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/**
 * Rysuje Kryształ Odkupienia. Kryształ stoi w miejscu, ale płynnie pulsuje:
 * ciemna tekstura jest stale widoczna, a jasna nakłada się na nią z przezroczystością zmieniającą się w czasie.
 */
public class TESRCrystal extends TileEntitySpecialRenderer<TileEntityCrystal> {

    private static final ResourceLocation DARK =
            new ResourceLocation(Reference.MODID, "textures/entity/crystal_of_redemption_dark.png");
    private static final ResourceLocation LIGHT =
            new ResourceLocation(Reference.MODID, "textures/entity/crystal_of_redemption_light.png");

    // ---- USTAWIENIE ----
    private static final double PULSE_PERIOD_TICKS = 80.0D; // pełny cykl ciemny -> jasny -> ciemny trwa 4 sekundy

    @Override
    public void render(TileEntityCrystal te, double x, double y, double z, float partialTicks,
                       int destroyStage, float alpha) {
        World world = te.getWorld();
        if (world == null) {
            return;
        }
        double time = world.getTotalWorldTime() + partialTicks;
        float pulse = (float) (0.5D + 0.5D * Math.sin(time * 2.0D * Math.PI / PULSE_PERIOD_TICKS)); // 0..1

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.disableCull();

        // Kryształ świeci, więc ignorujemy ciemność jaskini (zachowujemy zwykłe cieniowanie ścian)
        float lastX = OpenGlHelper.lastBrightnessX;
        float lastY = OpenGlHelper.lastBrightnessY;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

        // 1) ciemna tekstura
        bindTexture(DARK);
        CrystalModel.render();

        // 2) jasna tekstura, nałożona z przezroczystością równą pulsowi (płynne przejście kolorów)
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO);
        GlStateManager.depthMask(false);
        GlStateManager.color(1.0F, 1.0F, 1.0F, pulse);
        bindTexture(LIGHT);
        CrystalModel.render();

        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lastX, lastY);
        GlStateManager.enableCull();
        GlStateManager.popMatrix();
    }
}
