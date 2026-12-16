package io.github.therookiecoder.snowyleavesplus;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public enum Snowiness implements StringRepresentable {
    none,
    low,
    medium,
    high,
    full;

    public static final EnumProperty<Snowiness> SNOWINESS =
        EnumProperty.create("snowiness", Snowiness.class);

    @Override
    public String getSerializedName() {
        return this.name();
    }

    /**
     * Increment snowiness by one.
     * Returns the same value if it is already at the maximum level
     * @return The current snowiness value increased by one
     */
    public Snowiness increaseSnowiness() {
        if (this.ordinal() + 1 < Snowiness.values().length) {
            return Snowiness.values()[this.ordinal() + 1];
        } else {
            return this;
        }
    }

    /**
     * Decrement snowiness by one.
     * Returns the same value if it is already at the minimum level
     * @return The current snowiness value decreased by one
     */
    public Snowiness decreaseSnowiness() {
        if (this.ordinal() > 0) {
            return Snowiness.values()[this.ordinal() - 1];
        } else {
            return this;
        }
    }
}
