package com.coji.world_singularity.registry;

import com.coji.world_singularity.WorldSingularity;
import com.coji.world_singularity.blockentity.SingularityAnchorBlockEntity;
import com.coji.world_singularity.blockentity.SpatialShrinkerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, WorldSingularity.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SpatialShrinkerBlockEntity>> SPATIAL_SHRINKER =
            BLOCK_ENTITIES.register("spatial_shrinker",
                    () -> BlockEntityType.Builder.of(
                            SpatialShrinkerBlockEntity::new,
                            ModBlocks.SPATIAL_SHRINKER.get()
                    ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SingularityAnchorBlockEntity>> SINGULARITY_ANCHOR =
            BLOCK_ENTITIES.register("singularity_anchor",
                    () -> BlockEntityType.Builder.of(
                            SingularityAnchorBlockEntity::new,
                            ModBlocks.SINGULARITY_ANCHOR.get()
                    ).build(null));
}