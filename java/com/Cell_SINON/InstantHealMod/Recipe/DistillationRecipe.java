package com.Cell_SINON.InstantHealMod.Recipe;

import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import com.google.gson.JsonElement;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class DistillationRecipe implements Recipe<SimpleContainer> {

    private final ResourceLocation id;
    private final NonNullList<Ingredient> inputItems;
    private final NonNullList<ItemStack> outputItems;
    private final int processTime;

    public DistillationRecipe(ResourceLocation id, NonNullList<Ingredient> ingredients, NonNullList<ItemStack> outputs, int processTime) {
        this.id = id;
        this.inputItems = ingredients;
        this.outputItems = outputs;
        this.processTime = processTime;
    }


    @Override
    public boolean matches(SimpleContainer pContainer, Level pLevel) {
        if (pLevel.isClientSide()) {
            return false;
        }


        Ingredient recipe_ing1 = this.inputItems.get(0);
        Ingredient recipe_ing2 = this.inputItems.get(1);


        ItemStack slot_item_1 = pContainer.getItem(0);
        ItemStack slot_item_2 = pContainer.getItem(1);


        if (recipe_ing1.test(slot_item_1) && recipe_ing2.test(slot_item_2)) {
            return true;
        }


        if (recipe_ing1.test(slot_item_2) && recipe_ing2.test(slot_item_1)) {
            return true;
        }

        return false;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return this.inputItems;
    }

    public NonNullList<ItemStack> getResults() {
        return this.outputItems;
    }

    public int getProcessTime() {
        return this.processTime;
    }

    @Override
    public ItemStack assemble(SimpleContainer pContainer, RegistryAccess pRegistryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess pRegistryAccess) {

        return outputItems.isEmpty() ? ItemStack.EMPTY : outputItems.get(1).copy();
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public static class Type implements RecipeType<DistillationRecipe> {
        public static final Type INSTANCE = new Type();
        public static final String ID = "distillation";
    }
    @SuppressWarnings({ "unchecked", "removal" })

    public static class Serializer implements RecipeSerializer<DistillationRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID = new ResourceLocation(InstantHealMod.MOD_id, "distillation");

        @Override
        public DistillationRecipe fromJson(ResourceLocation pRecipeId, JsonObject pSerializedRecipe) {


            JsonArray ingredientsJson = GsonHelper.getAsJsonArray(pSerializedRecipe, "ingredients");
            NonNullList<Ingredient> inputs = NonNullList.withSize(2, Ingredient.EMPTY);
            for(int i = 0; i < ingredientsJson.size(); i++) {
                inputs.set(i, Ingredient.fromJson(ingredientsJson.get(i)));
            }



            JsonArray resultsJson = GsonHelper.getAsJsonArray(pSerializedRecipe, "results");
            NonNullList<ItemStack> outputs = NonNullList.withSize(2, ItemStack.EMPTY);
            for(int i = 0; i < resultsJson.size(); i++) {
                outputs.set(i, ShapedRecipe.itemStackFromJson(resultsJson.get(i).getAsJsonObject()));
            }

            int processTime = GsonHelper.getAsInt(pSerializedRecipe, "processtime", 600);
            return new DistillationRecipe(pRecipeId, inputs, outputs, processTime);
        }

        @Override
        public @Nullable DistillationRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            NonNullList<Ingredient> inputs = NonNullList.withSize(pBuffer.readVarInt(), Ingredient.EMPTY);
            for(int i = 0; i < inputs.size(); i++) { inputs.set(i, Ingredient.fromNetwork(pBuffer)); }
            NonNullList<ItemStack> outputs = NonNullList.withSize(pBuffer.readVarInt(), ItemStack.EMPTY);
            for(int i = 0; i < outputs.size(); i++) { outputs.set(i, pBuffer.readItem()); }
            int processTime = pBuffer.readInt();
            return new DistillationRecipe(pRecipeId, inputs, outputs, processTime);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, DistillationRecipe pRecipe) {
            pBuffer.writeVarInt(pRecipe.inputItems.size());
            for (Ingredient ing : pRecipe.getIngredients()) { ing.toNetwork(pBuffer); }
            pBuffer.writeVarInt(pRecipe.outputItems.size());
            for (ItemStack stack : pRecipe.getResults()) { pBuffer.writeItem(stack); }
            pBuffer.writeInt(pRecipe.getProcessTime());
        }
    }
}