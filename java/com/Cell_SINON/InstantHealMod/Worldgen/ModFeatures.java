package com.Cell_SINON.InstantHealMod.Worldgen;

import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModBlocks;
import net.minecraft.advancements.critereon.TagPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext; // BootstapContextをimport
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor; // VerticalAnchorをimport
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.LakeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.SpruceFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.ForkingTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.placement.*;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;

public class ModFeatures {

    // --- キーの定義 ---
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAKE_SULFURIC_ACID_KEY = registerKey("lake_sulfuric_acid");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DISK_ORANGE_TERRACOTTA_KEY = registerKey("disk_orange_terracotta");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DISK_YELLOW_TERRACOTTA_KEY = registerKey("disk_yellow_terracotta");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DISK_LIGHT_GRAY_TERRACOTTA_KEY = registerKey("disk_light_gray_terracotta");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_HOT_SPRINGS_KEY = registerKey("trees_hot_springs");

    public static void bootstrap(BootstapContext<ConfiguredFeature<?, ?>> context) {
        // ★★★ 硫酸湖の設計図 (変更なし) ★★★
        context.register(LAKE_SULFURIC_ACID_KEY, new ConfiguredFeature<>(Feature.LAKE,
                new LakeFeature.Configuration(BlockStateProvider.simple(InstantHealModBlocks.SULFURIC_ACID_BLOCK.get()), BlockStateProvider.simple(Blocks.COARSE_DIRT))
        ));


        // ▼▼▼ ここから下が完全な修正箇所です ▼▼▼

        // 黄色のリング
        context.register(DISK_YELLOW_TERRACOTTA_KEY, new ConfiguredFeature<>(Feature.DISK,
                new DiskConfiguration(
                        // 第一引数: stateProvider
                        new RuleBasedBlockStateProvider(
                                BlockStateProvider.simple(Blocks.YELLOW_TERRACOTTA),
                                List.of(new RuleBasedBlockStateProvider.Rule(
                                        BlockPredicate.matchesTag(BlockTags.DIRT),
                                        BlockStateProvider.simple(Blocks.YELLOW_TERRACOTTA)
                                ))
                        ),
                        // 第二引数: target (私が誤って削除していた引数)
                        BlockPredicate.matchesTag(BlockTags.DIRT),
                        // 第三引数: 半径
                        UniformInt.of(4, 7),
                        // 第四引数: Y方向の深さ
                        2
                )
        ));

// 明るい灰色のリング
        context.register(DISK_LIGHT_GRAY_TERRACOTTA_KEY, new ConfiguredFeature<>(Feature.DISK,
                new DiskConfiguration(
                        // 第一引数: stateProvider
                        new RuleBasedBlockStateProvider(
                                BlockStateProvider.simple(Blocks.LIGHT_GRAY_TERRACOTTA),
                                List.of(new RuleBasedBlockStateProvider.Rule(
                                        BlockPredicate.matchesTag(BlockTags.DIRT),
                                        BlockStateProvider.simple(Blocks.LIGHT_GRAY_TERRACOTTA)
                                ))
                        ),
                        // 第二引数: target
                        BlockPredicate.matchesTag(BlockTags.DIRT),
                        // 第三引数: 半径
                        UniformInt.of(6, 9),
                        // 第四引数: Y方向の深さ
                        3
                )
        ));

// ※念のため、オレンジのリングも同じ形式に修正してください
        context.register(DISK_ORANGE_TERRACOTTA_KEY, new ConfiguredFeature<>(Feature.DISK,
                new DiskConfiguration(
                        // 第一引数: stateProvider
                        new RuleBasedBlockStateProvider(
                                BlockStateProvider.simple(Blocks.ORANGE_TERRACOTTA),
                                List.of(new RuleBasedBlockStateProvider.Rule(
                                        BlockPredicate.matchesTag(BlockTags.DIRT),
                                        BlockStateProvider.simple(Blocks.ORANGE_TERRACOTTA)
                                ))
                        ),
                        // 第二引数: target
                        BlockPredicate.matchesTag(BlockTags.DIRT),
                        // 第三引数: 半径
                        UniformInt.of(2, 5),
                        // 第四引数: Y方向の深さ
                        1
                )
        ));

        // ▲▲▲ ここまでが完全な修正箇所です ▲▲▲


        // トウヒの木の設計図 (変更なし)
        context.register(TREES_HOT_SPRINGS_KEY, new ConfiguredFeature<>(Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(
                        BlockStateProvider.simple(Blocks.SPRUCE_LOG),
                        new StraightTrunkPlacer(5, 2, 1),
                        BlockStateProvider.simple(Blocks.SPRUCE_LEAVES),
                        new SpruceFoliagePlacer(UniformInt.of(2, 3), UniformInt.of(0, 2), UniformInt.of(1, 2)),
                        new TwoLayersFeatureSize(2, 0, 2)
                ).build()
        ));
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, new ResourceLocation(InstantHealMod.MOD_id, name));
    }
}