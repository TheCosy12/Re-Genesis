package com.cosy.regenesisid.spelunker;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Podświetla rudy przez ściany, gdy gracz ma efekt Speleolog.
 * Wszystkie rudy świecą tak samo, więc nie widać, jaka to ruda.
 */
@EventBusSubscriber(modid = Reference.MODID, value = Side.CLIENT)
public class SpelunkerClient {

    // ---- USTAWIENIA ----
    private static final int RADIUS = 20;          // zasięg szukania w kratkach
    private static final int SCAN_INTERVAL = 20;   // co ile ticków szukamy rud na nowo
    private static final int MAX_BLOCKS = 400;     // limit podświetlonych bloków (ochrona przed lagami)
    private static final float R = 1.0F;           // kolor podświetlenia (R, G, B) - jeden dla wszystkich rud
    private static final float G = 0.9F;
    private static final float B = 0.45F;

    private static final List<BlockPos> FOUND = new ArrayList<>();
    private static Set<Block> oreBlocks;
    private static int timer = 0;

    // Rudą jest każdy blok, którego nazwa kończy się na "_ore" (rudy z Minecrafta, nasze i z innych modów)
    private static Set<Block> getOreBlocks() {
        if (oreBlocks == null) {
            oreBlocks = new HashSet<>();
            for (Block block : ForgeRegistries.BLOCKS) {
                if (block.getRegistryName() != null && block.getRegistryName().toString().endsWith("_ore")) {
                    oreBlocks.add(block);
                }
            }
        }
        return oreBlocks;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        if (player == null || mc.world == null || !player.isPotionActive(SpelunkerRegistry.SPELUNKER_EFFECT)) {
            FOUND.clear();
            timer = 0;
            return;
        }
        if (timer-- > 0) {
            return;
        }
        timer = SCAN_INTERVAL;
        scan(mc.world, player.getPosition());
    }

    private static void scan(World world, BlockPos center) {
        FOUND.clear();
        Set<Block> ores = getOreBlocks();
        BlockPos from = center.add(-RADIUS, -RADIUS, -RADIUS);
        BlockPos to = center.add(RADIUS, RADIUS, RADIUS);
        for (BlockPos pos : BlockPos.getAllInBox(from, to)) {
            if (pos.getY() < 0 || pos.getY() > 255) {
                continue;
            }
            if (ores.contains(world.getBlockState(pos).getBlock())) {
                FOUND.add(pos.toImmutable());
                if (FOUND.size() >= MAX_BLOCKS) {
                    return;
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRenderWorldLast(RenderWorldLastEvent event) {
        if (FOUND.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        Entity view = mc.getRenderViewEntity();
        if (view == null || mc.world == null) {
            return;
        }
        float pt = event.getPartialTicks();
        double camX = view.lastTickPosX + (view.posX - view.lastTickPosX) * pt;
        double camY = view.lastTickPosY + (view.posY - view.lastTickPosY) * pt;
        double camZ = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * pt;

        // Delikatne pulsowanie jasności
        float pulse = 0.65F + 0.25F * (float) Math.sin((mc.world.getTotalWorldTime() + pt) * 0.15D);

        GlStateManager.pushMatrix();
        GlStateManager.translate(-camX, -camY, -camZ);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableDepth(); // dzięki temu widać rudy przez ściany
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();

        // 1) półprzezroczyste wypełnienie
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        for (BlockPos pos : FOUND) {
            addFilledBox(buffer, pos, 0.22F * pulse);
        }
        tessellator.draw();

        // 2) kontur
        GL11.glLineWidth(2.0F);
        buffer.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
        for (BlockPos pos : FOUND) {
            addEdges(buffer, pos, pulse);
        }
        tessellator.draw();
        GL11.glLineWidth(1.0F);

        GlStateManager.disableBlend();
        GlStateManager.enableDepth();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    private static void v(BufferBuilder b, double x, double y, double z, float a) {
        b.pos(x, y, z).color(R, G, B, a).endVertex();
    }

    private static void addFilledBox(BufferBuilder b, BlockPos p, float a) {
        double x0 = p.getX() - 0.002D, y0 = p.getY() - 0.002D, z0 = p.getZ() - 0.002D;
        double x1 = p.getX() + 1.002D, y1 = p.getY() + 1.002D, z1 = p.getZ() + 1.002D;
        // dół i góra
        v(b, x0, y0, z0, a); v(b, x1, y0, z0, a); v(b, x1, y0, z1, a); v(b, x0, y0, z1, a);
        v(b, x0, y1, z0, a); v(b, x0, y1, z1, a); v(b, x1, y1, z1, a); v(b, x1, y1, z0, a);
        // cztery boki
        v(b, x0, y0, z0, a); v(b, x0, y1, z0, a); v(b, x1, y1, z0, a); v(b, x1, y0, z0, a);
        v(b, x0, y0, z1, a); v(b, x1, y0, z1, a); v(b, x1, y1, z1, a); v(b, x0, y1, z1, a);
        v(b, x0, y0, z0, a); v(b, x0, y0, z1, a); v(b, x0, y1, z1, a); v(b, x0, y1, z0, a);
        v(b, x1, y0, z0, a); v(b, x1, y1, z0, a); v(b, x1, y1, z1, a); v(b, x1, y0, z1, a);
    }

    private static void addEdges(BufferBuilder b, BlockPos p, float a) {
        double x0 = p.getX() - 0.002D, y0 = p.getY() - 0.002D, z0 = p.getZ() - 0.002D;
        double x1 = p.getX() + 1.002D, y1 = p.getY() + 1.002D, z1 = p.getZ() + 1.002D;
        // dół
        v(b, x0, y0, z0, a); v(b, x1, y0, z0, a);  v(b, x1, y0, z0, a); v(b, x1, y0, z1, a);
        v(b, x1, y0, z1, a); v(b, x0, y0, z1, a);  v(b, x0, y0, z1, a); v(b, x0, y0, z0, a);
        // góra
        v(b, x0, y1, z0, a); v(b, x1, y1, z0, a);  v(b, x1, y1, z0, a); v(b, x1, y1, z1, a);
        v(b, x1, y1, z1, a); v(b, x0, y1, z1, a);  v(b, x0, y1, z1, a); v(b, x0, y1, z0, a);
        // słupki
        v(b, x0, y0, z0, a); v(b, x0, y1, z0, a);  v(b, x1, y0, z0, a); v(b, x1, y1, z0, a);
        v(b, x1, y0, z1, a); v(b, x1, y1, z1, a);  v(b, x0, y0, z1, a); v(b, x0, y1, z1, a);
    }
}
