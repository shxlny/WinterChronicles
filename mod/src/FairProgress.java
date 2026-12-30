package winterchronicles;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import cpw.mods.fml.common.registry.GameRegistry;

import java.util.HashMap;
import java.util.Map;

/** Count only loaded blocks within three blocks of the player's feet. */
final class FairProgress {
    private FairProgress() {}

    static void sync(EntityPlayerMP player) {
        Scoreboard board = player.func_96123_co();
        World world = player.field_70170_p;
        int px = MathHelper.func_76128_c(player.field_70165_t);
        int py = MathHelper.func_76128_c(player.field_70163_u);
        int pz = MathHelper.func_76128_c(player.field_70161_v);
        Map<Block, Integer> found = new HashMap<>();
        int lights = 0;
        for (int x = px - 3; x <= px + 3; x++) {
            for (int z = pz - 3; z <= pz + 3; z++) {
                if (!world.func_72899_e(x, py, z)) continue;
                for (int y = Math.max(0, py - 3); y <= Math.min(255, py + 3); y++) {
                    Block block = world.func_147439_a(x, y, z);
                    found.merge(block, 1, Integer::sum);
                    if (block == FestiveBlocks.garland &&
                            (world.func_72805_g(x, y, z) & GarlandBlock.POWERED) != 0) lights++;
                }
            }
        }
        String name = player.func_70005_c_();
        boolean wreath = found.containsKey(FestiveBlocks.wreath);
        boolean parcel = found.containsKey(FestiveBlocks.parcel);
        boolean star = found.containsKey(FestiveBlocks.star);
        boolean lantern = found.containsKey(FestiveBlocks.lantern);
        boolean cake = found.containsKey(GameRegistry.findBlock("minecraft", "cake"));
        checkpoint(board, name, "camp", found.containsKey(GameRegistry.findBlock("minecraft", "crafting_table"))
                && found.containsKey(GameRegistry.findBlock("minecraft", "chest"))
                && (found.containsKey(GameRegistry.findBlock("minecraft", "furnace"))
                    || found.containsKey(GameRegistry.findBlock("minecraft", "lit_furnace"))));
        checkpoint(board, name, "post", wreath && parcel);
        checkpoint(board, name, "lamp", lights >= 1);
        checkpoint(board, name, "street", lights >= 3);
        checkpoint(board, name, "tea", cake && wreath);
        checkpoint(board, name, "arch", star && lantern);
        checkpoint(board, name, "shop", lights >= 1 && parcel && wreath);
        checkpoint(board, name, "feast", lights >= 1 && cake && lantern && parcel && wreath);
    }

    private static void checkpoint(Scoreboard board, String player, String key, boolean ready) {
        if (!ready) return;
        ScoreObjective objective = board.func_96518_b("wcF_" + key);
        if (objective == null) return;
        Score score = board.func_96529_a(player, objective);
        if (score.func_96652_c() != 1) score.func_96647_c(1);
    }
}
