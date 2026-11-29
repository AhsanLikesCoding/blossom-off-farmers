package com.blossom.flowers;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class ThreeSlotFurnaceScreen extends AbstractContainerScreen<ThreeSlotFurnaceMenu> {
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/furnace.png");

    public ThreeSlotFurnaceScreen(ThreeSlotFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        int left = this.leftPos;
        int top = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left, top, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        int burn = this.menu.getScaledBurnProgress();
        if (burn > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left + 56, top + 39 - burn, 176, 12 - burn, 14, burn, 256, 256);
        }

        int arrow = this.menu.getScaledArrowProgress();
        if (arrow > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left + 92, top + 34, 176, 14, arrow + 1, 16, 256, 256);
        }

        // The vanilla furnace texture contains the middle input slot, so copy
        // its 18x18 slot backing to the left and right input positions.
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left + 37, top + 16, 55, 15, 18, 18, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left + 73, top + 16, 55, 15, 18, 18, 256, 256);
    }
}
