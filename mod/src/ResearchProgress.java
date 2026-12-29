package winterchronicles;

import cpw.mods.fml.common.Loader;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.Properties;

/** BQ creates the objectives when their tasks become active. */
final class ResearchProgress {
    static final Properties KEYS = new Properties();
    private static Method completed;

    static void initialize() {
        if (!Loader.isModLoaded("Thaumcraft")) return;
        try (InputStream input = ResearchProgress.class.getResourceAsStream("/wc-research.properties")) {
            KEYS.load(input);
            completed = Class.forName("thaumcraft.api.ThaumcraftApiHelper")
                    .getMethod("isResearchComplete", String.class, String.class);
        } catch (IOException | ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot initialize Thaumcraft quest checks", e);
        }
    }

    static void sync(EntityPlayerMP player) {
        if (completed == null) return;
        Scoreboard board = player.func_96123_co();
        String name = player.func_70005_c_();
        for (String id : KEYS.stringPropertyNames()) {
            ScoreObjective objective = board.func_96518_b(id);
            if (objective == null) continue;
            try {
                int value = Boolean.TRUE.equals(completed.invoke(null, name, KEYS.getProperty(id))) ? 1 : 0;
                Score score = board.func_96529_a(name, objective);
                if (score.func_96652_c() != value) score.func_96647_c(value);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot read research " + id, e);
            }
        }
    }
}
