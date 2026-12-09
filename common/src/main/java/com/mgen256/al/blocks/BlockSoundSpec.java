package com.mgen256.al.blocks;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public final class BlockSoundSpec {
    private BlockSoundSpec() {
    }

    public static Properties withMaterialSound(Properties properties, Block material) {
        return material.defaultBlockState().getSounds()
                .map(properties::sound)
                .orElseGet(properties::noSound);
    }
}
