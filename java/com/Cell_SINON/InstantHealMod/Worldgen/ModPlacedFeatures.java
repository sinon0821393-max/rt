package com.Cell_SINON.InstantHealMod.Worldgen;

import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModBlocks;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.LakeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.SpruceFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.placement.*;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;

public class ModPlacedFeatures {
    // --- キーの定義 ---
    public static final ResourceKey<PlacedFeature> LAKE_SULFURIC_ACID_PLACED_KEY = registerKey("lake_sulfuric_acid_placed");
    public static final ResourceKey<PlacedFeature> DISK_ORANGE_TERRACOTTA_PLACED_KEY = registerKey("disk_orange_terracotta_placed");
    public static final ResourceKey<PlacedFeature> DISK_YELLOW_TERRACOTTA_PLACED_KEY = registerKey("disk_yellow_terracotta_placed");
    public static final ResourceKey<PlacedFeature> DISK_LIGHT_GRAY_TERRACOTTA_PLACED_KEY = registerKey("disk_light_gray_terracotta_placed");
    public static final ResourceKey<PlacedFeature> TREES_HOT_SPRINGS_PLACED_KEY = registerKey("trees_hot_springs_placed");

    public static void bootstrap(BootstapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        // ★★★ ここから、すべての登録を context.register を直接使う形に修正 ★★★

        // 硫酸湖の配置計画
        context.register(LAKE_SULFURIC_ACID_PLACED_KEY, new PlacedFeature(
                configuredFeatures.getOrThrow(ModFeatures.LAKE_SULFURIC_ACID_KEY),
                List.of(RarityFilter.onAverageOnceEvery(4), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome())
        ));

        // オレンジのリングの配置計画
        context.register(DISK_ORANGE_TERRACOTTA_PLACED_KEY, new PlacedFeature(
                configuredFeatures.getOrThrow(ModFeatures.DISK_ORANGE_TERRACOTTA_KEY),
                List.of(CountPlacement.of(1), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome())
        ));
        // 黄色のリングの配置計画
        context.register(DISK_YELLOW_TERRACOTTA_PLACED_KEY, new PlacedFeature(
                configuredFeatures.getOrThrow(ModFeatures.DISK_YELLOW_TERRACOTTA_KEY),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome())
        ));
        // 明るい灰色のリングの配置計画
        context.register(DISK_LIGHT_GRAY_TERRACOTTA_PLACED_KEY, new PlacedFeature(
                configuredFeatures.getOrThrow(ModFeatures.DISK_LIGHT_GRAY_TERRACOTTA_KEY),
                List.of(CountPlacement.of(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome())
        ));

        // トウヒの木の配置計画
        context.register(TREES_HOT_SPRINGS_PLACED_KEY, new PlacedFeature(
                configuredFeatures.getOrThrow(ModFeatures.TREES_HOT_SPRINGS_KEY),
                // VegetationPlacements.treePlacement はそれ自体が List を返すので、そのまま渡す
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(5, 0.1f, 1))
        ));
    }

    // --- ヘルパーメソッド ---
    private static ResourceKey<PlacedFeature> registerKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, new ResourceLocation(InstantHealMod.MOD_id, name));
    }

    private static void register(BootstapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key, Holder<ConfiguredFeature<?, ?>> feature, PlacementModifier... modifiers) {
        context.register(key, new PlacedFeature(feature, List.of(modifiers)));
    }
}
