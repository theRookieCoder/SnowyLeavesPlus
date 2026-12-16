package io.github.therookiecoder.snowyleavesplus.mixin;

import io.github.therookiecoder.snowyleavesplus.Snowiness;
import java.util.Optional;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.MangroveLeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static io.github.therookiecoder.snowyleavesplus.Snowiness.SNOWINESS;


@Mixin(Block.class)
interface BlockInvoker {
    @Invoker("registerDefaultState")
    void invokeSetDefaultState(BlockState state);
}

@Mixin(LeavesBlock.class)
public abstract class LeavesBlockMixin {
    @Unique
    boolean shouldModify() {
        return this.getClass().equals(LeavesBlock.class)
            || this.getClass().equals(TintedParticleLeavesBlock.class)
            || this.getClass().equals(UntintedParticleLeavesBlock.class)
            || this.getClass().equals(MangroveLeavesBlock.class);
    }

    // Add the snowiness property to leaf blocks
    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void appendPropertiesInject(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
        if (!shouldModify()) return;
        builder.add(SNOWINESS);
    }

    // Set the default snowiness to none
    @Inject(method = "<init>", at = @At("TAIL"))
    private void initInject(Optional<AmbientLeavesBlockSoundPlayer> ambientSound, BlockBehaviour.Properties settings, CallbackInfo ci) {
        if (!shouldModify()) return;
        ((BlockInvoker) this)
            .invokeSetDefaultState(
                ((Block) (Object) this)
                    .defaultBlockState().setValue(
                        SNOWINESS,
                        Snowiness.none
                    )
            );
    }

    // Always randomly tick appropriate blocks
    @Inject(method = "isRandomlyTicking", at = @At("RETURN"), cancellable = true)
    private void hasRandomTicksInject(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (shouldModify()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "randomTick", at = @At("HEAD"))
    private void randomTickInject(
        BlockState state,
        ServerLevel world,
        BlockPos pos,
        RandomSource random,
        CallbackInfo ci
    ) {
        if (!shouldModify()) return;

        if (
            // If it's 'raining'
            world.isRaining()
                // And the block is in a snowy biome
                && world.getBiome(pos).value().getPrecipitationAt(pos, world.getSeaLevel()) == Biome.Precipitation.SNOW
                // And the block is (somewhat) exposed to the sky
                && world.getBrightness(LightLayer.SKY, pos) > 10
        ) {
            // Make it more snowy
            world.setBlockAndUpdate(pos, state.setValue(SNOWINESS, state.getValue(SNOWINESS).increaseSnowiness()));
        } else {
            // Else make it less snowy
            world.setBlockAndUpdate(pos, state.setValue(SNOWINESS, state.getValue(SNOWINESS).decreaseSnowiness()));
        }
    }
}
