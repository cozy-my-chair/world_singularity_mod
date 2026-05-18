package com.coji.world_singularity.client;

import com.coji.world_singularity.data.AnchorSavedData;
import com.coji.world_singularity.menu.SingularityScannerMenu;
import com.coji.world_singularity.util.CostUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public class SingularityScannerScreen extends AbstractContainerScreen<SingularityScannerMenu> {

    private static final int PAGE_SIZE = 8;

    private final List<ResourceLocation> structures;
    private final List<AnchorSavedData.AnchorEntry> anchors;

    private int page = 0;
    private Tab currentTab = Tab.STRUCTURES;

    public SingularityScannerScreen(SingularityScannerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 260;
        this.imageHeight = 260;
        this.structures = menu.getStructures();
        this.anchors = menu.getAnchors();
    }

    @Override
    protected void init() {
        super.init();
        rebuildButtons();
    }

    private void rebuildButtons() {
        this.clearWidgets();

        this.addRenderableWidget(Button.builder(
                Component.literal("Structures"),
                button -> {
                    currentTab = Tab.STRUCTURES;
                    page = 0;
                    rebuildButtons();
                }
        ).bounds(this.leftPos + 20, this.topPos + 25, 109, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Singularities"),
                button -> {
                    currentTab = Tab.SINGULARITIES;
                    page = 0;
                    rebuildButtons();
                }
        ).bounds(this.leftPos + 131, this.topPos + 25, 109, 20).build());

        if (currentTab == Tab.STRUCTURES) {
            rebuildStructureButtons();
        } else {
            rebuildAnchorButtons();
        }
    }

    private void rebuildStructureButtons() {
        int x = this.leftPos + 20;
        int y = this.topPos + 53;

        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, structures.size());

        for (int i = start; i < end; i++) {
            ResourceLocation id = structures.get(i);
            String structureId = id.toString();
            String display = formatName(id);

            int buttonIndex = i;
            int localIndex = i - start;

            Button structureButton = Button.builder(
                    Component.literal(display),
                    button -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonIndex)
            ).bounds(x, y + localIndex * 22, 220, 20).build();

            structureButton.setTooltip(Tooltip.create(Component.literal(
                    structureId + "\n" + CostUtil.getCostText(structureId)
            )));

            this.addRenderableWidget(structureButton);
        }

        addPageButtons(structures.size());
    }

    private void rebuildAnchorButtons() {
        int x = this.leftPos + 20;
        int y = this.topPos + 53;

        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, anchors.size());

        for (int i = start; i < end; i++) {
            AnchorSavedData.AnchorEntry anchor = anchors.get(i);

            String display = anchor.name();

            int buttonIndex = SingularityScannerMenu.ANCHOR_BUTTON_OFFSET + i;
            int localIndex = i - start;

            Button anchorButton = Button.builder(
                    Component.literal(display),
                    button -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonIndex)
            ).bounds(x, y + localIndex * 22, 220, 20).build();

            anchorButton.setTooltip(Tooltip.create(Component.literal(
                    "Singularity Anchor\n"
                            + "Dimension: " + anchor.dimension() + "\n"
                            + "X: " + anchor.x() + "\n"
                            + "Y: " + anchor.y() + "\n"
                            + "Z: " + anchor.z() + "\n"
                            + CostUtil.getCostText("world_singularity:singularity_anchor")
            )));

            this.addRenderableWidget(anchorButton);
        }

        addPageButtons(anchors.size());
    }

    private void addPageButtons(int size) {
        this.addRenderableWidget(Button.builder(
                Component.literal("< Prev"),
                button -> {
                    if (page > 0) {
                        page--;
                        rebuildButtons();
                    }
                }
        ).bounds(this.leftPos + 50, this.topPos + 230, 70, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Next >"),
                button -> {
                    int maxPage = Math.max(0, (size - 1) / PAGE_SIZE);
                    if (page < maxPage) {
                        page++;
                        rebuildButtons();
                    }
                }
        ).bounds(this.leftPos + 140, this.topPos + 230, 70, 20).build());
    }

    private String formatName(ResourceLocation id) {
        String path = id.getPath().replace("_", " ");
        String namespace = id.getNamespace();

        return namespace + ": " + path;
    }
    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // 기본 title / inventory 라벨 렌더링 막기
    }
    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.fill(
                this.leftPos,
                this.topPos,
                this.leftPos + this.imageWidth,
                this.topPos + this.imageHeight,
                0xC0101010
        );

        String title = currentTab == Tab.STRUCTURES
                ? "Structures (" + structures.size() + ") Page " + (page + 1)
                : "Singularities (" + anchors.size() + ") Page " + (page + 1);

        guiGraphics.drawString(
                this.font,
                title,
                this.leftPos + 20,
                this.topPos + 12,
                0xFFFFFF,
                false
        );
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    private enum Tab {
        STRUCTURES,
        SINGULARITIES
    }
}