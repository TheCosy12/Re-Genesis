package com.cosy.regenesisid.world.gen;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;
import net.minecraft.world.gen.structure.template.TemplateManager;
import java.util.Random;

public class WorldGenStructure extends WorldGenerator {
    private final String structureName;

    public WorldGenStructure(String structureName) {
        this.structureName = structureName;
    }

    @Override
    public boolean generate(World worldIn, Random rand, BlockPos position) {
        if (worldIn.isRemote) return false;

        WorldServer worldServer = (WorldServer) worldIn;
        MinecraftServer mcServer = worldIn.getMinecraftServer();
        TemplateManager manager = worldServer.getStructureTemplateManager();
        Template template = manager.getTemplate(mcServer, new ResourceLocation(Reference.MODID, structureName));

        if (template == null) return false;

        Rotation rotation = Rotation.values()[rand.nextInt(Rotation.values().length)];
        PlacementSettings settings = new PlacementSettings()
                .setMirror(Mirror.NONE)
                .setRotation(rotation)
                .setIgnoreEntities(false);

        template.addBlocksToWorld(worldIn, position, settings);
        return true;
    }
}