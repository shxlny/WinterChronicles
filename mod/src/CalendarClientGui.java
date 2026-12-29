package winterchronicles;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public final class CalendarClientGui extends AdventCalendar.ServerGui {
    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return id == 0 ? new CalendarScreen(x) : null;
    }
}
