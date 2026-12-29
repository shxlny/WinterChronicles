package winterchronicles;

import cpw.mods.fml.common.Mod;
import net.minecraft.scoreboard.Scoreboard;
import betterquesting.api.questing.IQuest;
import betterquesting.api2.storage.DBEntry;
import betterquesting.api2.utils.ParticipantInfo;
import betterquesting.questing.QuestDatabase;
import bq_standard.tasks.TaskScoreboard;
import net.minecraft.scoreboard.ScoreObjective;
import thaumcraft.api.research.ResearchCategories;
import thaumcraft.common.lib.research.ResearchManager;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.util.FakePlayerFactory;

// Only install this test mod on a disposable local server.
@Mod(modid="winterprobe", version="1", dependencies="required-after:winterchronicles")
public class WinterProbe {
    @Mod.EventHandler
    public void verify(FMLServerStartedEvent event) {
        EntityPlayerMP p = FakePlayerFactory.getMinecraft(DimensionManager.getWorld(0));
        WinterChronicles mod = new WinterChronicles();
        PlayerEvent.PlayerLoggedInEvent login = new PlayerEvent.PlayerLoggedInEvent(p);
        mod.login(login);
        mod.login(login);
        ItemStack gift = p.field_71071_by.func_70301_a(0);
        if (gift == null || gift.field_77994_a != 1 ||
            !(gift.func_77973_b() instanceof WinterChronicles.Gift)) throw new AssertionError("calendar");
        gift.func_77973_b().func_77659_a(gift, p.field_70170_p, p);
        if (gift.field_77994_a != 0 || p.field_71071_by.func_70301_a(1) == null)
            throw new AssertionError("empty gift");
        if (CalendarRule.next(30, 2, 12) != 31 || CalendarRule.next(31, 12, 13) != 0 ||
            CalendarRule.next(1, 3, 2) != 0) throw new AssertionError("boundary");
        Scoreboard board = p.func_96123_co();
        for (String id : ResearchProgress.KEYS.stringPropertyNames()) {
            String key = ResearchProgress.KEYS.getProperty(id);
            if (ResearchCategories.getResearch(key) == null) throw new AssertionError(key);
        }
        IQuest quest = QuestDatabase.INSTANCE.getValue(305);
        DBEntry<IQuest> entry = new DBEntry<>(305, quest);
        TaskScoreboard task = (TaskScoreboard) quest.getTasks().getValue(0);
        ParticipantInfo participant = new ParticipantInfo(p);
        task.detect(participant, entry);
        if (task.isComplete(participant.UUID)) throw new AssertionError("premature completion");
        ScoreObjective objective = board.func_96518_b("wcR305");
        ResearchProgress.sync(p);
        if (board.func_96529_a(p.func_70005_c_(), objective).func_96652_c() != 0)
            throw new AssertionError("unexpected NITOR");
        ResearchManager.completeResearchUnsaved(p.func_70005_c_(), "NITOR");
        ResearchProgress.sync(p);
        if (board.func_96529_a(p.func_70005_c_(), objective).func_96652_c() != 1)
            throw new AssertionError("NITOR missing");
        task.detect(participant, entry);
        if (!task.isComplete(participant.UUID)) throw new AssertionError("BQ did not detect NITOR");
        System.out.println("WINTER_PROBE_OK");
    }
}
