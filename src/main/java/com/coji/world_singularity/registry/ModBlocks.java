package com.coji.world_singularity.registry;

import com.coji.world_singularity.WorldSingularity;
import com.coji.world_singularity.block.SingularityAnchorBlock;
import com.coji.world_singularity.block.SingularityScannerBlock;
import com.coji.world_singularity.block.SpatialShrinkerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(WorldSingularity.MODID);

    private static BlockBehaviour.Properties machineProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(2.0F, 1200.0F)
                .requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<Block> SPATIAL_SHRINKER =
            BLOCKS.register("spatial_shrinker",
                    () -> new SpatialShrinkerBlock(machineProperties()));

    public static final DeferredBlock<Block> SINGULARITY_SCANNER =
            BLOCKS.register("singularity_scanner",
                    () -> new SingularityScannerBlock(machineProperties()));

    public static final DeferredBlock<Block> SINGULARITY_ANCHOR =
            BLOCKS.register("singularity_anchor",
                    () -> new SingularityAnchorBlock(machineProperties()));
}