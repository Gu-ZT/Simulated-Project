package dev.ryanhcode.offroad.neoforge.service;

import com.simibubi.create.api.contraption.storage.item.MountedItemStorageWrapper;
import com.simibubi.create.content.contraptions.MountedStorageManager;
import dev.ryanhcode.offroad.content.blocks.borehead_bearing.BoreheadAttachedStorage;
import dev.ryanhcode.offroad.content.blocks.borehead_bearing.BoreheadBearingBlockEntity;
import dev.ryanhcode.offroad.service.OffroadMountedStorageService;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.NotNull;

import java.lang.ref.WeakReference;

public class NeoForgeOffroadMountedStorageService implements OffroadMountedStorageService {

    @Override
    @SuppressWarnings("unchecked")
    public <T extends MountedStorageManager & BoreheadAttachedStorage> T getSidedBoreheadContraptionMountedStorage() {
        return (T) new NeoforgeBoreheadBearingMountedStorage();
    }

    public static class NeoforgeBoreheadBearingMountedStorage extends MountedStorageManager implements BoreheadAttachedStorage {

        public WeakReference<BoreheadBearingBlockEntity> attachedBoreheadBearing = new WeakReference<>(null);

        private boolean insertAllowed;

        @Override
        public void initialize() {
            super.initialize();

            this.items = new NeoForgeBoreheadInvWrapper(this.items);
            this.allItems = this.items;
            if (this.fuelItems != null) {
                this.fuelItems = new NeoForgeBoreheadInvWrapper(this.fuelItems);
            }
        }

        @Override
        public void attachBlockEntity(final BoreheadBearingBlockEntity be) {
            this.attachedBoreheadBearing = new WeakReference<>(be);
        }

        @Override
        public void setInsertAllowed(final boolean insertionAllowed) {
            this.insertAllowed = insertionAllowed;
        }

        @Override
        public void invokeUnstall() {
            final BoreheadBearingBlockEntity bbe = this.attachedBoreheadBearing.get();
            if (bbe != null) {
                bbe.startUnstalling();
            }
        }

        class NeoForgeBoreheadInvWrapper extends MountedItemStorageWrapper {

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
                    NeoforgeBoreheadBearingMountedStorage.this.invokeUnstall();
                }
            };

            NeoForgeBoreheadInvWrapper(final MountedItemStorageWrapper wrapped) {
                super(wrapped.storages);
            }

            @Override
            public int insert(final int index, final ItemResource resource, final int amount, final TransactionContext transaction) {
                if (NeoforgeBoreheadBearingMountedStorage.this.insertAllowed) {
                    return super.insert(index, resource, amount, transaction);
                }
                return 0;
            }

            @Override
            public int insert(final ItemResource resource, final int amount, final TransactionContext transaction) {
                if (NeoforgeBoreheadBearingMountedStorage.this.insertAllowed) {
                    return super.insert(resource, amount, transaction);
                }
                return 0;
            }

            @Override
            public int extract(final int index, final ItemResource resource, final int amount, final TransactionContext transaction) {
                final BoreheadBearingBlockEntity bbe = NeoforgeBoreheadBearingMountedStorage.this.attachedBoreheadBearing.get();
                if (bbe != null) {
                    final int extracted = super.extract(index, resource, amount, transaction);
                    if (extracted > 0) {
                        this.unstallJournal.updateSnapshots(transaction);
                        return extracted;
                    }
                }
                return 0;
            }

            @Override
            public int extract(final ItemResource resource, final int amount, final TransactionContext transaction) {
                final BoreheadBearingBlockEntity bbe = NeoforgeBoreheadBearingMountedStorage.this.attachedBoreheadBearing.get();
                if (bbe != null) {
                    final int extracted = super.extract(resource, amount, transaction);
                    if (extracted > 0) {
                        this.unstallJournal.updateSnapshots(transaction);
                        return extracted;
                    }
                }
                return 0;
            }

            @Override
            public @NotNull ItemStack insertItem(final int slot, final @NotNull ItemStack stack, final boolean simulate) {
                if (NeoforgeBoreheadBearingMountedStorage.this.insertAllowed) {
                    return super.insertItem(slot, stack, simulate);
                } else {
                    return stack;
                }
            }

            @Override
            public @NotNull ItemStack extractItem(final int slot, final int amount, final boolean simulate) {
                final BoreheadBearingBlockEntity bbe = NeoforgeBoreheadBearingMountedStorage.this.attachedBoreheadBearing.get();
                if (bbe != null) {
                    return super.extractItem(slot, amount, simulate);
                }
                return ItemStack.EMPTY;
            }

            @Override
            public void setStackInSlot(final int slot, final @NotNull ItemStack stack) {
                super.setStackInSlot(slot, stack);
            }
        }
    }
}
