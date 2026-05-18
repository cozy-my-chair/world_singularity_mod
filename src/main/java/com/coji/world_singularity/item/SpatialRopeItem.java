package com.coji.world_singularity.item;

import com.coji.world_singularity.blockentity.SingularityAnchorBlockEntity;
import com.coji.world_singularity.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.portal.DimensionTransition;

import java.util.List;

public class SpatialRopeItem extends Item {

    public SpatialRopeItem(Properties properties) {
        super(properties);
    }

    private boolean teleportToAnchor(Level level, Player player, ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            player.sendSystemMessage(Component.translatable("message.world_singularity.rope_not_bound"));
            return false;
        }

        var tag = data.copyTag();

        if (!tag.contains("anchor_x") || !tag.contains("anchor_y") || !tag.contains("anchor_z") || !tag.contains("anchor_dimension")) {
            player.sendSystemMessage(Component.translatable("message.world_singularity.rope_not_bound"));
            return false;
        }

        ResourceLocation dimensionId = ResourceLocation.parse(tag.getString("anchor_dimension"));
        ResourceKey<Level> targetDimension =
                ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, dimensionId);

        ServerLevel targetLevel = level.getServer().getLevel(targetDimension);
        if (targetLevel == null) {
            player.sendSystemMessage(Component.translatable("message.world_singularity.rope_cant_find_dim"));
            return false;
        }

        BlockPos anchorPos = new BlockPos(
                tag.getInt("anchor_x"),
                tag.getInt("anchor_y"),
                tag.getInt("anchor_z")
        );

        if (!targetLevel.getBlockState(anchorPos).is(ModBlocks.SINGULARITY_ANCHOR.get())) {
            player.sendSystemMessage(Component.translatable("message.world_singularity.rope_missing_anchor"));
            return false;
        }

        player.changeDimension(new DimensionTransition(
                targetLevel,
                new net.minecraft.world.phys.Vec3(
                        anchorPos.getX() + 0.5,
                        anchorPos.getY() + 1.0,
                        anchorPos.getZ() + 0.5
                ),
                net.minecraft.world.phys.Vec3.ZERO,
                player.getYRot(),
                player.getXRot(),
                false,
                DimensionTransition.DO_NOTHING
        ));

        player.setDeltaMovement(0, 0, 0);

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide) {
            return InteractionResultHolder.pass(stack);
        }

        return teleportToAnchor(level, player, stack)
                ? InteractionResultHolder.success(stack)
                : InteractionResultHolder.fail(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        BlockPos clickedPos = context.getClickedPos();

        if (player == null) return InteractionResult.PASS;

        if (player.isShiftKeyDown()) {
            if (level.isClientSide) return InteractionResult.SUCCESS;

            return teleportToAnchor(level, player, stack)
                    ? InteractionResult.SUCCESS
                    : InteractionResult.FAIL;
        }

        if (level.getBlockState(clickedPos).is(ModBlocks.SINGULARITY_ANCHOR.get())) {
            if (level.isClientSide) return InteractionResult.SUCCESS;

            String anchorName = level.dimension().location()
                    + " @ "
                    + clickedPos.getX() + ", "
                    + clickedPos.getY() + ", "
                    + clickedPos.getZ();

            BlockEntity be = level.getBlockEntity(clickedPos);
            if (be instanceof SingularityAnchorBlockEntity anchor) {
                anchorName = anchor.getAnchorName();
            }

            String finalAnchorName = anchorName;

            CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);

            data = data.update(tag -> {
                tag.putInt("anchor_x", clickedPos.getX());
                tag.putInt("anchor_y", clickedPos.getY());
                tag.putInt("anchor_z", clickedPos.getZ());
                tag.putString("anchor_dimension", level.dimension().location().toString());
                tag.putString("anchor_name", finalAnchorName);
            });

            stack.set(DataComponents.CUSTOM_DATA, data);
            stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);

            player.sendSystemMessage(Component.translatable(
                    "message.world_singularity.rope_bound",
                    finalAnchorName
            ));

            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);

        if (data == null) {
            tooltip.add(Component.translatable(
                    "tooltip.world_singularity.spatial_rope.bind"
            ).withStyle(ChatFormatting.GRAY));
            return;
        }

        var tag = data.copyTag();

        boolean bound = tag.contains("anchor_x")
                && tag.contains("anchor_y")
                && tag.contains("anchor_z")
                && tag.contains("anchor_dimension");

        if (!bound) {
            tooltip.add(Component.translatable(
                    "tooltip.world_singularity.spatial_rope.bind"
            ).withStyle(ChatFormatting.GRAY));
            return;
        }

        tooltip.add(Component.translatable(
                "tooltip.world_singularity.spatial_rope.teleport"
        ).withStyle(ChatFormatting.GRAY));

        if (tag.contains("anchor_name")) {
            tooltip.add(Component.translatable(
                    "tooltip.world_singularity.spatial_rope.bound_name",
                    tag.getString("anchor_name")
            ).withStyle(ChatFormatting.DARK_GRAY));
        }

        tooltip.add(Component.translatable(
                "tooltip.world_singularity.spatial_rope.bound_pos",
                tag.getInt("anchor_x"),
                tag.getInt("anchor_y"),
                tag.getInt("anchor_z")
        ).withStyle(ChatFormatting.DARK_GRAY));

        tooltip.add(Component.translatable(
                "tooltip.world_singularity.spatial_rope.bound_dimension",
                tag.getString("anchor_dimension")
        ).withStyle(ChatFormatting.DARK_GRAY));
    }
}