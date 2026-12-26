package dev.simulated_team.simulated.multiloader.tanks.neoforge;

import dev.simulated_team.simulated.multiloader.tanks.CFluidType;
import dev.simulated_team.simulated.multiloader.tanks.SingleTank;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class SingleTankWrapper implements ResourceHandler<FluidResource> {
    private final SingleTank tank;
    private final SnapshotJournal<TankSnapshot> journal = new SnapshotJournal<>() {
        @Override
        protected TankSnapshot createSnapshot() {
            return new TankSnapshot(tank.type, tank.amount);
        }

        @Override
        protected void revertToSnapshot(final TankSnapshot snapshot) {
            tank.type = snapshot.type;
            tank.amount = snapshot.amount;
        }
    };

    private record TankSnapshot(CFluidType type, long amount) {}

    public SingleTankWrapper(final SingleTank tank) {
        this.tank = tank;
    }

    public static FluidStack fromCType(final CFluidType type, final int amount) {
        if (type == null || type.fluid() == Fluids.EMPTY || amount <= 0) {
            return FluidStack.EMPTY;
        }
        return new FluidStack(type.fluid().builtInRegistryHolder(), amount, type.data());
    }

    public static CFluidType toCType(final FluidStack stack) {
        return new CFluidType(stack.getFluid(), stack.getComponents().asPatch());
    }

    public static CFluidType toCType(final FluidResource resource) {
        return new CFluidType(resource.getFluid(), resource.getComponentsPatch());
    }

    public static FluidResource toResource(final CFluidType type) {
        if (type == null || type.fluid() == Fluids.EMPTY) {
            return FluidResource.EMPTY;
        }
        return FluidResource.of(type.fluid(), type.data());
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public FluidResource getResource(final int index) {
        return index == 0 && this.tank.amount > 0 ? toResource(this.tank.type) : FluidResource.EMPTY;
    }

    @Override
    public long getAmountAsLong(final int index) {
        return index == 0 ? this.tank.amount : 0L;
    }

    @Override
    public long getCapacityAsLong(final int index, final FluidResource resource) {
        return index == 0 ? this.tank.capacity : 0L;
    }

    @Override
    public boolean isValid(final int index, final FluidResource resource) {
        return index == 0 && !resource.isEmpty();
    }

    @Override
    public int insert(final int index, final FluidResource resource, final int amount, final TransactionContext transaction) {
        if (index != 0 || resource.isEmpty() || amount <= 0) {
            return 0;
        }
        this.journal.updateSnapshots(transaction);
        return (int) this.tank.insert(toCType(resource), amount, false);
    }

    @Override
    public int extract(final int index, final FluidResource resource, final int amount, final TransactionContext transaction) {
        if (index != 0 || resource.isEmpty() || amount <= 0) {
            return 0;
        }
        if (!toResource(this.tank.type).equals(resource)) {
            return 0;
        }
        this.journal.updateSnapshots(transaction);
        return (int) this.tank.extract(toCType(resource), amount, false);
    }
}
