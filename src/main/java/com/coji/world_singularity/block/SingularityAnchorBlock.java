package com.coji.world_singularity.block;

import com.coji.world_singularity.blockentity.SingularityAnchorBlockEntity;
import com.coji.world_singularity.client.AnchorRenameScreen;
import com.coji.world_singularity.data.AnchorSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class SingularityAnchorBlock extends Block implements EntityBlock {

    public SingularityAnchorBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SingularityAnchorBlockEntity(pos, state);
    }
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                            @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);

        if (level.isClientSide) return;

        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof SingularityAnchorBlockEntity anchor) {
            String defaultName = level.dimension().location()
                    + " @ "
                    + pos.getX() + ", "
                    + pos.getY() + ", "
                    + pos.getZ();

            anchor.setAnchorName(defaultName);
        }
    }
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);

        if (level.isClientSide) return;
        if (!(level instanceof ServerLevel serverLevel)) return;
        if (oldState.is(state.getBlock())) return;
        String defaultName = level.dimension().location()
                + " @ "
                + pos.getX() + ", "
                + pos.getY() + ", "
                + pos.getZ();

        AnchorSavedData.get(serverLevel).addAnchor(level.dimension().location(), pos, defaultName);
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof SingularityAnchorBlockEntity anchor) {
            anchor.setAnchorName(defaultName);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide && level instanceof ServerLevel serverLevel && !state.is(newState.getBlock())) {
            AnchorSavedData.get(serverLevel).removeAnchor(level.dimension().location(), pos);
        }

        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                            Player player, BlockHitResult hit) {
        if (player.getMainHandItem().is(com.coji.world_singularity.registry.ModItems.SPATIAL_ROPE.get())
                || player.getOffhandItem().is(com.coji.world_singularity.registry.ModItems.SPATIAL_ROPE.get())) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            String currentName = level.dimension().location()
                    + " @ "
                    + pos.getX() + ", "
                    + pos.getY() + ", "
                    + pos.getZ();

            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof SingularityAnchorBlockEntity anchor) {
                currentName = anchor.getAnchorName();
            }

            AnchorRenameScreen.open(pos, currentName);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.SUCCESS;
    }
}