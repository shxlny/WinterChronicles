package winterchronicles;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.world.World;

public final class CalendarClientGui extends AdventCalendar.ServerGui {
    @Override
    public void installFont() {
        IReloadableResourceManager resources = (IReloadableResourceManager) Minecraft.func_71410_x().func_110442_L();
        resources.func_110542_a(new CyrillicFont());
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return id == 0 ? new CalendarScreen(x) : null;
    }
}
