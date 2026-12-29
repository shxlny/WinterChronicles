package winterchronicles;

import cpw.mods.fml.common.IWorldGenerator;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

import java.util.Random;

/** Adds a layer of snow to exposed ground in newly populated Overworld chunks. */
final class SnowCover implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkProvider generator, IChunkProvider provider) {
        if (world.field_72995_K || world.field_73011_w.field_76574_g != 0) return;

        int startX = chunkX << 4;
        int startZ = chunkZ << 4;
        Block snow = Blocks.field_150431_aC;
        for (int x = startX; x < startX + 16; x++) {
            for (int z = startZ; z < startZ + 16; z++) {
                int y = world.func_72874_g(x, z);
                if (y > 0 && y < world.func_72940_L()
                        && world.func_147439_a(x, y, z) == Blocks.field_150350_a
                        && snow.func_149742_c(world, x, y, z)) {
                    // Send block changes without notifying neighboring chunks during generation.
                    world.func_147465_d(x, y, z, snow, 0, 2);
                }
            }
        }
    }
}
