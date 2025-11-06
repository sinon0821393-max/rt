package com.Cell_SINON.InstantHealMod.block.Distiller;

import com.Cell_SINON.InstantHealMod.Recipe.ChemicalReactionRecipe;
import com.Cell_SINON.InstantHealMod.Recipe.DistillationRecipe;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModEntities;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModItems;
import java.util.Optional;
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


public class DistillerBlockEntity extends BlockEntity implements MenuProvider {

    private final ItemStackHandler itemHandler = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public int getSlotLimit(int slot) {
            // もし対象のスロットが BOTTLE_SLOT なら、最大スタック数を1に制限する
            if (slot == BOTTLE_SLOT) {
                return 1;
            }
            // それ以外のスロットは、デフォルトの最大スタック数（通常64）を使用する
            return super.getSlotLimit(slot);
        }
    };
    private static final int FUEL_SLOT = 0;
    private static final int INPUT_SLOT = 1;
    private static final int BOTTLE_SLOT = 2;
    private LazyOptional<IItemHandler> lazyItemHandler = LazyOptional.empty();

    protected final ContainerData data;
    private int progress = 0;
    private int maxProgress = 200;
    private int fuelTime = 0;
    private int maxFuelTime = 0;

    public DistillerBlockEntity(BlockPos pPos, BlockState pState) {
        super(InstantHealModEntities.DISTILLER_BLOCK_ENTITY.get(), pPos, pState);
        this.data = new ContainerData() {
            public int get(int index) {
                return switch (index) {
                    case 0 -> DistillerBlockEntity.this.progress;
                    case 1 -> DistillerBlockEntity.this.maxProgress;
                    case 2 -> DistillerBlockEntity.this.fuelTime;
                    case 3 -> DistillerBlockEntity.this.maxFuelTime;
                    default -> 0;
                };
            }
            public void set(int index, int value) {
                switch (index) {
                    case 0 -> DistillerBlockEntity.this.progress = value;
                    case 1 -> DistillerBlockEntity.this.maxProgress = value;
                    case 2 -> DistillerBlockEntity.this.fuelTime = value;
                    case 3 -> DistillerBlockEntity.this.maxFuelTime = value;
                }
            }
            public int getCount() { return 4; }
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

    @Override public Component getDisplayName() { return Component.translatable("block.instanthealmod.distiller"); }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
        return new DistillerMenu(pContainerId, pPlayerInventory, this, this.data);
    }

    @Override
    protected void saveAdditional(CompoundTag pTag) {

        pTag.put("inventory", itemHandler.serializeNBT());

        pTag.putInt("distiller.progress", progress);
        pTag.putInt("distiller.fuelTime", fuelTime);
        pTag.putInt("distiller.maxFuelTime", maxFuelTime);

        super.saveAdditional(pTag);
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);


        itemHandler.deserializeNBT(pTag.getCompound("inventory"));

        progress = pTag.getInt("distiller.progress");
        fuelTime = pTag.getInt("distiller.fuelTime");
        maxFuelTime = pTag.getInt("distiller.maxFuelTime");
    }


    public void tick(Level pLevel, BlockPos pPos, BlockState pState) {
        if(pLevel.isClientSide()) { return; }

        boolean wasBurning = this.fuelTime > 0;
        boolean hasChanged = false;

        if (wasBurning) { this.fuelTime--; }

        Optional<DistillationRecipe> recipeOptional = getCurrentRecipe();

        if (recipeOptional.isPresent()) {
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

        if (wasBurning != (this.fuelTime > 0)) {

            hasChanged = true;
        }

        if (hasChanged) {
            setChanged(pLevel, pPos, pState);
        }
    }

    private boolean hasProgressFinished() { return progress >= maxProgress; }
    private void increaseCraftingProgress() { progress++; }
    private void resetProgress() { progress = 0; }

    private Optional<DistillationRecipe> getCurrentRecipe() {
        SimpleContainer inventoryForRecipeSearch = new SimpleContainer(
                this.itemHandler.getStackInSlot(INPUT_SLOT),
                this.itemHandler.getStackInSlot(BOTTLE_SLOT)
        );
        return this.level.getRecipeManager().getRecipeFor(DistillationRecipe.Type.INSTANCE, inventoryForRecipeSearch, this.level);
    }

    private void craftItem(DistillationRecipe recipe) {
        NonNullList<ItemStack> results = recipe.getResults();
        ItemStack result1 = results.get(0);
        ItemStack result2 = results.get(1);

        this.itemHandler.setStackInSlot(INPUT_SLOT, result1.copy());
        this.itemHandler.setStackInSlot(BOTTLE_SLOT, result2.copy());
    }
}


