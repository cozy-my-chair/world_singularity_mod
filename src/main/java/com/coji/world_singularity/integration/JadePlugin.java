package com.coji.world_singularity.integration;

import com.coji.world_singularity.block.SingularityAnchorBlock;
import com.coji.world_singularity.blockentity.SingularityAnchorBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.ITooltip;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;
import com.coji.world_singularity.block.SpatialShrinkerBlock;
import com.coji.world_singularity.blockentity.SpatialShrinkerBlockEntity;

@WailaPlugin
public class JadePlugin implements IWailaPlugin {

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(
                AnchorComponentProvider.INSTANCE,
                SingularityAnchorBlock.class
        );

        registration.registerBlockComponent(
                ShrinkerComponentProvider.INSTANCE,
                SpatialShrinkerBlock.class
        );
    }

    enum AnchorComponentProvider implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            if (accessor.getBlockEntity() instanceof SingularityAnchorBlockEntity anchor) {
                tooltip.add(Component.literal("Name: " + anchor.getAnchorName()));
            }
        }

        @Override
        public ResourceLocation getUid() {
            return ResourceLocation.fromNamespaceAndPath("world_singularity", "anchor");
        }
    }
    enum ShrinkerComponentProvider implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            if (accessor.getBlockEntity() instanceof SpatialShrinkerBlockEntity shrinker) {
                if (shrinker.getItem().isEmpty()) {
                    tooltip.add(Component.literal("Stored: Empty"));
                } else {
                    tooltip.add(Component.literal("Stored: " + shrinker.getItem().getHoverName().getString()));
                }
            }
        }

        @Override
        public ResourceLocation getUid() {
            return ResourceLocation.fromNamespaceAndPath("world_singularity", "spatial_shrinker");
        }
    }
}