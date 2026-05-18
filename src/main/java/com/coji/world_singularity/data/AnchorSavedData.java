package com.coji.world_singularity.data;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class AnchorSavedData extends SavedData {
    private static final String DATA_NAME = "world_singularity_anchors";

    private final List<AnchorEntry> anchors = new ArrayList<>();

    public static AnchorSavedData get(ServerLevel level) {
        return level.getServer()
                .overworld()
                .getDataStorage()
                .computeIfAbsent(
                        new Factory<>(
                                AnchorSavedData::new,
                                AnchorSavedData::load,
                                null
                        ),
                        DATA_NAME
                );
    }

    public static AnchorSavedData load(CompoundTag tag, HolderLookup.Provider provider) {
        AnchorSavedData data = new AnchorSavedData();

        ListTag list = tag.getList("anchors", 10);

        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);

            data.anchors.add(new AnchorEntry(
                    ResourceLocation.parse(entry.getString("dimension")),
                    entry.getInt("x"),
                    entry.getInt("y"),
                    entry.getInt("z"),
                    entry.contains("name") ? entry.getString("name") : "???'s anchor"
            ));
        }

        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        ListTag list = new ListTag();

        for (AnchorEntry anchor : anchors) {
            CompoundTag entry = new CompoundTag();
            
            entry.putString("dimension", anchor.dimension().toString());
            entry.putInt("x", anchor.x());
            entry.putInt("y", anchor.y());
            entry.putInt("z", anchor.z());
            entry.putString("name", anchor.name());

            list.add(entry);
        }

        tag.put("anchors", list);
        return tag;
    }

    public void addAnchor(ResourceLocation dimension, BlockPos pos, String name) {
        AnchorEntry entry = new AnchorEntry(dimension, pos.getX(), pos.getY(), pos.getZ(), name);

        if (!anchors.contains(entry)) {
            anchors.add(entry);
            setDirty();
        }
    }

    public void renameAnchor(ResourceLocation dimension, BlockPos pos, String newName) {
        for (int i = 0; i < anchors.size(); i++) {
            AnchorEntry entry = anchors.get(i);

            if (entry.dimension().equals(dimension)
                    && entry.x() == pos.getX()
                    && entry.y() == pos.getY()
                    && entry.z() == pos.getZ()) {

                anchors.set(i, new AnchorEntry(
                        entry.dimension(),
                        entry.x(),
                        entry.y(),
                        entry.z(),
                        newName
                ));

                setDirty();
                return;
            }
        }
    }
    public void removeAnchor(ResourceLocation dimension, BlockPos pos) {
        Iterator<AnchorEntry> iterator = anchors.iterator();

        while (iterator.hasNext()) {
            AnchorEntry entry = iterator.next();

            if (entry.dimension().equals(dimension)
                    && entry.x() == pos.getX()
                    && entry.y() == pos.getY()
                    && entry.z() == pos.getZ()) {
                iterator.remove();
                setDirty();
                return;
            }
        }
    }
    public boolean removeAnchorAt(int index) {
        if (index < 0 || index >= anchors.size()) {
            return false;
        }

        anchors.remove(index);
        setDirty();
        return true;
    }

    public List<AnchorEntry> getAnchors() {
        return List.copyOf(anchors);
    }

    public record AnchorEntry(ResourceLocation dimension, int x, int y, int z, String name) {}
}