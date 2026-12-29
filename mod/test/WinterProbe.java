package winterchronicles;

import cpw.mods.fml.common.Mod;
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
        System.out.println("WINTER_PROBE_OK");
    }
}
