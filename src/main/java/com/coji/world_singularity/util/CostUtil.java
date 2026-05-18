package com.coji.world_singularity.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.ArrayList;
import java.util.List;

public class CostUtil {

    public static List<Cost> parseCostList(List<? extends String> list) {
        List<Cost> result = new ArrayList<>();

        for (String entry : list) {
            String[] parts = entry.split("\\*");
            if (parts.length != 2) continue;

            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(parts[0]));
            int count = Integer.parseInt(parts[1]);

            result.add(new Cost(item, count));
        }

        return result;
    }

    public static List<Cost> getCostsForStructure(String structureId) {
        List<Cost> costs = parseException(structureId, com.coji.world_singularity.config.ModConfig.EXCEPTION_COSTS.get());

        if (costs == null && com.coji.world_singularity.config.ModConfig.USE_DEFAULT_COST.get()) {
            costs = parseCostList(com.coji.world_singularity.config.ModConfig.DEFAULT_COSTS.get());
        }

        return costs;
    }

    public static String getCostText(String structureId) {
        List<Cost> costs = getCostsForStructure(structureId);

        if (costs == null || costs.isEmpty()) {
            return "Cost: Free";
        }

        StringBuilder builder = new StringBuilder("Cost: ");

        for (int i = 0; i < costs.size(); i++) {
            Cost cost = costs.get(i);

            String itemName = cost.item().getDescription().getString();

            if (i > 0) {
                builder.append(", ");
            }

            builder.append(itemName).append(" x").append(cost.count());
        }

        return builder.toString();
    }
    
    public static List<Cost> parseException(String structureId, List<? extends String> list) {
        for (String entry : list) {
            String[] split = entry.split("=");
            if (split.length != 2) continue;

            if (!split[0].equals(structureId)) continue;

            String[] costs = split[1].split(",");

            List<Cost> result = new ArrayList<>();

            for (String cost : costs) {
                String[] parts = cost.split("\\*");
                if (parts.length != 2) continue;

                Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(parts[0]));
                int count = Integer.parseInt(parts[1]);

                result.add(new Cost(item, count));
            }

            return result;
        }

        return null;
    }
}