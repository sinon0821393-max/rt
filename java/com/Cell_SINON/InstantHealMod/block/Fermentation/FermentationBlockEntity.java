package com.Cell_SINON.InstantHealMod.block.Fermentation;

import com.Cell_SINON.InstantHealMod.Recipe.FermentationRecipe;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FermentationBlockEntity extends BlockEntity implements MenuProvider {


    private final ItemStackHandler itemHandler = new ItemStackHandler(4);
    private static final int INPUT_SLOT_1 = 0;
    private static final int INPUT_SLOT_2 = 1;
    private static final int OUTPUT_SLOT_1 = 2;
    private static final int OUTPUT_SLOT_2 = 3;

    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();

    protected final ContainerData data;
    private int progress = 0;
    private int maxProgress;

    public FermentationBlockEntity(BlockPos pPos, BlockState pState) {
        super(InstantHealModEntities.FEMENTATION_BLOCK_ENTITY.get(), pPos, pState);

        this.data = new ContainerData() {
            public int get(int index) {
                return switch (index) {
                    case 0 -> FermentationBlockEntity.this.progress;
                    case 1 -> FermentationBlockEntity.this.maxProgress;
                    default -> 0;
                };
            }

            public void set(int index, int value) {
                switch (index) {
                    case 0 -> FermentationBlockEntity.this.progress = value;
                    case 1 -> FermentationBlockEntity.this.maxProgress = value;
                }
            }

            public int getCount() {
                return 2;
            }
        };
    }


    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return lazyItemHandler.cast();
        }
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
        return Component.translatable("block.instanthealmod.fermenter");
    }


    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
        return new FermentationMenu(pContainerId, pPlayerInventory, this, this.data);
    }

    @Override
    protected void saveAdditional(CompoundTag pTag) {
        pTag.put("inventory", itemHandler.serializeNBT());
        pTag.putInt("fermenter.progress", progress);
        pTag.putInt("fermenter.max_progress", maxProgress);
        super.saveAdditional(pTag);
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        itemHandler.deserializeNBT(pTag.getCompound("inventory"));
        progress = pTag.getInt("fermenter.progress");
        maxProgress = pTag.getInt("fermenter.max_progress");
    }


    public void tick(Level pLevel, BlockPos pPos, BlockState pState) {
        if (pLevel.isClientSide()) {
            return;
        }

        Optional<FermentationRecipe> recipeOptional = getCurrentRecipe();


        if (recipeOptional.isPresent() && canCraft(recipeOptional.get())) {

            pLevel.setBlock(pPos, pState.setValue(FermentationBlock.LIT, true), 3);
            this.maxProgress = recipeOptional.get().getProcessTime();
            increaseCraftingProgress();
            setChanged(pLevel, pPos, pState);

            if (hasProgressFinished()) {
                craftItem(recipeOptional.get());
                resetProgress();
            }
        } else {

            resetProgress();
            pLevel.setBlock(pPos, pState.setValue(FermentationBlock.LIT, false), 3);
            setChanged(pLevel, pPos, pState);
        }
    }

    private boolean hasProgressFinished() {
        return progress >= maxProgress;
    }

    private void increaseCraftingProgress() {
        progress++;
    }

    private void resetProgress() {
        progress = 0;
    }

    private Optional<FermentationRecipe> getCurrentRecipe() {
        SimpleContainer inventoryForRecipeSearch = new SimpleContainer(
                this.itemHandler.getStackInSlot(INPUT_SLOT_1),
                this.itemHandler.getStackInSlot(INPUT_SLOT_2)
        );
        return this.level.getRecipeManager().getRecipeFor(FermentationRecipe.Type.INSTANCE, inventoryForRecipeSearch, this.level);
    }

    private boolean canCraft(FermentationRecipe recipe) {
        if (recipe == null) {
            return false;
        }

        NonNullList<ItemStack> results = recipe.getResults();

        // レシピの全出力に対してループでチェック
        for (int i = 0; i < results.size(); i++) {
            ItemStack recipeResult = results.get(i);
            if (recipeResult.isEmpty()) {
                continue; // レシピの結果が空ならチェックをスキップ
            }

            // 対応する出力スロットのインデックスを計算
            int targetSlot = OUTPUT_SLOT_1 + i;

            ItemStack stackInOutputSlot = this.itemHandler.getStackInSlot(targetSlot);

            // 出力スロットが空でない場合
            if (!stackInOutputSlot.isEmpty()) {
                // アイテムの種類が違うならクラフト不可
                if (!ItemStack.isSameItem(stackInOutputSlot, recipeResult)) {
                    return false;
                }
                // アイテムの種類が同じでも、スタック上限を超えるならクラフト不可
                if (stackInOutputSlot.getCount() + recipeResult.getCount() > stackInOutputSlot.getMaxStackSize()) {
                    return false;
                }
            }
        }

        // すべての出力チェックを通過したらクラフト可能
        return true;
    }

    private void craftItem(FermentationRecipe recipe) {
        if (recipe == null) {
            return;
        }

        // --- ▼▼▼▼▼ 材料消費ロジック（修正版）▼▼▼▼▼ ---
        NonNullList<Ingredient> ingredients = recipe.getIngredients();

        // アイテムが入っているスロットのリストを作成します。これが「消費候補」のリストになります。
        List<Integer> availableSlots = new ArrayList<>();
        // INPUT_SLOT_1 と INPUT_SLOT_2 のインデックスを実際の値に置き換えてください
        // 例： final int INPUT_SLOT_1 = 0; final int INPUT_SLOT_2 = 1;
        for (int i = INPUT_SLOT_1; i <= INPUT_SLOT_2; i++) {
            if (!this.itemHandler.getStackInSlot(i).isEmpty()) {
                availableSlots.add(i);
            }
        }

        // レシピの各材料に対してループ処理を行います
        for (Ingredient ingredient : ingredients) {
            Integer slotToConsume = -1; // この材料を消費するスロットのインデックスを保存する変数

            // 「消費候補」のスロットリストの中から、材料に一致するアイテムを探します
            for (Integer slotIndex : availableSlots) {
                ItemStack stackInSlot = this.itemHandler.getStackInSlot(slotIndex);
                if (ingredient.test(stackInSlot)) {
                    slotToConsume = slotIndex; // このスロットを消費対象に決定
                    break; // 一致するものが見つかったので、この材料の検索は終了
                }
            }

            // 消費対象のスロットが見つかった場合
            if (slotToConsume != -1) {
                // 実際にアイテムを1つ消費します
                this.itemHandler.extractItem(slotToConsume, 1, false);
                // ★最重要★ 消費したスロットを「消費候補」のリストから削除します
                availableSlots.remove(slotToConsume);
            }
        }
        // --- ▲▲▲▲▲ 材料消費ロジック（修正版）▲▲▲▲▲ ---


        // --- ▼▼▼▼▼ 結果生成ロジック（変更なし）▼▼▼▼▼ ---
        NonNullList<ItemStack> results = recipe.getResults();
        for (int i = 0; i < results.size(); i++) {
            ItemStack recipeResult = results.get(i);
            if (recipeResult.isEmpty()) {
                continue;
            }
            // OUTPUT_SLOT_1 のインデックスを実際の値に置き換えてください
            int targetSlot = OUTPUT_SLOT_1 + i;
            ItemStack existingStack = this.itemHandler.getStackInSlot(targetSlot);
            if (existingStack.isEmpty()) {
                this.itemHandler.setStackInSlot(targetSlot, recipeResult.copy());
            } else if (ItemStack.isSameItemSameTags(existingStack, recipeResult)) {
                existingStack.grow(recipeResult.getCount());
            }
        }
    }
}