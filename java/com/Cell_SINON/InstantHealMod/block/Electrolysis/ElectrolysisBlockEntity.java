package com.Cell_SINON.InstantHealMod.block.Electrolysis;

import com.Cell_SINON.InstantHealMod.Recipe.ElectrolysisRecipe;
import com.Cell_SINON.InstantHealMod.item.electrode.ElectrodeItem; // ★
import com.Cell_SINON.InstantHealMod.regi.InstantHealModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items; // ★
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class ElectrolysisBlockEntity extends BlockEntity implements MenuProvider {

    private final ItemStackHandler itemHandler = new ItemStackHandler(5) { // 5スロットの場合
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public int getSlotLimit(int slot) {
            // BOTTLE_SLOT_1 と BOTTLE_SLOT_2 のスロット番号を直接指定
            if (slot == 3 || slot == 4) {
                return 1; // 瓶スロットの最大スタック数を1に制限
            }
            // ELECTRODE_SLOT_1 と ELECTRODE_SLOT_2 のスロット番号を直接指定
            if (slot == 1 || slot == 2) {
                return 1; // 電極スロットの最大スタック数を1に制限
            }
            return super.getSlotLimit(slot);
        }
    };
    private static final int CENTER_INPUT_SLOT = 0;
    private static final int ELECTRODE_SLOT_1 = 1;
    private static final int ELECTRODE_SLOT_2 = 2;
    private static final int BOTTLE_SLOT_1 = 3;
    private static final int BOTTLE_SLOT_2 = 4;
    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();

    protected final ContainerData data;
    private int progress = 0;
    private int maxProgress = 100;

    public ElectrolysisBlockEntity(BlockPos pPos, BlockState pState) {
        super(InstantHealModEntities.ELECTROLYSIS_BLOCK_ENTITY.get(), pPos, pState);
        this.data = new ContainerData() {
            public int get(int index) {
                return switch (index) {
                    case 0 -> ElectrolysisBlockEntity.this.progress;
                    case 1 -> ElectrolysisBlockEntity.this.maxProgress;
                    default -> 0;
                };
            }
            public void set(int index, int value) {
                switch (index) {
                    case 0 -> ElectrolysisBlockEntity.this.progress = value;
                    case 1 -> ElectrolysisBlockEntity.this.maxProgress = value;
                }
            }
            public int getCount() { return 2; }
        };
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) { return lazyItemHandler.cast(); }
        return super.getCapability(cap, side);
    }
    @Override
    public void onLoad() {
        super.onLoad();
        lazyItemHandler = LazyOptional.of(() -> itemHandler);
    }
    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyItemHandler.invalidate();
    }
    public void drops() {
        SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            inventory.setItem(i, itemHandler.getStackInSlot(i));
        }
        Containers.dropContents(this.level, this.worldPosition, inventory);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.instanthealmod.electrolyzer");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
        return new ElectrolysisMenu(pContainerId, pPlayerInventory, this, this.data);
    }

    @Override
    protected void saveAdditional(CompoundTag pTag) {
        pTag.put("inventory", itemHandler.serializeNBT());
        pTag.putInt("electrolyzer.progress", progress);
        super.saveAdditional(pTag);
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        itemHandler.deserializeNBT(pTag.getCompound("inventory"));
        progress = pTag.getInt("electrolyzer.progress");
    }

    public void tick(Level pLevel, BlockPos pPos, BlockState pState) {
        if (pLevel.isClientSide()) {
            return;
        }

        Optional<ElectrolysisRecipe> recipeOptional = getCurrentRecipe();

        // ★★★ 修正点：hasRecipe()という新しいメソッドで、すべての前提条件をチェック ★★★
        if (hasRecipe(recipeOptional)) {
            pLevel.setBlock(pPos, pState.setValue(ElectrolysisBlock.LIT, true), 3);
            increaseCraftingProgress();
            this.maxProgress = recipeOptional.get().getProcessTime();
            setChanged(pLevel, pPos, pState);

            if (hasProgressFinished()) {
                craftItem(recipeOptional.get());
                damageElectrodes(pLevel);
                resetProgress();
            }
        } else {
            resetProgress();
            pLevel.setBlock(pPos, pState.setValue(ElectrolysisBlock.LIT, false), 3);
            setChanged(pLevel, pPos, pState);
        }
    }

        private boolean hasRecipe (Optional < ElectrolysisRecipe > recipeOptional) {
            return recipeOptional.isPresent() && hasPotentialDifference() && hasGlassBottles();
        }

    /**
     * 機械が稼働するための、すべての前提条件をチェックするメソッド
     */


    private boolean hasPotentialDifference() {
        ItemStack electrode1 = this.itemHandler.getStackInSlot(ELECTRODE_SLOT_1);
        ItemStack electrode2 = this.itemHandler.getStackInSlot(ELECTRODE_SLOT_2);
        if (electrode1.isEmpty() || electrode2.isEmpty() || !(electrode1.getItem() instanceof ElectrodeItem) || !(electrode2.getItem() instanceof ElectrodeItem)) {
            return false;
        }
        ResourceLocation id1 = ForgeRegistries.ITEMS.getKey(electrode1.getItem());
        ResourceLocation id2 = ForgeRegistries.ITEMS.getKey(electrode2.getItem());
        return id1 != null && id2 != null && !id1.equals(id2);
    }

    private boolean hasGlassBottles() {
        ItemStack bottle1 = this.itemHandler.getStackInSlot(BOTTLE_SLOT_1);
        ItemStack bottle2 = this.itemHandler.getStackInSlot(BOTTLE_SLOT_2);
        return bottle1.is(Items.GLASS_BOTTLE) && bottle1.getCount() == 1 &&
                bottle2.is(Items.GLASS_BOTTLE) && bottle2.getCount() == 1;
    }

    private void damageElectrodes(Level pLevel) {
        ItemStack electrode1 = this.itemHandler.getStackInSlot(ELECTRODE_SLOT_1);
        ItemStack electrode2 = this.itemHandler.getStackInSlot(ELECTRODE_SLOT_2);
        electrode1.hurt(1, pLevel.random, null);
        electrode2.hurt(1, pLevel.random, null);
        if (electrode1.getDamageValue() >= electrode1.getMaxDamage()) {
            this.itemHandler.setStackInSlot(ELECTRODE_SLOT_1, ItemStack.EMPTY);
        }
        if (electrode2.getDamageValue() >= electrode2.getMaxDamage()) {
            this.itemHandler.setStackInSlot(ELECTRODE_SLOT_2, ItemStack.EMPTY);
        }
    }

    private boolean hasProgressFinished() { return progress >= maxProgress; }
    private void increaseCraftingProgress() { progress++; }
    private void resetProgress() { progress = 0; }

    private Optional<ElectrolysisRecipe> getCurrentRecipe() {
        // ★★★ レシピ検索に、3つの入力スロットを使うように修正 ★★★
        SimpleContainer inventoryForRecipeSearch = new SimpleContainer(
                this.itemHandler.getStackInSlot(CENTER_INPUT_SLOT),
                this.itemHandler.getStackInSlot(BOTTLE_SLOT_1),
                this.itemHandler.getStackInSlot(BOTTLE_SLOT_2)
        );
        return this.level.getRecipeManager().getRecipeFor(ElectrolysisRecipe.Type.INSTANCE, inventoryForRecipeSearch, this.level);
    }

    private void craftItem(ElectrolysisRecipe recipe) {
        NonNullList<ItemStack> results = recipe.getResults();
        ItemStack result_center = results.get(0); // 変化後の中央
        ItemStack result_bottle1 = results.get(1); // 変化後の瓶1
        ItemStack result_bottle2 = results.get(2); // 変化後の瓶2

        // 材料スロットを消費し、代わりに完成品をセットする
        this.itemHandler.extractItem(CENTER_INPUT_SLOT, 1, false);
        this.itemHandler.setStackInSlot(CENTER_INPUT_SLOT, result_center.copy());

        this.itemHandler.extractItem(BOTTLE_SLOT_1, 1, false);
        this.itemHandler.setStackInSlot(BOTTLE_SLOT_1, result_bottle1.copy());

        this.itemHandler.extractItem(BOTTLE_SLOT_2, 1, false);
        this.itemHandler.setStackInSlot(BOTTLE_SLOT_2, result_bottle2.copy());
    }



}
