package winterchronicles;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

final class FestiveBlocks {
    static Block parcel;
    static Block wreath;
    static Block star;
    static Block lantern;
    static GarlandBlock garland;

    private FestiveBlocks() {
    }

    static void register() {
        parcel = add("decorative_parcel", new Decoration("decorative_parcel", Material.field_151575_d, 0.125F, 0.75F, 0));
        wreath = add("fir_wreath", new Decoration("fir_wreath", Material.field_151575_d, 0.0F, 0.25F, 0));
        star = add("frost_star", new Decoration("frost_star", Material.field_151592_s, 0.25F, 0.5F, 0.73F));
        lantern = add("aurora_lantern", new Decoration("aurora_lantern", Material.field_151592_s, 0.1875F, 0.875F, 1));
        garland = add("electric_garland", new GarlandBlock());
        GameRegistry.registerTileEntity(GarlandTile.class, "winterchronicles:electric_garland");
    }

    private static <T extends Block> T add(String name, T block) {
        block.func_149663_c("winterchronicles." + name);
        block.func_149647_a(CreativeTabs.field_78031_c);
        GameRegistry.registerBlock(block, name);
        return block;
    }

    static void recipes() {
        GameRegistry.addShapedRecipe(new ItemStack(parcel, 2),
                "rwr", "wcw", "rwr", 'r', new ItemStack(Blocks.field_150325_L, 1, 14),
                'w', Items.field_151121_aF, 'c', Blocks.field_150486_ae);
        GameRegistry.addShapedRecipe(new ItemStack(wreath, 2),
                " l ", "l l", "lrl", 'l', new ItemStack(Blocks.field_150362_t, 1, 1),
                'r', new ItemStack(Blocks.field_150325_L, 1, 14));
        ItemStack cable = ic2.api.item.IC2Items.getItem("insulatedCopperCableItem");
        if (cable == null) throw new IllegalStateException("IC2 insulated copper cable is missing");
        GameRegistry.addShapedRecipe(new ItemStack(garland, 4),
                "cgc", "grg", 'c', cable, 'g', GameRegistry.findBlock("minecraft", "glass"), 'r', Items.field_151137_ax);
    }

    private static final class Decoration extends Block {
        Decoration(String name, Material material, float inset, float height, float light) {
            super(material);
            func_149658_d("winterchronicles:" + name);
            func_149711_c(0.4F);
            func_149715_a(light);
            func_149713_g(0);
            func_149676_a(inset, 0, inset, 1 - inset, height, 1 - inset);
        }

        @Override public boolean func_149662_c() { return false; }
        @Override public boolean func_149686_d() { return false; }
    }
}
