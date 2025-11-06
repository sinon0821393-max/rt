package com.Cell_SINON.InstantHealMod.screen;

import com.Cell_SINON.InstantHealMod.block.Pyrolyzer.PyrolyzerMenu;
import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
@SuppressWarnings({ "unchecked", "removal" })


public class PyrolyzerScreen extends AbstractContainerScreen<PyrolyzerMenu> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(InstantHealMod.MOD_id, "textures/gui/pyrolysis_block_gui.png");

    public PyrolyzerScreen(PyrolyzerMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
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
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;


        guiGraphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);


        renderFlame(guiGraphics, x, y);


        renderProgressArrows(guiGraphics, x, y);
    }

    private void renderFlame(GuiGraphics guiGraphics, int x, int y) {
        if(this.menu.isBurning()) {
            int flameHeight = this.menu.getScaledFuel();

            guiGraphics.blit(TEXTURE, x + 9, y + 43 + (14 - flameHeight), 176, 14 - flameHeight, 14, flameHeight);
        }
    }


    private void renderProgressArrows(GuiGraphics guiGraphics, int x, int y) {
        if(this.menu.isCrafting()) {
            int progress = this.menu.getScaledProgress();


            guiGraphics.blit(TEXTURE, x + 93, y + 20, 176, 14, progress, 17);

            guiGraphics.blit(TEXTURE, x + 93, y + 51, 176, 14, progress, 17);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, delta);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }
}
