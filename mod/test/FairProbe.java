package winterchronicles;

import betterquesting.api.questing.IQuest;
import betterquesting.api2.storage.DBEntry;
import betterquesting.api2.utils.ParticipantInfo;
import betterquesting.questing.QuestDatabase;
import bq_standard.tasks.TaskScoreboard;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.util.FakePlayerFactory;

/** Run on a disposable world only. Check the final build through Standard Expansion. */
@Mod(modid="fairprobe", name="Winter Fair Test", version="1", dependencies="required-after:winterchronicles")
public final class FairProbe {
    @Mod.EventHandler
    public void start(FMLServerStartedEvent event) {
        WorldServer world = DimensionManager.getWorld(0);
        EntityPlayerMP player = FakePlayerFactory.getMinecraft(world);
        player.func_70107_b(10, 150, 12);
        IQuest quest = QuestDatabase.INSTANCE.getValue(580);
        TaskScoreboard task = (TaskScoreboard) quest.getTasks().getValue(0);
        DBEntry<IQuest> entry = new DBEntry<>(580, quest);
        ParticipantInfo participant = new ParticipantInfo(player);
        task.detect(participant, entry);
        world.func_147465_d(10, 150, 10, FestiveBlocks.parcel, 0, 3);
        world.func_147465_d(11, 150, 10, FestiveBlocks.wreath, 0, 3);
        world.func_147465_d(12, 150, 10, FestiveBlocks.lantern, 0, 3);
        world.func_147465_d(13, 150, 10, GameRegistry.findBlock("minecraft", "cake"), 0, 3);
        world.func_147465_d(9, 150, 10, FestiveBlocks.garland, 0, 3);
        FairProgress.sync(player);
        task.detect(participant, entry);
        if (task.isComplete(participant.UUID)) throw new AssertionError("Unpowered garland counted");
        world.func_72921_c(9, 150, 10, GarlandBlock.POWERED, 2);
        FairProgress.sync(player);
        task.detect(participant, entry);
        if (!task.isComplete(participant.UUID)) throw new AssertionError("Fair not detected");
        System.out.println("FAIR_CHECK OK");
    }
}
