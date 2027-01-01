package dev.simulated_team.simulated.multiloader.inventory.neoforge;

import dev.simulated_team.simulated.multiloader.inventory.AbstractContainer;
import dev.simulated_team.simulated.multiloader.inventory.ContainerSlot;
import dev.simulated_team.simulated.multiloader.inventory.ItemInfoWrapper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.ArrayList;
import java.util.List;

public class ContainerWrapper<T extends AbstractContainer> implements ResourceHandler<ItemResource> {

    private final T container;
    private final SnapshotJournal<List<ItemStack>> journal = new SnapshotJournal<>() {
        @Override
        protected List<ItemStack> createSnapshot() {
            final int size = container.getContainerSize();
            final List<ItemStack> copy = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                copy.add(container.getItem(i).copy());
            }
            return copy;
        }

        @Override
        protected void revertToSnapshot(final List<ItemStack> snapshot) {
            for (int i = 0; i < snapshot.size() && i < container.getContainerSize(); i++) {
                container.setItem(i, snapshot.get(i));
            }
        }
    };

    public ContainerWrapper(final T container) {
        this.container = container;
    }

    @Override
    public int size() {
        return this.container.getContainerSize();
    }

    @Override
    public ItemResource getResource(final int index) {
        final ItemStack stack = this.container.getItem(index);
        return stack.isEmpty() ? ItemResource.EMPTY : ItemResource.of(stack);
    }

    @Override
    public long getAmountAsLong(final int index) {
        return this.container.getItem(index).getCount();
    }

    @Override
    public long getCapacityAsLong(final int index, final ItemResource resource) {
        return Math.min(this.container.getMaxStackSize(), resource.isEmpty() ? 64 : resource.getMaxStackSize());
    }

    @Override
    public boolean isValid(final int index, final ItemResource resource) {
        if (resource.isEmpty() || index < 0 || index >= this.container.getContainerSize()) {
            return false;
        }
        final List<ContainerSlot> slots = this.container.getInventoryAsList();
        if (index < slots.size()) {
            return this.container.canInsertItem(ItemInfoWrapper.generateFromStack(resource.toStack(1)), slots.get(index));
        }
        return this.container.canPlaceItem(index, resource.toStack(1));
    }

    @Override
    public int insert(final int index, final ItemResource resource, final int amount, final TransactionContext transaction) {
        if (resource.isEmpty() || amount <= 0) {
            return 0;
        }
        this.journal.updateSnapshots(transaction);
        final ItemStack remainder = this.container.insertSlot(resource.toStack(amount), index, false);
        return amount - remainder.getCount();
    }

    @Override
    public int extract(final int index, final ItemResource resource, final int amount, final TransactionContext transaction) {
        if (resource.isEmpty() || amount <= 0) {
            return 0;
        }
        if (!getResource(index).equals(resource)) {
            return 0;
        }
        this.journal.updateSnapshots(transaction);
        return this.container.extractSlot(index, amount, false).getCount();
    }
}
