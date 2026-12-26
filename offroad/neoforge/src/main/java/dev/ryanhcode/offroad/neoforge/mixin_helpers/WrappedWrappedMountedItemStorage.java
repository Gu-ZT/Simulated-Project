package dev.ryanhcode.offroad.neoforge.mixin_helpers;

import com.simibubi.create.content.contraptions.Contraption;
import dev.ryanhcode.offroad.content.blocks.borehead_bearing.BoreheadAttachedStorage;
import dev.ryanhcode.offroad.content.contraptions.borehead_contraption.BoreheadBearingContraption;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.lang.ref.WeakReference;

public class WrappedWrappedMountedItemStorage implements ResourceHandler<ItemResource> {

    private final WeakReference<Contraption> associatedContraption;
    private final ResourceHandler<ItemResource> wrappedInv;
    private final SnapshotJournal<Boolean> unstallJournal = new SnapshotJournal<>() {
        @Override
        protected Boolean createSnapshot() {
            return Boolean.FALSE;
        }

        @Override
        protected void revertToSnapshot(final Boolean snapshot) {
        }

        @Override
        protected void onRootCommit(final Boolean originalState) {
            final Contraption contraption = WrappedWrappedMountedItemStorage.this.associatedContraption.get();
            if (contraption instanceof final BoreheadBearingContraption bce) {
                ((BoreheadAttachedStorage) bce.getStorage()).invokeUnstall();
            }
        }
    };

    public WrappedWrappedMountedItemStorage(final WeakReference<Contraption> associatedContraption, final ResourceHandler<ItemResource> wrappedInv) {
        this.associatedContraption = associatedContraption;
        this.wrappedInv = wrappedInv;
    }

    @Override
    public int size() {
        return this.wrappedInv.size();
    }

    @Override
    public ItemResource getResource(final int index) {
        return this.wrappedInv.getResource(index);
    }

    @Override
    public long getAmountAsLong(final int index) {
        return this.wrappedInv.getAmountAsLong(index);
    }

    @Override
    public long getCapacityAsLong(final int index, final ItemResource resource) {
        return this.wrappedInv.getCapacityAsLong(index, resource);
    }

    @Override
    public boolean isValid(final int index, final ItemResource resource) {
        return this.wrappedInv.isValid(index, resource);
    }

    @Override
    public int insert(final int index, final ItemResource resource, final int amount, final TransactionContext transaction) {
        return this.wrappedInv.insert(index, resource, amount, transaction);
    }

    @Override
    public int insert(final ItemResource resource, final int amount, final TransactionContext transaction) {
        return this.wrappedInv.insert(resource, amount, transaction);
    }

    @Override
    public int extract(final int index, final ItemResource resource, final int amount, final TransactionContext transaction) {
        final int extracted = this.wrappedInv.extract(index, resource, amount, transaction);
        if (extracted > 0) {
            this.unstallJournal.updateSnapshots(transaction);
        }
        return extracted;
    }

    @Override
    public int extract(final ItemResource resource, final int amount, final TransactionContext transaction) {
        final int extracted = this.wrappedInv.extract(resource, amount, transaction);
        if (extracted > 0) {
            this.unstallJournal.updateSnapshots(transaction);
        }
        return extracted;
    }
}
