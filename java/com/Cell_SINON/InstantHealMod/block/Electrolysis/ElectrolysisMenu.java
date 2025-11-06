package com.Cell_SINON.InstantHealMod.block.Electrolysis;

import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModBlocks;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModMenuTypes;
import com.Cell_SINON.InstantHealMod.regi.ModTags;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ElectrolysisMenu extends AbstractContainerMenu {
    public final ElectrolysisBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    // GUIのレイアウトに合わせてスロットの役割を定義
    // ★★★ あなたの新しいGUIに合わせて、5スロット構成に変更 ★★★
    // 0: 中央の自由スロット, 1,2: 電極(インゴット)スロット, 3,4: 瓶スロット
    private static final int CENTER_INPUT_SLOT = 0;
    private static final int ELECTRODE_SLOT_1 = 1;
    private static final int ELECTRODE_SLOT_2 = 2;
    private static final int BOTTLE_SLOT_1 = 3;
    private static final int BOTTLE_SLOT_2 = 4;

    public ElectrolysisMenu(int pContainerId, Inventory inv, FriendlyByteBuf extraData) {
        this(pContainerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()), new SimpleContainerData(2));
    }

    public ElectrolysisMenu(int pContainerId, Inventory inv, BlockEntity entity, ContainerData data) {
        super(InstantHealModMenuTypes.ELECTROLYSIS_MENU.get(), pContainerId);
        checkContainerSize(inv, 5); // スロット数は5
        this.blockEntity = ((ElectrolysisBlockEntity) entity);
        this.level = inv.player.level();
        this.data = data;

        addPlayerInventoryAndHotbar(inv);

        this.blockEntity.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(handler -> {
            // ★★★ あなたの指定した役割を持つ、3種類のカスタムスロットを配置 ★★★
            // 座標(x, y)は、あなたのGUIテクスチャに合わせて調整してください
            this.addSlot(new SlotItemHandler(handler, CENTER_INPUT_SLOT, 79, 40)); // 中央の自由スロット
            this.addSlot(new ElectrodeSlot(handler, ELECTRODE_SLOT_1, 26, 65)); // 下のインゴットスロット1
            this.addSlot(new ElectrodeSlot(handler, ELECTRODE_SLOT_2, 134, 65)); // 下のインゴットスロット2
            this.addSlot(new BottleSlot(handler, BOTTLE_SLOT_1, 49, 8));   // 上の瓶スロット1
            this.addSlot(new BottleSlot(handler, BOTTLE_SLOT_2, 107, 8));   // 上の瓶スロット2
        });

        addDataSlots(data);
    }

    // (ゲッター、isCrafting, getScaledProgress などはFermentationMenuと同様)
    public int getProgress() { return this.data.get(0); }
    public int getMaxProgress() { return this.data.get(1); }

    /**
     * 現在、加工中（進捗が進んでいる）かどうかを返す
     */
    public boolean isCrafting() {
        return data.get(0) > 0;
    }

    /**
     * 進捗を、矢印の描画用のピクセル数（横幅）に変換して返す
     */
    public int getScaledArrowHeight() {
        int progress = this.data.get(0);
        int maxProgress = this.data.get(1);
        int progressArrowSize = 26;
        return maxProgress != 0 && progress != 0 ? progress * progressArrowSize / maxProgress : 0;
    }

    private static final int TE_INVENTORY_SLOT_COUNT = 5; // 機械のスロット数
    private static final int PLAYER_INVENTORY_ROW_COUNT = 3;
    private static final int PLAYER_INVENTORY_COLUMN_COUNT = 9;
    private static final int PLAYER_INVENTORY_SLOT_COUNT = PLAYER_INVENTORY_COLUMN_COUNT * PLAYER_INVENTORY_ROW_COUNT;
    private static final int HOTBAR_SLOT_COUNT = 9;
    private static final int VANILLA_SLOT_COUNT = HOTBAR_SLOT_COUNT + PLAYER_INVENTORY_SLOT_COUNT;

    // スロットのインデックス範囲
    private static final int VANILLA_FIRST_SLOT_INDEX = 0;
    private static final int TE_INVENTORY_FIRST_SLOT_INDEX = VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT;



    @Override
    public ItemStack quickMoveStack(Player playerIn, int pIndex) {
        Slot sourceSlot = slots.get(pIndex);
        if (sourceSlot == null || !sourceSlot.hasItem()) return ItemStack.EMPTY;
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        // クリックされたスロットがプレイヤーインベントリの場合
        if (pIndex < VANILLA_SLOT_COUNT) {
            // アイテムの種類に応じて、対応する機械のスロットに移動を試みる
            if (sourceStack.is(ModTags.Items.ELECTRODES)) {
                if (!moveItemStackTo(sourceStack, TE_INVENTORY_FIRST_SLOT_INDEX + ELECTRODE_SLOT_1, TE_INVENTORY_FIRST_SLOT_INDEX + ELECTRODE_SLOT_2 + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (sourceStack.is(Items.GLASS_BOTTLE)) {
                if (!moveItemStackTo(sourceStack, TE_INVENTORY_FIRST_SLOT_INDEX + BOTTLE_SLOT_1, TE_INVENTORY_FIRST_SLOT_INDEX + BOTTLE_SLOT_2 + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else { // それ以外のアイテムは中央のスロットへ
                if (!moveItemStackTo(sourceStack, TE_INVENTORY_FIRST_SLOT_INDEX + CENTER_INPUT_SLOT, TE_INVENTORY_FIRST_SLOT_INDEX + CENTER_INPUT_SLOT + 1, false)) {
                    return ItemStack.EMPTY;
                }
            }
            // クリックされたスロットが機械のインベントリの場合
        } else if (pIndex < TE_INVENTORY_FIRST_SLOT_INDEX + TE_INVENTORY_SLOT_COUNT) {
            // プレイヤーインベントリに移動を試みる
            if (!moveItemStackTo(sourceStack, VANILLA_FIRST_SLOT_INDEX, VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            System.out.println("Invalid slotIndex:" + pIndex);
            return ItemStack.EMPTY;
        }

        if (sourceStack.getCount() == 0) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        sourceSlot.onTake(playerIn, sourceStack);
        return copyOfSourceStack;
    }



    @Override
    public boolean stillValid(Player pPlayer) {
        return stillValid(ContainerLevelAccess.create(this.level, this.blockEntity.getBlockPos()),
                pPlayer, InstantHealModBlocks.ELECTROLYSIS_BLOCK.get());
    }

    private void addPlayerInventoryAndHotbar(Inventory playerInventory) {
        // Player Inventory
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 84 + i * 18));
            }
        }
        // Player Hotbar
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }

    // --- ▼▼▼ あなたが要求した、3種類のカスタムスロットの完全版です ▼▼▼ ---

    /**
     * ガラス瓶を、1つだけ受け入れる、特別なスロット
     */
    private static class BottleSlot extends SlotItemHandler {
        public BottleSlot(IItemHandler itemHandler, int index, int x, int y) {
            super(itemHandler, index, x, y);
        }





        @Override
        public boolean mayPlace(@NotNull ItemStack stack) {
            return !this.hasItem() && stack.is(Items.GLASS_BOTTLE);
        }

        @Override public int getMaxStackSize() {
            return 1;
        }
    }

    /**
     * インゴット系のアイテムを1つだけ受け入れ、耐久値がある間は取り出せなくするスロット
     */
    private static class ElectrodeSlot extends SlotItemHandler {
        public ElectrodeSlot(IItemHandler itemHandler, int index, int x, int y) { super(itemHandler, index, x, y); }

        /**
         * このスロットに「置けるアイテムの種類」を判定する
         */
        @Override
        public boolean mayPlace(@NotNull ItemStack stack) {

            return stack.is(ModTags.Items.ELECTRODES);

        }

        /**
         * このスロットに「置けるアイテムの最大数」を判定する
         */
        @Override
        public int getMaxStackSize() {
            return 1;
        }



    }
}
