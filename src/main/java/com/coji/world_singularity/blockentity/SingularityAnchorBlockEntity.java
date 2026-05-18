package com.coji.world_singularity.blockentity;

import com.coji.world_singularity.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import org.jetbrains.annotations.Nullable;

public class SingularityAnchorBlockEntity extends BlockEntity {
    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    private String name = "Unnamed Anchor";

    public SingularityAnchorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SINGULARITY_ANCHOR.get(), pos, state);
    }

    public String getAnchorName() {
        return name;
    }

    public void setAnchorName(String name) {
        this.name = name == null || name.isBlank() ? "Unnamed Anchor" : name;
        setChanged();

        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putString("name", name);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        super.handleUpdateTag(tag, registries);

        if (tag.contains("name")) {
            name = tag.getString("name");
        }
    }
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("name", name);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        if (tag.contains("name")) {
            name = tag.getString("name");
        }
    }
}