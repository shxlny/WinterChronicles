package winterchronicles;

import ic2.api.energy.event.EnergyTileLoadEvent;
import ic2.api.energy.event.EnergyTileUnloadEvent;
import ic2.api.energy.tile.IEnergySink;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ForgeDirection;

public final class GarlandTile extends TileEntity implements IEnergySink {
    private static final double CAPACITY = 8.0;
    private double energy;
    private boolean registered;
    private int ticksUntilDraw;

    @Override
    public void func_145845_h() {
        if (field_145850_b.field_72995_K) return;
        if (!registered) {
            registered = true;
            MinecraftForge.EVENT_BUS.post(new EnergyTileLoadEvent(this));
        }
        if (ticksUntilDraw > 0) {
            ticksUntilDraw--;
            return;
        }
        ticksUntilDraw = 19;
        boolean powered = energy >= 1;
        if (powered) {
            energy -= 1;
            func_70296_d();
        }
        int previous = field_145850_b.func_72805_g(field_145851_c, field_145848_d, field_145849_e);
        int metadata = powered ? previous | GarlandBlock.POWERED : previous & ~GarlandBlock.POWERED;
        if (metadata != previous) {
            field_145850_b.func_72921_c(field_145851_c, field_145848_d, field_145849_e, metadata, 2);
            field_145850_b.func_147451_t(field_145851_c, field_145848_d, field_145849_e);
        }
    }

    @Override public int getSinkTier() { return 1; }
    @Override public double getDemandedEnergy() { return CAPACITY - energy; }
    @Override public boolean acceptsEnergyFrom(TileEntity emitter, ForgeDirection side) { return true; }

    @Override
    public double injectEnergy(ForgeDirection side, double amount, double voltage) {
        double accepted = Math.min(amount, getDemandedEnergy());
        if (accepted > 0) {
            energy += accepted;
            func_70296_d();
        }
        return amount - accepted;
    }

    @Override
    public void func_145839_a(NBTTagCompound tag) {
        super.func_145839_a(tag);
        energy = Math.max(0, Math.min(CAPACITY, tag.func_74769_h("winterEnergy")));
    }

    @Override
    public void func_145841_b(NBTTagCompound tag) {
        super.func_145841_b(tag);
        tag.func_74780_a("winterEnergy", energy);
    }

    @Override
    public void func_145843_s() {
        unregister();
        super.func_145843_s();
    }

    // Forge calls this when the chunk unloads, even if the block remains in the world.
    public void onChunkUnload() {
        unregister();
    }

    private void unregister() {
        if (!registered) return;
        registered = false;
        MinecraftForge.EVENT_BUS.post(new EnergyTileUnloadEvent(this));
    }
}
