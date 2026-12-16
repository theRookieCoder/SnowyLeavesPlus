package io.github.therookiecoder.snowyleavesplus.test;

import io.github.therookiecoder.snowyleavesplus.Snowiness;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.gamerules.GameRules;
import static io.github.therookiecoder.snowyleavesplus.Snowiness.SNOWINESS;
import static io.github.therookiecoder.snowyleavesplus.test.SnowinessTest.check;

public class LeavesClientTest implements FabricClientGameTest {
    private static final BlockPos POS = new BlockPos(0, 5, 0);
    @Override
    public void runTest(ClientGameTestContext context) {
        TestWorldSave save;
        try (var sp = context.worldBuilder().create()) {
            save = sp.getWorldSave();
            sp.getServer().runOnServer(server -> {
                server.overworld().getGameRules().set(GameRules.RANDOM_TICK_SPEED, 0, server);
                for (int leaf = 0; leaf < SnowinessTest.LEAVES.length; leaf++) {
                    for (Snowiness snow : Snowiness.values()) {
                        var state = SnowinessTest.LEAVES[leaf].defaultBlockState()
                            .setValue(LeavesBlock.PERSISTENT, true).setValue(SNOWINESS, snow);
                        server.overworld().setBlockAndUpdate(new BlockPos(leaf, 10 + snow.ordinal(), -5), state);
                    }
                }
            });
            sp.getServer().runCommand("fill -6 3 -2 6 3 12 minecraft:stone");
            sp.getServer().runCommand("fill -5 4 0 -1 7 0 minecraft:oak_leaves[persistent=true,snowiness=none]");
            sp.getServer().runCommand("fill 1 4 0 5 7 0 minecraft:oak_leaves[persistent=true,snowiness=full]");
            sp.getServer().runCommand("setblock 0 5 0 minecraft:oak_leaves[persistent=true,snowiness=medium]");
            sp.getServer().runCommand("gamemode creative @a");
            sp.getServer().runCommand("tp @a 0 4 9 180 0");
            context.runOnClient(client -> {
                client.player.setPos(0,4,9);
                client.player.setYRot(180);
                client.player.setXRot(0);

                var colors = client.getBlockColors();
                var fixedLeaves = new net.minecraft.world.level.block.Block[]{
                    Blocks.MANGROVE_LEAVES, Blocks.BIRCH_LEAVES, Blocks.SPRUCE_LEAVES};
                int[] expectedColors = {0xff92c648, 0xff80a755, 0xff619961};
                for (int i = 0; i < fixedLeaves.length; i++) {
                    var state = fixedLeaves[i].defaultBlockState();
                    var tint = colors.getTintSource(state, 0);
                    check(tint.color(state) == expectedColors[i], "Exact base tint " + fixedLeaves[i]);
                    check(tint.colorInWorld(state, client.level, POS) == expectedColors[i],
                        "Exact world base tint " + fixedLeaves[i]);
                }
                for (var block : new net.minecraft.world.level.block.Block[]{Blocks.OAK_LEAVES, Blocks.SPRUCE_LEAVES,
                    Blocks.BIRCH_LEAVES, Blocks.JUNGLE_LEAVES, Blocks.ACACIA_LEAVES, Blocks.DARK_OAK_LEAVES,
                    Blocks.MANGROVE_LEAVES, Blocks.AZALEA_LEAVES, Blocks.FLOWERING_AZALEA_LEAVES}) {
                    var normal = block.defaultBlockState();
                    var snowy = normal.setValue(SNOWINESS, Snowiness.full);
                    var tint = colors.getTintSource(normal, 0);
                    check(tint != null && tint.relevantProperties().contains(SNOWINESS), "Snowiness must affect tint caching " + block);
                    int a = tint.colorInWorld(normal, client.level, POS);
                    int b = tint.colorInWorld(snowy, client.level, POS);
                    check((b >> 16 & 255) > (a >> 16 & 255) && (b & 255) > (a & 255), "Snow must whiten leaf tint " + block);
                    check((b >>> 24) == 255, "Tint must be opaque");
                }
            });
            sp.getConnection().waitForChunksRender();
            context.waitTicks(10);
            context.takeScreenshot("normal-and-snowy-leaves");
        }
        try (var sp = save.open()) {
            sp.getServer().runOnServer(server -> check(server.overworld().getBlockState(POS).getValue(SNOWINESS) == Snowiness.medium,
                "Snowiness must survive saving and reopening the world"));
            sp.getServer().runOnServer(server -> {
                for (int leaf = 0; leaf < SnowinessTest.LEAVES.length; leaf++) {
                    for (Snowiness snow : Snowiness.values()) {
                        var state = server.overworld().getBlockState(new BlockPos(leaf, 10 + snow.ordinal(), -5));
                        check(state.is(SnowinessTest.LEAVES[leaf]) && state.getValue(SNOWINESS) == snow,
                            "Saved leaf state must survive reload: " + leaf + " " + snow);
                    }
                }
            });
        }
    }
}
