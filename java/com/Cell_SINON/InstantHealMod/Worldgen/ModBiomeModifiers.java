package com.Cell_SINON.InstantHealMod.Worldgen;

import com.Cell_SINON.InstantHealMod.Worldgen.ModFeatures;
import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ForgeBiomeModifiers;
import net.minecraftforge.registries.ForgeRegistries;

public class ModBiomeModifiers {
    public static final ResourceKey<BiomeModifier> ADD_SULFURIC_HOT_SPRING = registerKey("add_sulfuric_hot_spring");

    public static void bootstrap(BootstapContext<BiomeModifier> context) {
        var placedFeatures = context.lookup(Registries.PLACED_FEATURE);

        context.register(ADD_SULFURIC_HOT_SPRING, new ForgeBiomeModifiers.AddFeaturesBiomeModifier(
                // どのバイオームに追加するか (例: オーバーワールド全体)
                context.lookup(Registries.BIOME).getOrThrow(BiomeTags.IS_OVERWORLD),

                // ★★★ 参照先を ModPlacedFeatures に修正 ★★★
                // どの「配置計画書」を追加するか
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.LAKE_SULFURIC_ACID_PLACED_KEY)),

                // どの生成段階で追加するか
                GenerationStep.Decoration.LAKES
        ));
    }

    private static ResourceKey<BiomeModifier> registerKey(String name) {
        return ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, new ResourceLocation(InstantHealMod.MOD_id, name));
    }
}