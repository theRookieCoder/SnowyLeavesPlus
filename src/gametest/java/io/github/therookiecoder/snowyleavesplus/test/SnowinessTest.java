package io.github.therookiecoder.snowyleavesplus.test;

import io.github.therookiecoder.snowyleavesplus.Snowiness;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import static io.github.therookiecoder.snowyleavesplus.Snowiness.SNOWINESS;

public class SnowinessTest {
    public static final Block[] LEAVES = {Blocks.OAK_LEAVES, Blocks.SPRUCE_LEAVES, Blocks.BIRCH_LEAVES,
        Blocks.JUNGLE_LEAVES, Blocks.ACACIA_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.MANGROVE_LEAVES,
        Blocks.AZALEA_LEAVES, Blocks.FLOWERING_AZALEA_LEAVES, Blocks.CHERRY_LEAVES, Blocks.PALE_OAK_LEAVES,
        Blocks.RED_POPLAR_LEAVES, Blocks.ORANGE_POPLAR_LEAVES, Blocks.YELLOW_POPLAR_LEAVES};

    public static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void fillBiome(ServerLevel level, BlockPos pos, String biome) {
        BlockPos a = pos.offset(-4, -4, -4), b = pos.offset(4, 4, 4);
        level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack(),
            "fillbiome " + a.getX()+" "+a.getY()+" "+a.getZ()+" "+b.getX()+" "+b.getY()+" "+b.getZ()+" "+biome);
    }

    public static void tick(ServerLevel level, BlockPos pos) {
        level.getBlockState(pos).randomTick(level, pos, level.getRandom());
    }

    @GameTest(skyAccess = true, maxTicks = 100)
    public void accumulationAndThaw(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 20, 1));
        fillBiome(level, pos, "minecraft:snowy_plains");

        level.getServer().setWeatherParameters(0, 6000, true, false);
        level.setRainLevel(1);
        level.setBlockAndUpdate(pos, Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        helper.runAfterDelay(10, () -> {
            for (Block block : LEAVES) {
                check(block.defaultBlockState().hasProperty(SNOWINESS), "Missing snowiness on " + block);
                check(block.defaultBlockState().getValue(SNOWINESS) == Snowiness.none, "Default must be none");
                BlockState state = block.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
                check(state.isRandomlyTicking(), "Persistent leaves must randomly tick");
                level.setBlockAndUpdate(pos, state);
                for (int i = 1; i <= 6; i++) {
                    tick(level, pos);
                    check(level.getBlockState(pos).getValue(SNOWINESS).ordinal() == Math.min(i,4), "Snow accumulation " + block);
                }
                level.setRainLevel(0);
                for (int i = 3; i >= -1; i--) {
                    tick(level, pos);
                    check(level.getBlockState(pos).getValue(SNOWINESS).ordinal() == Math.max(i,0), "Thaw " + block);
                }
                level.setRainLevel(1);
            }
            fillBiome(level, pos, "minecraft:plains");
            level.setBlockAndUpdate(pos, Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
            tick(level, pos);
            check(level.getBlockState(pos).getValue(SNOWINESS) == Snowiness.none, "Warm rain must not accumulate snow");
            helper.succeed();
        });
    }
}
