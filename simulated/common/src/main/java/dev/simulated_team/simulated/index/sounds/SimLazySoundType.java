package dev.simulated_team.simulated.index.sounds;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

import java.util.function.Supplier;

public class SimLazySoundType {

    private final float volume;
    private final float pitch;
    private final LazySupplier<SoundEvent> lazyBreak;
    private final LazySupplier<SoundEvent> lazyStep;
    private final LazySupplier<SoundEvent> lazyPlace;
    private final LazySupplier<SoundEvent> lazyHit;
    private final LazySupplier<SoundEvent> lazyFall;

    public SimLazySoundType(final float volume, final float pitch, final Supplier<SoundEvent> lazyBreak, final Supplier<SoundEvent> lazyStep, final Supplier<SoundEvent> lazyPlace, final Supplier<SoundEvent> lazyHit, final Supplier<SoundEvent> lazyFall) {
        this.volume = volume;
        this.pitch = pitch;
        this.lazyBreak = LazySupplier.of(lazyBreak);
        this.lazyStep = LazySupplier.of(lazyStep);
        this.lazyPlace = LazySupplier.of(lazyPlace);
        this.lazyHit = LazySupplier.of(lazyHit);
        this.lazyFall = LazySupplier.of(lazyFall);
    }

    public BlockSoundSet toBlockSoundSet() {
        return new BlockSoundSet(
                this.volume,
                this.pitch,
                Holder.direct(this.getBreakSound()),
                Holder.direct(this.getStepSound()),
                Holder.direct(this.getPlaceSound()),
                Holder.direct(this.getHitSound()),
                Holder.direct(this.getFallSound())
        );
    }

    public SoundEvent getBreakSound() {
        return this.lazyBreak.cast();
    }

    public SoundEvent getStepSound() {
        return this.lazyStep.cast();
    }

    public SoundEvent getPlaceSound() {
        return this.lazyPlace.cast();
    }

    public SoundEvent getHitSound() {
        return this.lazyHit.cast();
    }

    public SoundEvent getFallSound() {
        return this.lazyFall.cast();
    }

    /**
     * Custom implementation of a lazy supplier, that is only called once
     *
     * @param <T> The lazy type
     */
    public static class LazySupplier<T> {

        T nullableLazy;

        Supplier<T> lazyGetter;

        public static <T> LazySupplier<T> of(final Supplier<T> getter) {
            return new LazySupplier<>(getter);
        }

        public LazySupplier(final Supplier<T> getter) {
            this.lazyGetter = getter;
        }

        public T cast() {
            if (this.nullableLazy == null) {
                this.nullableLazy = this.lazyGetter.get();
            }

            return this.nullableLazy;
        }
    }

}
