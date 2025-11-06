package com.Cell_SINON.InstantHealMod.screen;

import com.Cell_SINON.InstantHealMod.block.Electrolysis.ElectrolysisMenu;
import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
@SuppressWarnings({ "unchecked", "removal" })

public class ElectrolysisScreen extends AbstractContainerScreen<ElectrolysisMenu> {



    private static final int[] BUBBLE_HEIGHTS = new int[]{0, 4, 8, 12, 16, 20, 24, 29};

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(InstantHealMod.MOD_id, "textures/gui/electrolysis_block_gui.png");

    public ElectrolysisScreen(ElectrolysisMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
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

        renderProgressArrows(guiGraphics, x, y);
        renderBubbles(guiGraphics, x, y);
    }

    // ▼▼▼ この2つのメソッドが、あなたの要望をすべて満たす最終版です ▼▼▼

    /**
     * 加工の進捗に応じて、2つの矢印を左右対称に描画するための専用メソッド
     */
    private void renderProgressArrows(GuiGraphics guiGraphics, int x, int y) {
        if(this.menu.isCrafting()) {
            // Menuに追加した新しいメソッドで「高さ」を取得
            int scaledHeight = this.menu.getScaledArrowHeight();

            if (scaledHeight > 0) {
                // --- ▼ 共通の描画設定 ▼ ---
                int arrowWidth = 9;       // ★あなたの矢印テクスチャの「幅」
                int arrowFullHeight = 27;  // ★あなたの矢印テクスチャの「完全な高さ」

                // --- ▼ 左側の矢印を描画 ▼ ---
                int leftArrowTextureU = 176; // ★左の矢印のU座標
                int leftArrowTextureV = 34;   // ★左の矢印のV座標

                guiGraphics.blit(TEXTURE,
                        x + 60, // 描画するX座標
                        y + 34 + (arrowFullHeight - scaledHeight), // Y座標。scaledHeightが増えるほど上に行く
                        leftArrowTextureU,
                        leftArrowTextureV + (arrowFullHeight - scaledHeight), // テクスチャの切り取り開始V座標
                        arrowWidth,
                        scaledHeight // 描画する高さ
                );

                // --- ▼ 右側の矢印を描画 ▼ ---
                int rightArrowTextureU = 185; // ★右の矢印のU座標 (別のテクスチャを使う場合)
                int rightArrowTextureV = 34;   // ★右の矢印のV座標

                guiGraphics.blit(TEXTURE,
                        x + 104, // 描画するX座標
                        y + 34 + (arrowFullHeight - scaledHeight),
                        rightArrowTextureU,
                        rightArrowTextureV + (arrowFullHeight - scaledHeight),
                        arrowWidth,
                        scaledHeight
                );
            }
        }
    }

    /**
     * 加工中に、2つの泡アニメーションを左右対称に描画するための専用メソッド
     */
    private void renderBubbles(GuiGraphics guiGraphics, int x, int y) {
        if (this.menu.isCrafting()) {
            int progress = this.menu.getProgress();

            // --- ▼ 共通のアニメーション設定 ▼ ---
            int stage = (progress / 2) % BUBBLE_HEIGHTS.length;
            int scaledHeight = BUBBLE_HEIGHTS[stage];
            int bubbleWidth = 12;      // 泡の絵柄の幅 (左右で共通と仮定)
            int bubbleFullHeight = 29; // 泡の絵柄の完全な高さ (左右で共通と仮定)

            if (scaledHeight > 0) {
                // --- ▼ 左側の泡の描画設定 ▼ ---
                int leftBubbleTextureU = 185;  // ★左側の泡の絵柄のU座標
                int leftBubbleTextureV = 0;   // ★左側の泡の絵柄のV座標

                guiGraphics.blit(
                        TEXTURE,
                        x + 48, // 左側の泡を表示したいX座標
                        y + 31 + (bubbleFullHeight - scaledHeight),
                        leftBubbleTextureU,
                        leftBubbleTextureV + (bubbleFullHeight - scaledHeight),
                        bubbleWidth,
                        scaledHeight
                );

                // --- ▼ 右側の泡の描画設定 ▼ ---
                int rightBubbleTextureU = 176; // ★右側の泡の絵柄のU座標 (例としてU座標をずらす)
                int rightBubbleTextureV = 62;  // ★右側の泡の絵柄のV座標 (V座標は同じと仮定)

                guiGraphics.blit(
                        TEXTURE,
                        x + 113, // 右側の泡を表示したいX座標
                        y + 31 + (bubbleFullHeight - scaledHeight),
                        rightBubbleTextureU,
                        rightBubbleTextureV + (bubbleFullHeight - scaledHeight),
                        bubbleWidth,
                        scaledHeight
                );
            }
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, delta);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }
}
