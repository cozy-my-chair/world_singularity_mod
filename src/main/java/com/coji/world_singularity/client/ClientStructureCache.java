package com.coji.world_singularity.client;

import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class ClientStructureCache {
    public static final List<ResourceLocation> STRUCTURES = new ArrayList<>();

    public static void setStructures(List<ResourceLocation> structures) {
        STRUCTURES.clear();
        STRUCTURES.addAll(structures);
    }
}