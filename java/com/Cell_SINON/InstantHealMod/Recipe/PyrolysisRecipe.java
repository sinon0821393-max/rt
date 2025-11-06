package com.Cell_SINON.InstantHealMod.Recipe;

import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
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
import java.util.ArrayList;
import javax.annotation.Nullable;



public class PyrolysisRecipe implements Recipe<SimpleContainer> {

    private final ResourceLocation id;
    private final Ingredient input;
    private final int processTime;
    private final NonNullList<ItemStack> outputItems;



    public PyrolysisRecipe(ResourceLocation id, Ingredient ingredient, NonNullList<ItemStack> outputs, int processTime) {
        this.id = id;
        this.input = ingredient;
        this.outputItems = outputs;
        this.processTime = processTime; // ★★★ 2. コンストラクタで受け取る ★★★
    }

    /** ★★★ 3. processTimeを取得するゲッターを追加 ★★★ */
    public int getProcessTime() {
        return this.processTime;
    }


    @Override
    public boolean matches(SimpleContainer pContainer, Level pLevel) {
        if (pLevel.isClientSide()) { return false; }


        return input.test(pContainer.getItem(0));
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, input);
    }

    public NonNullList<ItemStack> getResults() {
        return this.outputItems;
    }



    @Override public ItemStack assemble(SimpleContainer pContainer, RegistryAccess pRegistryAccess) {
        return ItemStack.EMPTY;
    }


    @Override public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return true;
    }


    @Override public ItemStack getResultItem(RegistryAccess pRegistryAccess) {
        return outputItems.isEmpty() ? ItemStack.EMPTY : outputItems.get(0).copy();
    }

    @Override public ResourceLocation getId() {
        return id;
    }


    @Override public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }


    @Override public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public static class Type implements RecipeType<PyrolysisRecipe> {
        public static final Type INSTANCE = new Type();
        public static final String ID = "pyrolysis";
    }
    @SuppressWarnings({ "unchecked", "removal" })

    public static class Serializer implements RecipeSerializer<PyrolysisRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID = new ResourceLocation(InstantHealMod.MOD_id, "pyrolysis");

        @Override
        public PyrolysisRecipe fromJson(ResourceLocation pRecipeId, JsonObject pSerializedRecipe) {

            Ingredient input = Ingredient.fromJson(GsonHelper.getAsJsonObject(pSerializedRecipe, "ingredient"));


            JsonArray resultsJson = GsonHelper.getAsJsonArray(pSerializedRecipe, "results");
            NonNullList<ItemStack> outputs = NonNullList.create();
            for (JsonElement element : resultsJson) {
                outputs.add(ShapedRecipe.itemStackFromJson(element.getAsJsonObject()));
            }
            int processtime = GsonHelper.getAsInt(pSerializedRecipe, "processtime", 200);

            return new PyrolysisRecipe(pRecipeId, input, outputs, processtime);
        }

        @Override
        public @Nullable PyrolysisRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            Ingredient input = Ingredient.fromNetwork(pBuffer);
            NonNullList<ItemStack> outputs = NonNullList.withSize(pBuffer.readVarInt(), ItemStack.EMPTY);
            for(int i = 0; i < outputs.size(); i++) {
                outputs.set(i, pBuffer.readItem());
            }

            int processtime = pBuffer.readInt();
            return new PyrolysisRecipe(pRecipeId, input, outputs, processtime);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, PyrolysisRecipe pRecipe) {
            pRecipe.input.toNetwork(pBuffer);
            pBuffer.writeVarInt(pRecipe.outputItems.size());
            for (ItemStack stack : pRecipe.getResults()) { pBuffer.writeItem(stack); }
            pBuffer.writeInt(pRecipe.getProcessTime());
        }
    }
}