package com.coji.world_singularity.client;

import com.coji.world_singularity.network.AnchorRenamePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public class AnchorRenameScreen extends Screen {
    private final BlockPos anchorPos;
    private EditBox nameBox;

    private final String currentName;

    public AnchorRenameScreen(BlockPos anchorPos, String currentName) {
        super(Component.literal("Rename Anchor"));
        this.anchorPos = anchorPos;
        this.currentName = currentName;
    }

    public static void open(BlockPos anchorPos, String currentName) {
        Minecraft.getInstance().setScreen(new AnchorRenameScreen(anchorPos, currentName));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        this.nameBox = new EditBox(
                this.font,
                centerX - 100,
                centerY - 20,
                200,
                20,
                Component.literal("Anchor Name")
        );
        this.nameBox.setMaxLength(64);
        this.nameBox.setValue(currentName);
        this.addRenderableWidget(this.nameBox);
        this.nameBox.setFocused(true);
        this.setFocused(this.nameBox);
        this.setInitialFocus(this.nameBox);

        this.addRenderableWidget(Button.builder(
                Component.literal("Save"),
                button -> {
                    PacketDistributor.sendToServer(new AnchorRenamePayload(anchorPos, nameBox.getValue()));
                    this.minecraft.setScreen(null);
                }
        ).bounds(centerX - 100, centerY + 15, 95, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Cancel"),
                button -> this.minecraft.setScreen(null)
        ).bounds(centerX + 5, centerY + 15, 95, 20).build());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);

        guiGraphics.drawCenteredString(
                this.font,
                "Rename Anchor",
                this.width / 2,
                this.height / 2 - 50,
                0xFFFFFF
        );

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}