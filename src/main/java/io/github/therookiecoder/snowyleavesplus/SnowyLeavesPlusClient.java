package io.github.therookiecoder.snowyleavesplus;

import java.util.List;
import java.util.Set;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import static io.github.therookiecoder.snowyleavesplus.Snowiness.SNOWINESS;

public class SnowyLeavesPlusClient implements BlockTintSource {
    public static void register(BlockColors colors) {
        colors.register(List.of(new SnowyLeavesPlusClient()),
            Blocks.OAK_LEAVES, Blocks.SPRUCE_LEAVES, Blocks.BIRCH_LEAVES,
            Blocks.JUNGLE_LEAVES, Blocks.ACACIA_LEAVES, Blocks.DARK_OAK_LEAVES,
            Blocks.MANGROVE_LEAVES, Blocks.AZALEA_LEAVES, Blocks.FLOWERING_AZALEA_LEAVES);
    }

    @Override
    public int color(BlockState state) {
        return whiten(baseColor(state, FoliageColor.FOLIAGE_DEFAULT), state);
    }

    @Override
    public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        return whiten(baseColor(state, BiomeColors.getAverageFoliageColor(level, pos)), state);
    }

    private int baseColor(BlockState state, int foliage) {
        if (state.is(Blocks.BIRCH_LEAVES)) return FoliageColor.FOLIAGE_BIRCH;
        if (state.is(Blocks.SPRUCE_LEAVES)) return FoliageColor.FOLIAGE_EVERGREEN;
        if (state.is(Blocks.MANGROVE_LEAVES)) return FoliageColor.FOLIAGE_MANGROVE;
        return foliage;
    }

    @Override
    public Set<Property<?>> relevantProperties() {
        return Set.of(SNOWINESS);
    }

    private int whiten(int colour, BlockState state) {
        // Preserve upstream's maximum blend of four fifths white.
        double whiteness = (double) state.getValue(SNOWINESS).ordinal() / Snowiness.values().length;
        int red = colour >> 16 & 0xff;
        int green = colour >> 8 & 0xff;
        int blue = colour & 0xff;
        red += (0xff - red) * whiteness;
        green += (0xff - green) * whiteness;
        blue += (0xff - blue) * whiteness;
        return 0xff000000 | red << 16 | green << 8 | blue;
    }
}
