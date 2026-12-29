package winterchronicles;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import ic2.api.item.IC2Items;
import ic2.core.block.generator.tileentity.TileEntityGenerator;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.util.FakePlayerFactory;
import thaumcraft.api.crafting.IArcaneRecipe;
import thaumcraft.api.crafting.InfusionRecipe;
import thaumcraft.api.research.ResearchCategories;

@Mod(modid="festivecontentprobe", name="Festive Content Probe", version="1", dependencies="required-after:winterchronicles")
public final class FestiveContentProbe {
    private WorldServer world;
    private GarlandTile tile;
    private int x;
    private int z;
    private int ticks;
    private static final int Y = 140;

    @Mod.EventHandler
    public void start(FMLServerStartedEvent event) {
        for (String name : new String[]{"decorative_parcel", "fir_wreath", "electric_garland", "advent_calendar"}) {
            boolean found = false;
            for (Object recipe : CraftingManager.func_77594_a().func_77592_b()) {
                ItemStack output = ((IRecipe) recipe).func_77571_b();
                if (output != null && output.func_77973_b() == GameRegistry.findItem("winterchronicles", name)) {
                    found = true;
                    break;
                }
            }
            require(found, "Missing crafting recipe " + name);
        }
        IArcaneRecipe star = (IArcaneRecipe) ResearchCategories.getResearch("WC_FROST_STAR").getPages()[1].recipe;
        InfusionRecipe lantern = (InfusionRecipe) ResearchCategories.getResearch("WC_AURORA_LANTERN").getPages()[1].recipe;
        require(star.getRecipeOutput().func_77973_b() == GameRegistry.findItem("winterchronicles", "frost_star"), "Arcane output");
        require(((ItemStack) lantern.getRecipeOutput()).func_77973_b() == GameRegistry.findItem("winterchronicles", "aurora_lantern"), "Infusion output");

        world = DimensionManager.getWorld(0);
        require(WinterChronicles.calendarGui.getServerGuiElement(0, FakePlayerFactory.getMinecraft(world),
                world, 0, 0, 0) != null, "Calendar container");
        require(CalendarRule.next(5, 10, 10) == 0 && CalendarRule.giftCount(7) == 2 &&
                CalendarRule.giftCount(31) == 5 && CalendarRule.next(30, 10, 14) == 31, "Calendar rules");

        x = world.func_72861_E().field_71574_a;
        z = world.func_72861_E().field_71573_c;
        place(-2, IC2Items.getItem("generator"));
        ItemStack cable = IC2Items.getItem("insulatedCopperCableItem");
        EntityPlayerMP player = FakePlayerFactory.getMinecraft(world);
        require(cable.func_77973_b().func_77648_a(cable, player, world, x - 2, Y, z, 5, 0.5F, 0.5F, 0.5F),
                "IC2 cable placement");
        world.func_147465_d(x, Y, z, GameRegistry.findBlock("winterchronicles", "electric_garland"), 2, 3);
        tile = (GarlandTile) world.func_147438_o(x, Y, z);
        TileEntityGenerator generator = (TileEntityGenerator) world.func_147438_o(x - 2, Y, z);
        generator.fuelSlot.put(new ItemStack(Items.field_151044_h));
        FMLCommonHandler.instance().bus().register(this);
    }

    private void place(int offset, ItemStack stack) {
        world.func_147465_d(x + offset, Y, z, Block.func_149634_a(stack.func_77973_b()), stack.func_77960_j(), 3);
    }

    @SubscribeEvent
    public void check(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        ticks++;
        if (ticks == 100) {
            require(world.func_72805_g(x, Y, z) == 3, "IC2 network did not power garland");
            require(world.func_72972_b(EnumSkyBlock.Block, x, Y, z) == 13, "Garland block light");
            NBTTagCompound tag = new NBTTagCompound();
            tile.func_145841_b(tag);
            require(tag.func_74769_h("winterEnergy") > 0, "Power buffer was not saved");
            GarlandTile loaded = new GarlandTile();
            loaded.func_145839_a(tag);
            require(loaded.getDemandedEnergy() == tile.getDemandedEnergy(), "Power buffer was not loaded");
            world.func_147468_f(x - 1, Y, z);
        }
        if (ticks == 320) {
            require(world.func_72805_g(x, Y, z) == 2, "Garland did not turn off");
            require(world.func_72972_b(EnumSkyBlock.Block, x, Y, z) == 0, "Block light did not clear");
            world.func_147468_f(x, Y, z);
            FMLCommonHandler.instance().bus().unregister(this);
            System.out.println("FESTIVE_CONTENT_OK");
        }
    }

    private static void require(boolean passed, String message) {
        if (!passed) throw new AssertionError(message);
    }
}
