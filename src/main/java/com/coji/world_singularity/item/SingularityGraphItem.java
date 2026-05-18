package com.coji.world_singularity.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;


public class SingularityGraphItem extends Item {

    public SingularityGraphItem(Properties properties) {
        super(properties);
    }
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {

        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return;

        var tag = data.copyTag();

        if (tag.contains("structure")) {
            String structure = tag.getString("structure");

            // Name Change
            String display = structure
                    .replace("minecraft:", "")
                    .replace("_", " ");

            display = display.substring(0, 1).toUpperCase() + display.substring(1);

            tooltip.add(Component.literal("Structure: " + display));
        }

        if (tag.contains("x") && tag.contains("z")) {
            tooltip.add(Component.literal("X: " + tag.getInt("x")));

            if (tag.contains("y")) {
                tooltip.add(Component.literal("Y: " + tag.getInt("y")));
            }

            tooltip.add(Component.literal("Z: " + tag.getInt("z")));
        }

        if (tag.contains("dimension")) {
            tooltip.add(Component.literal("Dim: " + tag.getString("dimension")));
        }
    }
}
