package winterchronicles;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

final class GarlandBlock extends BlockContainer {
    static final int POWERED = 1;
    private static final int TURNED = 2;

    @SideOnly(Side.CLIENT)
    private IIcon glowing;

    GarlandBlock() {
        super(Material.field_151592_s);
        func_149658_d("winterchronicles:electric_garland");
        func_149711_c(0.4F);
        setOrientation(false);
        func_149713_g(0);
    }

    @Override public boolean func_149662_c() { return false; }
    @Override public boolean func_149686_d() { return false; }
    @Override public int func_149645_b() { return 0; }

    @Override
    public TileEntity func_149915_a(World world, int metadata) {
        return new GarlandTile();
    }

    @Override
    public void func_149689_a(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        if (!world.field_72995_K) {
            int facing = MathHelper.func_76128_c(placer.field_70177_z / 90.0F + 0.5F) & 1;
            world.func_72921_c(x, y, z, facing == 0 ? 0 : TURNED, 2);
        }
    }

    @Override
    public void func_149719_a(IBlockAccess world, int x, int y, int z) {
        setOrientation((world.func_72805_g(x, y, z) & TURNED) != 0);
    }

    @Override
    public void func_149683_g() {
        setOrientation(false);
    }

    @Override
    public AxisAlignedBB func_149668_a(World world, int x, int y, int z) {
        func_149719_a(world, x, y, z);
        return super.func_149668_a(world, x, y, z);
    }

    private void setOrientation(boolean turned) {
        if (turned) {
            func_149676_a(0.375F, 0, 0, 0.625F, 0.25F, 1);
        } else {
            func_149676_a(0, 0, 0.375F, 1, 0.25F, 0.625F);
        }
    }

    // Forge adds this overload to Block at runtime.
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return (world.func_72805_g(x, y, z) & POWERED) != 0 ? 13 : 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void func_149651_a(IIconRegister icons) {
        super.func_149651_a(icons);
        glowing = icons.func_94245_a("winterchronicles:electric_garland_on");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon func_149691_a(int side, int metadata) {
        return (metadata & POWERED) != 0 ? glowing : super.func_149691_a(side, metadata);
    }
}
