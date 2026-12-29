package winterchronicles;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraftforge.common.DimensionManager;

// Run on a disposable server. This probe generates additional chunks.
@Mod(modid="snowcoverprobe", name="SnowCover Probe", version="1", dependencies="required-after:winterchronicles")
public final class SnowCoverProbe {
    @Mod.EventHandler
    public void verify(FMLServerStartedEvent event) {
        WorldServer overworld = DimensionManager.getWorld(0);
        String worldType = overworld.func_72912_H().func_76067_t().func_77127_a();
        boolean bop = "BIOMESOP".equalsIgnoreCase(worldType);
        int[] chunk = findWarmLand(overworld, bop);
        loadArea(overworld, chunk[0], chunk[1]);
        int[] coverage = countCover(overworld, chunk[0], chunk[1]);
        if (coverage[0] < 64 || coverage[1] != 0) {
            throw new AssertionError("Snow-covered columns: " + coverage[0] + ", eligible but bare: " + coverage[1]);
        }

        WorldServer nether = DimensionManager.getWorld(-1);
        loadArea(nether, 0, 0);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < 128; y++) {
                    if (nether.func_147439_a(x, y, z) == Blocks.field_150431_aC) {
                        throw new AssertionError("Snow generated in the Nether");
                    }
                }
            }
        }

        BiomeGenBase biome = overworld.func_72807_a((chunk[0] << 4) + 8, (chunk[1] << 4) + 8);
        System.out.println("SNOW_COVER_OK type=" + worldType + " biome=" + biome.field_76791_y
                + " temperature=" + biome.field_76750_F + " covered=" + coverage[0] + " eligibleBare=" + coverage[1]);
    }

    private static int[] findWarmLand(WorldServer world, boolean bop) {
        for (int chunkX = 0; chunkX < 256; chunkX += 4) {
            for (int chunkZ = 0; chunkZ < 256; chunkZ += 4) {
                BiomeGenBase biome = world.func_72959_q().func_76935_a((chunkX << 4) + 8, (chunkZ << 4) + 8);
                if (bop ? biome.getClass().getName().startsWith("biomesoplenty.") && biome.field_76750_F >= 0.6F
                        && biome.field_76791_y.matches(".*(Forest|Meadow|Grove|Heath|Prairie|Grassland).*")
                        : "Desert".equals(biome.field_76791_y)) {
                    return new int[]{chunkX, chunkZ};
                }
            }
        }
        throw new AssertionError("Test seed has no suitable warm biome");
    }

    private static void loadArea(WorldServer world, int centerX, int centerZ) {
        ChunkProviderServer provider = world.field_73059_b;
        for (int x = centerX - 1; x <= centerX + 1; x++) {
            for (int z = centerZ - 1; z <= centerZ + 1; z++) {
                provider.func_73158_c(x, z);
            }
        }
    }

    private static int[] countCover(WorldServer world, int chunkX, int chunkZ) {
        int covered = 0;
        int bare = 0;
        Block snow = Blocks.field_150431_aC;
        for (int x = chunkX << 4; x < (chunkX << 4) + 16; x++) {
            for (int z = chunkZ << 4; z < (chunkZ << 4) + 16; z++) {
                int y = world.func_72874_g(x, z);
                if (y <= 0 || y >= world.func_72940_L()) continue;
                Block top = world.func_147439_a(x, y, z);
                if (top == snow || world.func_147439_a(x, y - 1, z) == snow) {
                    covered++;
                } else if (top == Blocks.field_150350_a && snow.func_149742_c(world, x, y, z)) {
                    bare++;
                }
            }
        }
        return new int[]{covered, bare};
    }
}
