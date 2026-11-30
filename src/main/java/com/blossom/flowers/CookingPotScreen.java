package com.blossom.flowers;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class CookingPotScreen extends AbstractContainerScreen<CookingPotMenu> {
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/furnace.png");

    public CookingPotScreen(CookingPotMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        int left = this.leftPos;
        int top = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left, top, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        // Clear vanilla furnace left/middle slots area with clean background gray sampled from furnace.png
        for (int y = 14; y < 74; y += 16) {
            for (int x = 20; x < 108; x += 16) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left + x, top + y, 8, 52, 16, 16, 256, 256);
            }
        }

        // Draw 6 input slots (3x2 grid)
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 3; col++) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left + 25 + col * 18, top + 16 + row * 18, 55, 16, 18, 18, 256, 256);
            }
        }

        // Draw flame outline underneath the 3x2 grid, and lit flame when heated by a fireplace/campfire
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left + 45, top + 56, 56, 36, 14, 14, 256, 256);
        if (this.menu.isHeated()) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left + 45, top + 56, 176, 0, 14, 14, 256, 256);
        }

        // Draw progress arrow outline and fill
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left + 86, top + 34, 79, 34, 24, 17, 256, 256);
        int arrow = this.menu.getScaledArrowProgress();
        if (arrow > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left + 86, top + 34, 176, 14, arrow + 1, 16, 256, 256);
        }
    }
}
