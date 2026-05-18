package com.coji.world_singularity.blockentity;

import com.coji.world_singularity.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import org.jetbrains.annotations.Nullable;


public class SpatialShrinkerBlockEntity extends BlockEntity {

    private ItemStack stored = ItemStack.EMPTY;

    public SpatialShrinkerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPATIAL_SHRINKER.get(), pos, state);
    }

    public boolean isEmpty() {
        return stored.isEmpty();
    }

    public void setItem(ItemStack stack) {
        stored = stack.copyWithCount(1);
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public ItemStack removeItem() {
        ItemStack out = stored;
        stored = ItemStack.EMPTY;
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
        return out;
    }

    public ItemStack getItem() {
        return stored;
    }
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        if (!stored.isEmpty()) {
            tag.put("stored", stored.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        if (tag.contains("stored")) {
            stored = ItemStack.parseOptional(registries, tag.getCompound("stored"));
        } else {
            stored = ItemStack.EMPTY;
        }
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);

        if (!stored.isEmpty()) {
            tag.put("stored", stored.save(registries));
        } else {
            tag.putBoolean("empty", true);
        }

        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        super.handleUpdateTag(tag, registries);

        if (tag.getBoolean("empty")) {
            stored = ItemStack.EMPTY;
            return;
        }

        if (tag.contains("stored")) {
            stored = ItemStack.parseOptional(registries, tag.getCompound("stored"));
        } else {
            stored = ItemStack.EMPTY;
        }
    }
}