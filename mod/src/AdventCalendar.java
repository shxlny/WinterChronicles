package winterchronicles;

import cpw.mods.fml.common.network.IGuiHandler;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

final class AdventCalendar extends Item {
    private static final int GUI_ID = 0;

    private final WinterChronicles mod;

    AdventCalendar(WinterChronicles mod) {
        this.mod = mod;
        func_77655_b("winterchronicles.advent_calendar");
        func_111206_d("winterchronicles:calendar");
        func_77625_d(1);
        func_77637_a(CreativeTabs.field_78031_c);
    }

    void registerRecipe() {
        GameRegistry.addShapedRecipe(new ItemStack(this),
                " p ", "prp", " g ", 'p', GameRegistry.findItem("minecraft", "paper"),
                'r', new ItemStack(Blocks.field_150325_L, 1, 14), 'g', GameRegistry.findItem("minecraft", "gold_nugget"));
    }

    @Override
    public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
        if (!world.field_72995_K) {
            int days = playerData(player).func_74775_l("PlayerPersisted").func_74762_e("wcDay");
            FMLNetworkHandler.openGui(player, mod, GUI_ID, world, days, 0, 0);
        }
        return stack;
    }

    static NBTTagCompound playerData(EntityPlayer player) {
        // Forge adds getEntityData to Entity at runtime.
        try {
            return (NBTTagCompound) player.getClass().getMethod("getEntityData").invoke(player);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(ex);
        }
    }

    public static class ServerGui implements IGuiHandler {
        public void installFont() {}

        @Override
        public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
            return id == GUI_ID ? new CalendarContainer() : null;
        }

        @Override
        public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
            return null;
        }
    }

    static final class CalendarContainer extends Container {
        @Override
        public boolean func_75145_c(EntityPlayer player) {
            return player.func_70089_S();
        }
    }
}
