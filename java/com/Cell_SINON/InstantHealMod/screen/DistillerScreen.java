package com.Cell_SINON.InstantHealMod.screen;

import com.Cell_SINON.InstantHealMod.block.Distiller.DistillerMenu;
import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
@SuppressWarnings({ "unchecked", "removal" })

public class DistillerScreen extends AbstractContainerScreen<DistillerMenu> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(InstantHealMod.MOD_id, "textures/gui/distiller_block_gui.png");


    private static final int[] BUBBLE_HEIGHTS = new int[]{0, 6, 11, 16, 20, 24, 29};


    public DistillerScreen(DistillerMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
    }


    @Override
    protected void init() {
        super.init();


        this.titleLabelX = 10000;
        this.inventoryLabelX = 10000;
    }


    @Override
    protected void renderBg(GuiGraphics guiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        RenderSystem.setShaderTexture(0, TEXTURE);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        guiGraphics.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight);


        renderProgressArrow(guiGraphics, x, y);
        renderFlame(guiGraphics, x, y);
        renderBubbles(guiGraphics, x, y);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {

        this.renderBackground(guiGraphics);


        super.render(guiGraphics, mouseX, mouseY, delta);


        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }



    private void renderProgressArrow(GuiGraphics guiGraphics, int x, int y) {
        if (menu.isCrafting()) {
            int arrowTextureU = 176;
            int arrowTextureV = 0;
            int arrowWidth = 8;
            int arrowFullHeight = 27;
            int scaledHeight = menu.getScaledProgress() + 2;
            guiGraphics.blit(TEXTURE, x + 128, y + 31 + (arrowFullHeight - scaledHeight), arrowTextureU, arrowTextureV + (arrowFullHeight - scaledHeight), arrowWidth, scaledHeight);
        }
    }

    private void renderFlame(GuiGraphics guiGraphics, int x, int y) {
        if (this.menu.isBurning()) {
            int scaledFlameHeight = this.menu.getScaledFuel();
            int flameTextureU = 176;
            int flameTextureV = 33;
            int flameFullWidth = 14;
            int flameFullHeight = 14;
            guiGraphics.blit(TEXTURE, x + 9, y + 46 + (flameFullHeight - scaledFlameHeight), flameTextureU, flameTextureV + (flameFullHeight - scaledFlameHeight), flameFullWidth, scaledFlameHeight);
        }
    }

    private void renderBubbles(GuiGraphics guiGraphics, int x, int y) {
        if (this.menu.isCrafting()) {
            int progress = this.menu.getProgress();


            int bubbleTextureU = 185;
            int bubbleTextureV = 0;
            int bubbleWidth = 12;
            int bubbleFullHeight = 29;


            int stage = progress / 2 % BUBBLE_HEIGHTS.length;


            int scaledHeight = BUBBLE_HEIGHTS[stage];

            if (scaledHeight > 0) {

                guiGraphics.blit(TEXTURE, x + 136, y + 30 + (bubbleFullHeight - scaledHeight), bubbleTextureU, bubbleTextureV + (bubbleFullHeight - scaledHeight), bubbleWidth, scaledHeight
                );
            }
        }
    }
}



