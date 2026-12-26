package dev.simulated_team.simulated.multiloader.energy;

import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class SingleBatteryWrapper implements EnergyHandler {
    private final SingleBattery battery;
    private final SnapshotJournal<Integer> journal = new SnapshotJournal<>() {
        @Override
        protected Integer createSnapshot() {
            return battery.getEnergy();
        }

        @Override
        protected void revertToSnapshot(final Integer snapshot) {
            battery.setEnergy(snapshot);
        }
    };

    public SingleBatteryWrapper(final SingleBattery battery) {
        this.battery = battery;
    }

    @Override
    public long getAmountAsLong() {
        return this.battery.getEnergy();
    }

    @Override
    public long getCapacityAsLong() {
        return this.battery.maxEnergy;
    }

    @Override
    public int insert(final int amount, final TransactionContext transaction) {
        if (!this.battery.canReceive() || amount <= 0) {
            return 0;
        }
        this.journal.updateSnapshots(transaction);
        return this.battery.receiveEnergy(amount, false);
    }

    @Override
    public int extract(final int amount, final TransactionContext transaction) {
        if (!this.battery.canExtract() || amount <= 0) {
            return 0;
        }
        this.journal.updateSnapshots(transaction);
        return this.battery.extractEnergy(amount, false);
    }
}
