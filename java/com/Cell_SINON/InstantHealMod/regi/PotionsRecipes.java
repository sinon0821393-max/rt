package com.Cell_SINON.InstantHealMod.regi;


import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.brewing.BrewingRecipe;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

public class PotionsRecipes { @SubscribeEvent
public static void commonSetup(FMLCommonSetupEvent event) {

    event.enqueueWork(() -> {


        BrewingRecipeRegistry.addRecipe(
                new BrewingRecipe(
                        Ingredient.of(PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.AWKWARD)),
                        Ingredient.of(Items.EMERALD),
                        PotionUtils.setPotion(new ItemStack(Items.POTION), InstantHealModPotions.HEROPOTION.get())
                ));

    });}}