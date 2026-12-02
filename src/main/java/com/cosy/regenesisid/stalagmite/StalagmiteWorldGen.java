package com.cosy.regenesisid.stalagmite;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

/** Rozsiewa stalagmity po podłodze jaskiń przy generowaniu nowych kawałków świata. */
public class StalagmiteWorldGen implements IWorldGenerator {

    // ---- USTAWIENIA GĘSTOŚCI (tu zmieniasz liczby) ----
    private static final int COLUMNS_PER_CHUNK = 24;   // ile losowych kolumn sprawdzamy w każdym chunku
    private static final float PLACE_CHANCE = 0.15F;   // szansa postawienia na znalezionej podłodze jaskini
    private static final int MIN_Y = 6;                // nie schodzimy poniżej tej wysokości
    private static final int MAX_Y = 62;               // ani powyżej tej
    private static final int MIN_DEPTH_UNDER_SURFACE = 4; // musi być pod powierzchnią, nie na zewnątrz

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() != 0) {
            return; // tylko Overworld
        }
        // Przesunięcie o 8, żeby nie sięgać do niezaładowanych sąsiednich chunków
        int baseX = chunkX * 16 + 8;
        int baseZ = chunkZ * 16 + 8;

        for (int i = 0; i < COLUMNS_PER_CHUNK; i++) {
            tryColumn(world, random, baseX + random.nextInt(16), baseZ + random.nextInt(16));
        }
    }

    // Idziemy w dół kolumną i szukamy podłogi jaskini. Na każdą kolumnę najwyżej jeden stalagmit.
    private static void tryColumn(World world, Random random, int x, int z) {
        int top = Math.min(world.getHeight(x, z) - MIN_DEPTH_UNDER_SURFACE, MAX_Y);

        for (int y = top; y >= MIN_Y; y--) {
            BlockPos pos = new BlockPos(x, y, z);

            // Miejsce musi być puste, a nad nim jeszcze jeden wolny blok (stalagmit ma 2 kratki wysokości)
            if (!world.isAirBlock(pos) || !world.isAirBlock(pos.up())) {
                continue;
            }
            IBlockState below = world.getBlockState(pos.down());
            BlockStalagmite stalagmite = StalagmiteRegistry.forGround(below);
            if (stalagmite == null) {
                continue; // podłoże nie jest żadnym z obsługiwanych rodzajów skały
            }
            if (world.canSeeSky(pos) || hasStalagmiteNeighbour(world, pos)) {
                continue; // nie na powierzchni i nie w zagęszczeniu
            }
            if (random.nextFloat() >= PLACE_CHANCE) {
                continue;
            }

            // Wariant dobierany indywidualnie, według bloku bezpośrednio pod spodem
            world.setBlockState(pos, stalagmite.getDefaultState(), 2);
            return;
        }
    }

    private static boolean hasStalagmiteNeighbour(World world, BlockPos pos) {
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            if (world.getBlockState(pos.offset(side)).getBlock() instanceof BlockStalagmite) {
                return true;
            }
        }
        return false;
    }
}