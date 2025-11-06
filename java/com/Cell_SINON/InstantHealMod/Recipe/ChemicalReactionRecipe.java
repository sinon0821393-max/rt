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
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.RecipeMatcher;


import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ChemicalReactionRecipe implements Recipe<SimpleContainer> {



    private final ResourceLocation id;
    private final NonNullList<Ingredient> inputItems;
    private final NonNullList<ItemStack> outputItems;
    private final int processTime;

    public ChemicalReactionRecipe(NonNullList<Ingredient> ingredients, NonNullList<ItemStack> outputs, ResourceLocation id, int processTime) {
        this.id = id;
        this.inputItems = ingredients;
        this.outputItems = outputs;
        this.processTime = processTime;
    }


    public int getProcessTime() {
        return this.processTime;
    }


    // --- ▼▼▼▼▼ matches メソッド (修正版) ▼▼▼▼▼ ---
    @Override
    public boolean matches(SimpleContainer pContainer, Level pLevel) {
        if (pLevel.isClientSide()) {
            return false;
        }

        // StackedContents (旧RecipeMatcher) を使って、順序を問わず材料が一致するかを判定
        StackedContents stackedcontents = new StackedContents();
        int itemCount = 0;

        for (int j = 0; j < pContainer.getContainerSize(); ++j) {
            ItemStack itemstack = pContainer.getItem(j);
            if (!itemstack.isEmpty()) {
                itemCount++;
                stackedcontents.accountStack(itemstack, 1);
            }
        }

        // コンテナ内のアイテム数とレシピの材料数が一致し、
        // かつ、レシピの全材料がコンテナ内に存在するかどうかを判定
        return itemCount == this.inputItems.size() && stackedcontents.canCraft(this, null);
    }
    // --- ▲▲▲▲▲ matches メソッド (修正版) ▲▲▲▲▲ ---


    // --- ▼▼▼▼▼ getResults メソッド (安全対策版) ▼▼▼▼▼ ---
    public NonNullList<ItemStack> getResults() {
        // 外部から変更されるのを防ぐため、コピーを返す
        NonNullList<ItemStack> copiedOutputs = NonNullList.create();
        for (ItemStack stack : this.outputItems) {
            copiedOutputs.add(stack.copy());
        }
        return copiedOutputs;
    }
    // --- ▲▲▲▲▲ getResults メソッド (安全対策版) ▲▲▲▲▲ ---

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return this.inputItems;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess p_267052_) {
        return outputItems.get(0).copy();
    }

    @Override
    public ItemStack assemble(SimpleContainer pContainer, RegistryAccess pRegistryAccess) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int p_43999_, int p_44000_) {
        return true;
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

    public static class Type implements RecipeType<ChemicalReactionRecipe> {
        private Type() { }
        public static final Type INSTANCE = new Type();
        public static final String ID = "chemical_reaction";
    }
    @SuppressWarnings({ "unchecked", "removal" })

    public static class Serializer implements RecipeSerializer<ChemicalReactionRecipe> {
        public static final Serializer INSTANCE = new Serializer();

        public static final ResourceLocation ID = new ResourceLocation(InstantHealMod.MOD_id, "chemical_reaction");

        @Override
        public ChemicalReactionRecipe fromJson(ResourceLocation pRecipeId, JsonObject pSerializedRecipe) {
            JsonArray ingredientsJson = GsonHelper.getAsJsonArray(pSerializedRecipe, "ingredients");
            NonNullList<Ingredient> inputs = NonNullList.create();
            for (JsonElement element : ingredientsJson) {
                inputs.add(Ingredient.fromJson(element));
            }


            JsonArray resultsJson = GsonHelper.getAsJsonArray(pSerializedRecipe, "results");
            NonNullList<ItemStack> outputs = NonNullList.create();
            for (JsonElement element : resultsJson) {
                outputs.add(ShapedRecipe.itemStackFromJson(element.getAsJsonObject()));
            }
            int processTime = GsonHelper.getAsInt(pSerializedRecipe, "processtime", 200);


            return new ChemicalReactionRecipe(inputs, outputs, pRecipeId, processTime);
        }

        // --- ▼▼▼▼▼ Serializer ネットワーク処理 (修正版) ▼▼▼▼▼ ---
        @Override
        @Nullable
        public ChemicalReactionRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            int inputCount = pBuffer.readVarInt();
            NonNullList<Ingredient> inputs = NonNullList.withSize(inputCount, Ingredient.EMPTY);
            for (int i = 0; i < inputCount; i++) {
                inputs.set(i, Ingredient.fromNetwork(pBuffer));
            }

            int outputCount = pBuffer.readVarInt();
            NonNullList<ItemStack> outputs = NonNullList.withSize(outputCount, ItemStack.EMPTY);
            for (int i = 0; i < outputCount; i++) {
                outputs.set(i, pBuffer.readItem());
            }
            int processTime = pBuffer.readInt();
            return new ChemicalReactionRecipe(inputs, outputs, pRecipeId, processTime);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, ChemicalReactionRecipe pRecipe) {
            pBuffer.writeVarInt(pRecipe.inputItems.size());
            for (Ingredient ing : pRecipe.getIngredients()) {
                ing.toNetwork(pBuffer);
            }
            pBuffer.writeVarInt(pRecipe.outputItems.size());
            // ★ 出力アイテムの書き込み処理が抜けていたので追記
            for (ItemStack stack : pRecipe.getResults()) {
                pBuffer.writeItem(stack);
                pBuffer.writeInt(pRecipe.getProcessTime());
            }
        }
        // --- ▲▲▲▲▲ Serializer ネットワーク処理 (修正版) ▲▲▲▲▲ ---
    }
}