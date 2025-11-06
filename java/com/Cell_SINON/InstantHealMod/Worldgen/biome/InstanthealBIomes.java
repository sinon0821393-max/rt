package com.Cell_SINON.InstantHealMod.Worldgen.biome;

import com.Cell_SINON.InstantHealMod.Worldgen.ModFeatures;

import com.Cell_SINON.InstantHealMod.Worldgen.ModPlacedFeatures;
import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.Musics;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;

public class InstanthealBIomes {
    public static final ResourceKey<Biome> SULFURIC_HOT_SPRING =
            ResourceKey.create(Registries.BIOME, new ResourceLocation(InstantHealMod.MOD_id, "sulfuric_hot_spring"));

    public static void bootstrap(BootstapContext<Biome> context) {
        context.register(SULFURIC_HOT_SPRING, createSulfuricHotSprings(context));
    }

    private static Biome createSulfuricHotSprings(BootstapContext<Biome> context) {
        // --- ステップ1: MOBのスポーン設定 ---
        MobSpawnSettings.Builder spawnBuilder = new MobSpawnSettings.Builder();
        spawnBuilder.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.FOX, 5, 2, 4));
        BiomeDefaultFeatures.commonSpawns(spawnBuilder);

        // --- ステップ2: ワールド生成（Feature）の設定 ---
        BiomeGenerationSettings.Builder generationBuilder = new BiomeGenerationSettings.Builder(
                context.lookup(Registries.PLACED_FEATURE),
                context.lookup(Registries.CONFIGURED_CARVER)
        );

        // デフォルトの地下生成（洞窟、鉱石など）を追加
        globalOverworldGeneration(generationBuilder);
        BiomeDefaultFeatures.addDefaultOres(generationBuilder);

        // ★★★ ここからBOPのロジックを再現 ★★★
        // 1. 湖を追加
        generationBuilder.addFeature(GenerationStep.Decoration.LAKES, ModPlacedFeatures.LAKE_SULFURIC_ACID_PLACED_KEY);

        // 2. リング状のディスクを、内側から外側に向かって追加
        generationBuilder.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, ModPlacedFeatures.DISK_ORANGE_TERRACOTTA_PLACED_KEY);
        generationBuilder.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, ModPlacedFeatures.DISK_YELLOW_TERRACOTTA_PLACED_KEY);
        generationBuilder.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, ModPlacedFeatures.DISK_LIGHT_GRAY_TERRACOTTA_PLACED_KEY);

        // 3. 植生を追加
        generationBuilder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.TREES_HOT_SPRINGS_PLACED_KEY);
        BiomeDefaultFeatures.addDefaultGrass(generationBuilder);
        BiomeDefaultFeatures.addFerns(generationBuilder);


        // --- ステップ3: バイオームの基本情報を定義 ---
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.25f)
                .downfall(0.8f)
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(0x3d7060)   // BOPのホットスプリングの色
                        .waterFogColor(0x4a8873) // BOPのホットスプリングの色
                        .skyColor(12638463)
                        .fogColor(12638463)
                        .backgroundMusic(Musics.createGameMusic(net.minecraft.sounds.SoundEvents.MUSIC_BIOME_LUSH_CAVES))
                        .build())
                .mobSpawnSettings(spawnBuilder.build())
                .generationSettings(generationBuilder.build())
                .build();
    }

    private static void globalOverworldGeneration(BiomeGenerationSettings.Builder builder) {
        BiomeDefaultFeatures.addDefaultCarversAndLakes(builder);
        BiomeDefaultFeatures.addDefaultCrystalFormations(builder);
        BiomeDefaultFeatures.addDefaultMonsterRoom(builder);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(builder);
        BiomeDefaultFeatures.addDefaultSprings(builder);
        BiomeDefaultFeatures.addSurfaceFreezing(builder);
    }
}