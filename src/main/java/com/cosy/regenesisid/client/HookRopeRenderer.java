package com.cosy.regenesisid.client;

import com.cosy.regenesisid.accessory.AccessoryHelper;
import com.cosy.regenesisid.accessory.HookLogic;
import com.cosy.regenesisid.init.ModItems;
import com.cosy.regenesisid.util.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.opengl.GL11;

/** Rysuje linkę haka od gracza do punktu zaczepienia. */
@EventBusSubscriber(modid = Reference.MODID, value = Side.CLIENT)
public class HookRopeRenderer {

    // ---- USTAWIENIA WYGLĄDU ----
    private static final float LINE_WIDTH = 4.0F;       // grubość linki
    private static final double SEGMENT_LENGTH = 0.25D; // długość jednego "ogniwa" (naprzemienne kolory)
    private static final int[] COLOR_LIGHT = {190, 150, 95};  // jaśniejsze ogniwo (R, G, B)
    private static final int[] COLOR_DARK = {110, 80, 45};    // ciemniejsze ogniwo
    private static final int[] COLOR_HOOK = {255, 170, 40};   // znacznik na końcu linki

    @SubscribeEvent
    public static void onRenderWorldLast(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        Entity view = mc.getRenderViewEntity();
        if (player == null || view == null) {
            return;
        }

        ItemStack hook = AccessoryHelper.find(player, ModItems.HOOK);
        if (HookLogic.getState(hook) == HookLogic.STATE_NONE) {
            return;
        }
        Vec3d end = HookLogic.getHitPoint(hook);
        if (end == null) {
            return;
        }

        float pt = event.getPartialTicks();

        // Pozycja kamery (do przesunięcia układu współrzędnych)
        double camX = view.lastTickPosX + (view.posX - view.lastTickPosX) * pt;
        double camY = view.lastTickPosY + (view.posY - view.lastTickPosY) * pt;
        double camZ = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * pt;

        // Początek linki: przy prawej ręce gracza, trochę przed nim
        double px = player.lastTickPosX + (player.posX - player.lastTickPosX) * pt;
        double py = player.lastTickPosY + (player.posY - player.lastTickPosY) * pt;
        double pz = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * pt;
        double yaw = Math.toRadians(player.rotationYaw);
        double sx = px + (-Math.cos(yaw)) * 0.3D + (-Math.sin(yaw)) * 0.3D;
        double sy = py + player.getEyeHeight() - 0.4D;
        double sz = pz + (-Math.sin(yaw)) * 0.3D + Math.cos(yaw) * 0.3D;

        double dx = end.x - sx;
        double dy = end.y - sy;
        double dz = end.z - sz;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        int segments = Math.max(1, (int) Math.ceil(length / SEGMENT_LENGTH));

        GlStateManager.pushMatrix();
        GlStateManager.translate(-camX, -camY, -camZ);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GL11.glLineWidth(LINE_WIDTH);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);

        // Linka: naprzemienne jasne i ciemne odcinki
        for (int i = 0; i < segments; i++) {
            double t0 = (double) i / segments;
            double t1 = (double) (i + 1) / segments;
            int[] c = (i % 2 == 0) ? COLOR_LIGHT : COLOR_DARK;
            buffer.pos(sx + dx * t0, sy + dy * t0, sz + dz * t0).color(c[0], c[1], c[2], 255).endVertex();
            buffer.pos(sx + dx * t1, sy + dy * t1, sz + dz * t1).color(c[0], c[1], c[2], 255).endVertex();
        }

        // Znacznik haka na końcu: trzy krótkie, przecinające się kreski
        double r = 0.12D;
        int[] h = COLOR_HOOK;
        buffer.pos(end.x - r, end.y, end.z).color(h[0], h[1], h[2], 255).endVertex();
        buffer.pos(end.x + r, end.y, end.z).color(h[0], h[1], h[2], 255).endVertex();
        buffer.pos(end.x, end.y - r, end.z).color(h[0], h[1], h[2], 255).endVertex();
        buffer.pos(end.x, end.y + r, end.z).color(h[0], h[1], h[2], 255).endVertex();
        buffer.pos(end.x, end.y, end.z - r).color(h[0], h[1], h[2], 255).endVertex();
        buffer.pos(end.x, end.y, end.z + r).color(h[0], h[1], h[2], 255).endVertex();

        tessellator.draw();

        GL11.glLineWidth(1.0F);
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }
}
