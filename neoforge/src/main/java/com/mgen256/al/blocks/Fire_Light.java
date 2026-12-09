package com.mgen256.al.blocks;

import java.util.Map;
import java.util.Optional;

import javax.annotation.Nullable;

import com.mgen256.al.AdditionalLightsNeoForge;
import com.mgen256.al.FireTypes;
import com.mgen256.al.PedestalTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class Fire_Light extends FireBase {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private static final Map<PedestalTypes, VoxelShape> LIGHT_SHAPES =
            LightFireShapeSpec.createShapeMap(coordinates -> Block.box(
                    coordinates[0], coordinates[1], coordinates[2],
                    coordinates[3], coordinates[4], coordinates[5]));

    public Fire_Light(PedestalTypes pedestalKey, String name) {
        super(
                pedestalKey,
                name,
                createLightProps(name));
        registerDefaultState(defaultBlockState().setValue(LIT, true));
    }

    private static Properties createLightProps(final String name) {
        return Properties.of()
                .instabreak()
                .noCollision()
                .mapColor(MapColor.SNOW)
                .sound(BlockSoundSets.WOOL)
                .lightLevel(state -> FireTypes.LIGHT.getLuminance(state.getValue(LIT)))
                .setId(AdditionalLightsNeoForge.createResourceKey(name));
    }

    @Override
    protected void createBlockStateDefinition(
            final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    private boolean shouldDelegateToPedestal(
            final BlockState lightState,
            final BlockState pedestalState) {
        return pedestalState.getBlock() instanceof Pedestal pedestal
                && LightFireBlockBreakSpec.shouldDelegate(
                        lightState.getValue(SUMMONED),
                        getPedestalKey(),
                        pedestal.getType(),
                        pedestal.isLightFireType(pedestalState));
    }

    public BlockPos resolveBreakTarget(final BlockGetter world, final BlockPos lightPos) {
        final BlockState lightState = world.getBlockState(lightPos);
        if (lightState.getBlock() != this) {
            return lightPos;
        }

        final BlockPos pedestalPos = lightPos.below();
        final BlockState pedestalState = world.getBlockState(pedestalPos);
        return shouldDelegateToPedestal(lightState, pedestalState) ? pedestalPos : lightPos;
    }

    @Override
    protected float getDestroyProgress(
            BlockState state,
            Player player,
            BlockGetter world,
            BlockPos pos) {
        final BlockPos pedestalPos = pos.below();
        final BlockState pedestalState = world.getBlockState(pedestalPos);
        if (shouldDelegateToPedestal(state, pedestalState)) {
            return pedestalState.getDestroyProgress(player, world, pedestalPos);
        }
        return super.getDestroyProgress(state, player, world, pos);
    }

    @Override
    protected Optional<ResourceKey<BlockSoundSet>> getSounds(final BlockState state) {
        return LightFireBlockBreakSpec.shouldUseSilentFallbackSound(
                        state.getValue(SUMMONED))
                ? Optional.empty()
                : super.getSounds(state);
    }

    @Override
    public Optional<ResourceKey<BlockSoundSet>> getSounds(
            final BlockState state,
            final LevelReader level,
            final BlockPos pos,
            @Nullable final Entity entity) {
        final BlockPos pedestalPos = pos.below();
        final BlockState pedestalState = level.getBlockState(pedestalPos);
        return entity != null && shouldDelegateToPedestal(state, pedestalState)
                ? pedestalState.getSoundsKey(level, pedestalPos, entity)
                : getSounds(state);
    }

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter world,
            BlockPos pos,
            CollisionContext context) {
        return LIGHT_SHAPES.get(getPedestalKey());
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
    }
}
