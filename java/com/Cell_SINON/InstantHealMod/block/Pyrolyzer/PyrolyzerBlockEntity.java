package com.Cell_SINON.InstantHealMod.block.Pyrolyzer;

import com.Cell_SINON.InstantHealMod.Recipe.PyrolysisRecipe;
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
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;


public class PyrolyzerBlockEntity extends BlockEntity implements MenuProvider {


    private final ItemStackHandler itemHandler = new ItemStackHandler(4);
    private static final int FUEL_SLOT = 0;
    private static final int INPUT_SLOT = 1;
    private static final int OUTPUT_SLOT_1 = 2;
    private static final int OUTPUT_SLOT_2 = 3;

    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();

    protected final ContainerData data;
    private int progress = 0;
    private int maxProgress;
    private int fuelTime = 0;
    private int maxFuelTime = 0;

    public PyrolyzerBlockEntity(BlockPos pPos, BlockState pState) {

        super(InstantHealModEntities.PYROLYZER_BLOCK_ENTITY.get(), pPos, pState);
        this.data = new ContainerData() {
            public int get(int index) {
                return switch (index) {
                    case 0 -> PyrolyzerBlockEntity.this.progress;
                    case 1 -> PyrolyzerBlockEntity.this.maxProgress;
                    case 2 -> PyrolyzerBlockEntity.this.fuelTime;
                    case 3 -> PyrolyzerBlockEntity.this.maxFuelTime;
                    default -> 0;
                };
            }
            public void set(int index, int value) {
                switch (index) {
                    case 0 -> PyrolyzerBlockEntity.this.progress = value;
                    case 1 -> PyrolyzerBlockEntity.this.maxProgress = value;
                    case 2 -> PyrolyzerBlockEntity.this.fuelTime = value;
                    case 3 -> PyrolyzerBlockEntity.this.maxFuelTime = value;
                }
            }
            public int getCount() { return 4; }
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

        return Component.translatable("block.instanthealmod.pyrolyzer");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {

        return new PyrolyzerMenu(pContainerId, pPlayerInventory, this, this.data);
    }

    @Override
    protected void saveAdditional(CompoundTag pTag) {
        pTag.put("inventory", itemHandler.serializeNBT());
        pTag.putInt("pyrolyzer.progress", progress);
        pTag.putInt("pyrolyzer.fuelTime", fuelTime);
        pTag.putInt("pyrolyzer.maxFuelTime", maxFuelTime);
        pTag.putInt("pyrolyzer.max_progress", maxProgress);
        super.saveAdditional(pTag);
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        itemHandler.deserializeNBT(pTag.getCompound("inventory"));
        progress = pTag.getInt("pyrolyzer.progress");
        fuelTime = pTag.getInt("pyrolyzer.fuelTime");
        maxFuelTime = pTag.getInt("pyrolyzer.maxFuelTime");
    }

    public void tick(Level pLevel, BlockPos pPos, BlockState pState) {
        if(pLevel.isClientSide()) { return; }

        boolean isBurning = this.fuelTime > 0;
        boolean hasChanged = false;

        if (isBurning) { this.fuelTime--; }

        Optional<PyrolysisRecipe> recipeOptional = getCurrentRecipe();

        if (recipeOptional.isPresent() && canCraft(recipeOptional.get())) {
            if (this.fuelTime <= 0) {
                int burnTime = ForgeHooks.getBurnTime(this.itemHandler.getStackInSlot(FUEL_SLOT), RecipeType.SMELTING);
                if (burnTime > 0) {
                    this.fuelTime = burnTime;
                    this.maxFuelTime = burnTime;
                    this.itemHandler.extractItem(FUEL_SLOT, 1, false);
                }
            }
            if (this.fuelTime > 0) {

                this.maxProgress = recipeOptional.get().getProcessTime();
                increaseCraftingProgress();
                if (hasProgressFinished()) {
                    craftItem(recipeOptional.get());
                    resetProgress();
                }
            }
        } else {
            resetProgress();
        }

        if (isBurning != (this.fuelTime > 0)) {
            pLevel.setBlock(pPos, pState.setValue(PyrolyzerBlock.LIT, this.fuelTime > 0), 3);
            hasChanged = true;
        }

        if (hasChanged) { setChanged(pLevel, pPos, pState); }
    }

    private boolean hasProgressFinished() { return progress >= maxProgress; }
    private void increaseCraftingProgress() { progress++; }
    private void resetProgress() { progress = 0; }

    private Optional<PyrolysisRecipe> getCurrentRecipe() {

        SimpleContainer inventoryForRecipeSearch = new SimpleContainer(this.itemHandler.getStackInSlot(INPUT_SLOT));
        return this.level.getRecipeManager().getRecipeFor(PyrolysisRecipe.Type.INSTANCE, inventoryForRecipeSearch, this.level);
    }

    private boolean canCraft(PyrolysisRecipe recipe) {
        NonNullList<ItemStack> results = recipe.getResults();
        ItemStack result1 = results.get(0);
        ItemStack result2 = results.get(1);

        ItemStack outputSlot1 = this.itemHandler.getStackInSlot(OUTPUT_SLOT_1);
        ItemStack outputSlot2 = this.itemHandler.getStackInSlot(OUTPUT_SLOT_2);

        boolean topSlotOk = outputSlot1.isEmpty() || (outputSlot1.is(result1.getItem()) && outputSlot1.getCount() + result1.getCount() <= outputSlot1.getMaxStackSize());
        boolean bottomSlotOk = outputSlot2.isEmpty() || (outputSlot2.is(result2.getItem()) && outputSlot2.getCount() + result2.getCount() <= outputSlot2.getMaxStackSize());

        return topSlotOk && bottomSlotOk;
    }

    private void craftItem(PyrolysisRecipe recipe) {
        this.itemHandler.extractItem(INPUT_SLOT, 1, false);

        NonNullList<ItemStack> results = recipe.getResults();
        ItemStack result1 = results.get(0);
        ItemStack result2 = results.get(1);

        this.itemHandler.setStackInSlot(OUTPUT_SLOT_1, new ItemStack(result1.getItem(),
                this.itemHandler.getStackInSlot(OUTPUT_SLOT_1).getCount() + result1.getCount()));
        this.itemHandler.setStackInSlot(OUTPUT_SLOT_2, new ItemStack(result2.getItem(),
                this.itemHandler.getStackInSlot(OUTPUT_SLOT_2).getCount() + result2.getCount()));
    }
}
