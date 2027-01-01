package dev.simulated_team.simulated.multiloader.inventory.neoforge;

import dev.simulated_team.simulated.multiloader.inventory.InventoryLoaderWrapper;
import dev.simulated_team.simulated.multiloader.inventory.ItemInfoWrapper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.NotNull;

public class InventoryLoaderWrapperImpl extends InventoryLoaderWrapper {

    private final ResourceHandler<ItemResource> attachedInventory;

    public InventoryLoaderWrapperImpl(final ResourceHandler<ItemResource> attachedInventory) {
        this.attachedInventory = attachedInventory;
    }

    @Override
    public ItemStack extractAny(final int maxAmount, final boolean simulate, final boolean exact) {
        if (maxAmount <= 0) {
            return ItemStack.EMPTY;
        }
        for (int i = 0; i < this.attachedInventory.size(); i++) {
            final ItemResource resource = this.attachedInventory.getResource(i);
            if (resource.isEmpty()) {
                continue;
            }
            final int extracted;
            boolean committed = false;
            try (final Transaction tx = Transaction.openRoot()) {
                final int amount = this.attachedInventory.extract(resource, maxAmount, tx);
                if (amount > 0 && (!exact || amount == maxAmount)) {
                    extracted = amount;
                    if (!simulate) {
                        tx.commit();
                        committed = true;
                    }
                } else {
                    extracted = 0;
                }
            }
            if (extracted > 0) {
                if (committed && this.callback != null) {
                    this.callback.accept(true);
                }
                return resource.toStack(extracted);
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public int insertGeneral(final ItemInfoWrapper info, final int amountToInsert, final boolean simulate) {
        final ItemStack is = ItemInfoWrapper.generateFromInfo(info);
        if (is.isEmpty() || amountToInsert <= 0) {
            return 0;
        }
        final ItemResource resource = ItemResource.of(is);
        final int inserted;
        boolean committed = false;
        try (final Transaction tx = Transaction.openRoot()) {
            inserted = this.attachedInventory.insert(resource, amountToInsert, tx);
            if (!simulate && inserted > 0) {
                tx.commit();
                committed = true;
            }
        }
        if (committed && this.callback != null) {
            this.callback.accept(false);
        }
        return inserted;
    }

    @Override
    public ItemStack insertSlot(final ItemStack stack, final int slot, final boolean simulate) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        final ItemResource resource = ItemResource.of(stack);
        final int inserted;
        boolean committed = false;
        try (final Transaction tx = Transaction.openRoot()) {
            inserted = this.attachedInventory.insert(slot, resource, stack.getCount(), tx);
            if (!simulate && inserted > 0) {
                tx.commit();
                committed = true;
            }
        }
        if (committed && this.callback != null) {
            this.callback.accept(false);
        }
        final int remaining = stack.getCount() - inserted;
        return remaining <= 0 ? ItemStack.EMPTY : stack.copyWithCount(remaining);
    }

    @Override
    public int extractGeneral(final ItemInfoWrapper info, final int amountToExtract, final boolean simulate) {
        if (amountToExtract <= 0) {
            return 0;
        }
        int totalExtracted = 0;
        boolean committed = false;
        try (final Transaction tx = Transaction.openRoot()) {
            for (int i = 0; i < this.attachedInventory.size() && totalExtracted < amountToExtract; i++) {
                final ItemResource resource = this.attachedInventory.getResource(i);
                if (!resource.isEmpty() && resource.getItem() == info.type()) {
                    totalExtracted += this.attachedInventory.extract(i, resource, amountToExtract - totalExtracted, tx);
                }
            }
            if (!simulate && totalExtracted > 0) {
                tx.commit();
                committed = true;
            }
        }
        if (committed && this.callback != null) {
            this.callback.accept(true);
        }
        return totalExtracted;
    }

    @Override
    public ItemStack extractSlot(final int index, final int amountToExtract, final boolean simulate) {
        if (amountToExtract <= 0 || index < 0 || index >= this.attachedInventory.size()) {
            return ItemStack.EMPTY;
        }
        final ItemResource resource = this.attachedInventory.getResource(index);
        if (resource.isEmpty()) {
            return ItemStack.EMPTY;
        }
        final int extracted;
        boolean committed = false;
        try (final Transaction tx = Transaction.openRoot()) {
            extracted = this.attachedInventory.extract(index, resource, amountToExtract, tx);
            if (!simulate && extracted > 0) {
                tx.commit();
                committed = true;
            }
        }
        if (committed && this.callback != null) {
            this.callback.accept(true);
        }
        return extracted > 0 ? resource.toStack(extracted) : ItemStack.EMPTY;
    }

    @Override
    public int getContainerSize() {
        return this.attachedInventory.size();
    }

    @Override
    public int getMaxStackSize() {
        return this.attachedInventory.size() > 0 ? this.attachedInventory.getCapacityAsInt(0, ItemResource.EMPTY) : 64;
    }

    @Override
    public @NotNull ItemStack getItem(final int slot) {
        final ItemResource resource = this.attachedInventory.getResource(slot);
        final int amount = this.attachedInventory.getAmountAsInt(slot);
        return resource.isEmpty() || amount <= 0 ? ItemStack.EMPTY : resource.toStack(amount);
    }
}
