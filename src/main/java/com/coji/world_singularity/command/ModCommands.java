package com.coji.world_singularity.command;

import com.coji.world_singularity.data.AnchorSavedData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

public class ModCommands {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("ws")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("list")
                                .executes(context -> listSingularities(context.getSource()))
                        )
                        .then(Commands.literal("delete")
                                .then(Commands.argument("index", IntegerArgumentType.integer(1))
                                        .executes(context -> deleteSingularity(
                                                context.getSource(),
                                                IntegerArgumentType.getInteger(context, "index")
                                        ))
                                )
                        )
        );
    }

    private static int listSingularities(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        AnchorSavedData data = AnchorSavedData.get(level);

        var anchors = data.getAnchors();

        if (anchors.isEmpty()) {
            source.sendSuccess(
                    () -> Component.literal("No singularities are registered."),
                    false
            );
            return 0;
        }

        source.sendSuccess(
                () -> Component.literal("Registered singularities: " + anchors.size()),
                false
        );

        for (int i = 0; i < anchors.size(); i++) {
            AnchorSavedData.AnchorEntry anchor = anchors.get(i);
            int index = i + 1;

            source.sendSuccess(
                    () -> Component.literal(
                            "[" + index + "] "
                                    + anchor.name()
                                    + " | "
                                    + anchor.dimension()
                                    + " @ "
                                    + anchor.x() + " "
                                    + anchor.y() + " "
                                    + anchor.z()
                    ),
                    false
            );
        }

        return anchors.size();
    }

    private static int deleteSingularity(CommandSourceStack source, int index) {
        ServerLevel level = source.getLevel();
        AnchorSavedData data = AnchorSavedData.get(level);

        var anchors = data.getAnchors();

        int internalIndex = index - 1;

        if (internalIndex < 0 || internalIndex >= anchors.size()) {
            source.sendFailure(Component.literal(
                    "No registered singularity with index " + index + ". Use /ws list."
            ));
            return 0;
        }

        AnchorSavedData.AnchorEntry anchor = anchors.get(internalIndex);

        boolean removed = data.removeAnchorAt(internalIndex);

        if (!removed) {
            source.sendFailure(Component.literal(
                    "Failed to delete singularity with index " + index + "."
            ));
            return 0;
        }

        source.sendSuccess(
                () -> Component.literal(
                        "Deleted singularity [" + index + "] "
                                + anchor.name()
                                + " | "
                                + anchor.dimension()
                                + " @ "
                                + anchor.x() + " "
                                + anchor.y() + " "
                                + anchor.z()
                ),
                true
        );

        return 1;
    }
}