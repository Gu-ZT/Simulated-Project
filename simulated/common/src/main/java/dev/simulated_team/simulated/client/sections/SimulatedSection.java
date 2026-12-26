package dev.simulated_team.simulated.client.sections;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.simulated_team.simulated.Simulated;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record SimulatedSection(int priority, Title title, Identifier sprite, boolean animateOnHover) implements Comparable<SimulatedSection> {
    private static final Identifier DEFAULT_BANNER = Simulated.path("default_banner");

    public static final Codec<SimulatedSection> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("priority").orElse(0).forGetter(SimulatedSection::priority),
            Title.CODEC.fieldOf("title").forGetter(SimulatedSection::title),
            Identifier.CODEC.fieldOf("sprite").orElse(DEFAULT_BANNER).forGetter(SimulatedSection::sprite),
            Codec.BOOL.fieldOf("only_animate_on_hover").orElse(false).forGetter(SimulatedSection::animateOnHover)
    ).apply(instance, SimulatedSection::new));

    @Override
    public int compareTo(@NotNull final SimulatedSection other) {
        return (int) Math.signum(this.priority() - other.priority());
    }

    public record Title(Component text, int color, Optional<Integer> secondaryColor, int background) {
        private static final Codec<Integer> HEX_COLOR_CODEC = Codec.STRING.comapFlatMap(str -> {
            final String hex = str.startsWith("#") ? str.substring(1) : str;
            try {
                if (hex.length() == 8) {
                    return DataResult.success((int) Long.parseLong(hex, 16));
                } else if (hex.length() == 6) {
                    return DataResult.success(0xFF000000 | Integer.parseInt(hex, 16));
                }
                return DataResult.error(() -> "Invalid hex color length: " + str);
            } catch (final NumberFormatException e) {
                return DataResult.error(() -> "Invalid hex color: " + str);
            }
        }, color -> String.format("#%08x", color));

        public static final Codec<Integer> COLOR_CODEC = Codec.withAlternative(ExtraCodecs.ARGB_COLOR_CODEC, HEX_COLOR_CODEC);
        public static final Codec<Title> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ComponentSerialization.CODEC.fieldOf("text").forGetter(Title::text),
            COLOR_CODEC.fieldOf("color").orElse(0xffffffff).forGetter(Title::color),
            COLOR_CODEC.optionalFieldOf("secondary_color").forGetter(Title::secondaryColor),
            COLOR_CODEC.fieldOf("background").orElse(0xaa000000).forGetter(Title::background)
        ).apply(instance, Title::new));

        public static int darken(final int argb, final float amount) {
            final float factor = Math.clamp(1.0f - amount, 0.0f, 1.0f);
            return ARGB.color(
                    ARGB.alpha(argb),
                    Math.round(ARGB.red(argb) * factor),
                    Math.round(ARGB.green(argb) * factor),
                    Math.round(ARGB.blue(argb) * factor)
            );
        }
    }
}
