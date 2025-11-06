package com.Cell_SINON.InstantHealMod.block.ChemicalReactor;

import com.Cell_SINON.InstantHealMod.Recipe.ChemicalReactionRecipe;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModEntities;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModItems;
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
import net.minecraft.world.item.Item;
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

public class ChemicalReactorBlockEntity extends BlockEntity implements MenuProvider {


    private final ItemStackHandler itemHandler = new ItemStackHandler(4);
    private static final int LEFT_INPUT_SLOT = 0;
    private static final int MIDDLE_INPUT_SLOT = 1;
    private static final int TOP_OUTPUT_SLOT = 2;
    private static final int BOTTOM_OUTPUT_SLOT = 3;

    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();



    private int progress = 0;
    private int maxProgress;
    protected final ContainerData data;



    public ChemicalReactorBlockEntity(BlockPos pPos, BlockState pState) {
        super(InstantHealModEntities.CHEMICAL_REACTOR_BLOCK_ENTITY.get(), pPos, pState);
        this.data = new ContainerData() {
            @Override
            public int get(int pIndex) {
                return switch (pIndex) {
                    case 0 -> ChemicalReactorBlockEntity.this.progress;
                    case 1 -> ChemicalReactorBlockEntity.this.maxProgress;
                    default -> 0;
                };
            }

            @Override
            public void set(int pIndex, int pValue) {
                switch (pIndex) {
                    case 0 -> ChemicalReactorBlockEntity.this.progress = pValue;
                    case 1 -> ChemicalReactorBlockEntity.this.maxProgress = pValue;

                }

            }

            @Override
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
        return Component.translatable("block.instanthealmod.chemical_reactor");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
        return new ChemicalReactorMenu(pContainerId, pPlayerInventory, this, this.data);
    }

    public ItemStackHandler getItemHandler() {
        return this.itemHandler;
    }


    @Override
    protected void saveAdditional(CompoundTag pTag) {
        pTag.put("inventory", itemHandler.serializeNBT());
        pTag.putInt("chemical_reactor_block.progress", progress);
        pTag.putInt("chemical_reactor_block.max_progress", maxProgress);
        super.saveAdditional(pTag);
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        itemHandler.deserializeNBT(pTag.getCompound("inventory"));
        progress = pTag.getInt("chemical_reactor_block.progress");
        maxProgress = pTag.getInt("chemical_reactor_block.max_progress");
    }


    public void tick(Level pLevel, BlockPos pPos, BlockState pState) {
        // ★★★ 4. hasRecipe()の呼び出し方を変更 ★★★
        Optional<ChemicalReactionRecipe> recipeOptional = getCurrentRecipe();

        if (hasRecipe(recipeOptional)) { // recipeOptionalを渡すように変更
            // ★★★ 5. レシピから加工時間を取得 ★★★
            this.maxProgress = recipeOptional.get().getProcessTime();

            increaseCraftingProgress();
            setChanged(pLevel, pPos, pState);

            if (hasProgressFinished()) {
                craftItem();
                resetProgress();
            }
        } else {
            resetProgress();
        }
    }

    private boolean hasProgressFinished() {
        return progress >= maxProgress;
    }

    private void increaseCraftingProgress() {
        progress++;

    }

    private boolean hasRecipe(Optional<ChemicalReactionRecipe> recipe) {
        if (recipe.isEmpty()) {
            return false;
        }
        return canCraft(recipe.get());
    }


    private Optional<ChemicalReactionRecipe> getCurrentRecipe() {
        // レシピ検索用のインベントリを作成
        // 2つの入力スロットのアイテムを入れる
        SimpleContainer inventoryForRecipeSearch = new SimpleContainer(2);
        inventoryForRecipeSearch.setItem(0, this.itemHandler.getStackInSlot(LEFT_INPUT_SLOT));
        inventoryForRecipeSearch.setItem(1, this.itemHandler.getStackInSlot(MIDDLE_INPUT_SLOT));

        return this.level.getRecipeManager().getRecipeFor(ChemicalReactionRecipe.Type.INSTANCE, inventoryForRecipeSearch, this.level);
    }





    private void resetProgress() {
        progress = 0;
    }


    // --- ▼▼▼▼▼ canCraft メソッド (修正版) ▼▼▼▼▼ ---
    private boolean canCraft(ChemicalReactionRecipe recipe) {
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
            // 0番目の結果はTOP_OUTPUT_SLOT, 1番目の結果はBOTTOM_OUTPUT_SLOT
            int targetSlot = (i == 0) ? TOP_OUTPUT_SLOT : BOTTOM_OUTPUT_SLOT;

            // ★レシピの出力が1つだけで、BOTTOM_OUTPUT_SLOTが空である必要があるかを確認
            if (results.size() == 1 && !this.itemHandler.getStackInSlot(BOTTOM_OUTPUT_SLOT).isEmpty()) {
                return false;
            }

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

        // 全ての出力チェックを通過したらクラフト可能
        return true;
    }
    // --- ▲▲▲▲▲ canCraft メソッド (修正版) ▲▲▲▲▲ ---



    // --- ▼▼▼▼▼ craftItem メソッド (修正版) ▼▼▼▼▼ ---
    private void craftItem() {
        Optional<ChemicalReactionRecipe> recipeOptional = getCurrentRecipe();
        if (recipeOptional.isEmpty()) {
            return;
        }
        ChemicalReactionRecipe recipe = recipeOptional.get();

        // --- 材料消費ロジック ---
        NonNullList<Ingredient> ingredients = recipe.getIngredients();
        List<Integer> availableSlots = new ArrayList<>();
        if (!this.itemHandler.getStackInSlot(LEFT_INPUT_SLOT).isEmpty()) {
            availableSlots.add(LEFT_INPUT_SLOT);
        }
        if (!this.itemHandler.getStackInSlot(MIDDLE_INPUT_SLOT).isEmpty()) {
            availableSlots.add(MIDDLE_INPUT_SLOT);
        }

        for (Ingredient ingredient : ingredients) {
            Integer slotToConsume = -1;
            for (Integer slotIndex : availableSlots) {
                if (ingredient.test(this.itemHandler.getStackInSlot(slotIndex))) {
                    slotToConsume = slotIndex;
                    break;
                }
            }
            if (slotToConsume != -1) {
                this.itemHandler.extractItem(slotToConsume, 1, false);
                availableSlots.remove(slotToConsume);
            }
        }

        // --- 結果生成ロジック ---
        NonNullList<ItemStack> results = recipe.getResults();
        for (int i = 0; i < results.size(); i++) {
            ItemStack recipeResult = results.get(i).copy();
            int targetSlot = (i == 0) ? TOP_OUTPUT_SLOT : BOTTOM_OUTPUT_SLOT;

            ItemStack existingStack = this.itemHandler.getStackInSlot(targetSlot);
            if (existingStack.isEmpty()) {
                this.itemHandler.setStackInSlot(targetSlot, recipeResult);
            } else {
                existingStack.grow(recipeResult.getCount());
            }
        }
    }
    // --- ▲▲▲▲▲ craftItem メソッド (修正版) ▲▲▲▲▲ ---
}



