package com.coji.world_singularity.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class SpatialShrinkerBlockItem extends BlockItem {

    public SpatialShrinkerBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.world_singularity.shrinker.use").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.world_singularity.shrinker.area").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.world_singularity.shrinker.paper").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.world_singularity.shrinker.warning").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.world_singularity.shrinker.parachute").withStyle(ChatFormatting.YELLOW));
    }
}