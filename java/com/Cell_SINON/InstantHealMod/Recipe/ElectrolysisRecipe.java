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
import net.minecraftforge.common.util.RecipeMatcher;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ElectrolysisRecipe implements Recipe<SimpleContainer> {

    private final ResourceLocation id;
    private final NonNullList<Ingredient> inputItems;
    private final NonNullList<ItemStack> outputItems;
    private final int processTime;

    public ElectrolysisRecipe(ResourceLocation id, NonNullList<Ingredient> ingredients, NonNullList<ItemStack> outputs, int processTime) {
        this.id = id;
        this.inputItems = ingredients;
        this.outputItems = outputs;
        this.processTime = processTime;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return this.inputItems;
    }

    @Override
    public boolean matches(SimpleContainer pContainer, Level pLevel) {
        if (pLevel.isClientSide()) { return false; }

        // ★★★★★ ここからが、1.20.1での正しい判定ロジックです ★★★★★

        // 1. レシピが本当に必要としている材料のリストを作成します
        List<Ingredient> requiredIngredients = new ArrayList<>();
        for (Ingredient ingredient : this.inputItems) {
            if (!ingredient.isEmpty()) {
                requiredIngredients.add(ingredient);
            }
        }

        // 2. インベントリに入っている、空ではないアイテムのリストを作成します
        List<ItemStack> itemsInSlots = new ArrayList<>();
        for (int i = 0; i < pContainer.getContainerSize(); ++i) {
            ItemStack itemstack = pContainer.getItem(i);
            if (!itemstack.isEmpty()) {
                itemsInSlots.add(itemstack);
            }
        }

        // 3. 「本当に必要な材料の数」と「インベントリ内のアイテムの数」が一致するかをまず確認します
        if (requiredIngredients.size() != itemsInSlots.size()) {
            return false;
        }

        // 4. 数が一致していれば、RecipeMatcherの静的メソッド `findMatches` を使って、材料がすべて揃っているかを確認します
        // このメソッドは、一致する組み合わせが見つかればnull以外を、見つからなければnullを返します。
        return RecipeMatcher.findMatches(itemsInSlots, requiredIngredients) != null;
    }

    public NonNullList<ItemStack> getResults() { return outputItems; }
    public int getProcessTime() {
        return this.processTime;
    }

    @Override public ItemStack assemble(SimpleContainer p, RegistryAccess r) { return ItemStack.EMPTY; }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(RegistryAccess r) { return outputItems.isEmpty() ? ItemStack.EMPTY : outputItems.get(0).copy(); }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return Serializer.INSTANCE; }
    @Override public RecipeType<?> getType() { return Type.INSTANCE; }

    public static class Type implements RecipeType<ElectrolysisRecipe> {
        public static final Type INSTANCE = new Type();
        public static final String ID = "electrolysis";
    }
    @SuppressWarnings({ "unchecked", "removal" })

    public static class Serializer implements RecipeSerializer<ElectrolysisRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID = new ResourceLocation(InstantHealMod.MOD_id, "electrolysis");

        @Override
        public ElectrolysisRecipe fromJson(ResourceLocation pRecipeId, JsonObject pSerializedRecipe) {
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

            int processTime = GsonHelper.getAsInt(pSerializedRecipe, "processtime", 300);
            return new ElectrolysisRecipe(pRecipeId, inputs, outputs, processTime);
        }

        @Override
        public @Nullable ElectrolysisRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            NonNullList<Ingredient> inputs = NonNullList.withSize(buf.readVarInt(), Ingredient.EMPTY);
            for(int i = 0; i < inputs.size(); i++) { inputs.set(i, Ingredient.fromNetwork(buf)); }
            NonNullList<ItemStack> outputs = NonNullList.withSize(buf.readVarInt(), ItemStack.EMPTY);
            for(int i = 0; i < outputs.size(); i++) { outputs.set(i, buf.readItem()); }
            int processTime = buf.readInt();
            return new ElectrolysisRecipe(id, inputs, outputs, processTime);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, ElectrolysisRecipe recipe) {
            buf.writeVarInt(recipe.inputItems.size());
            for (Ingredient ing : recipe.getIngredients()) { ing.toNetwork(buf); }
            buf.writeVarInt(recipe.outputItems.size());
            for (ItemStack stack : recipe.getResults()) { buf.writeItem(stack); }
            buf.writeInt(recipe.processTime);
        }
    }
}