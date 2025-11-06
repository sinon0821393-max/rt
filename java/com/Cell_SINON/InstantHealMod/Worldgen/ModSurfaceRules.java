package com.Cell_SINON.InstantHealMod.Worldgen;

import com.Cell_SINON.InstantHealMod.Worldgen.biome.InstanthealBIomes;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;

public class ModSurfaceRules {

    // 使用するブロックを定義
    private static final SurfaceRules.RuleSource BASALT = makeStateRule(Blocks.BASALT);
    private static final SurfaceRules.RuleSource TUFF = makeStateRule(Blocks.TUFF);
    private static final SurfaceRules.RuleSource VOLCANIC_ASH = makeStateRule(InstantHealModBlocks.VOLCANIC_ASH_BLOCK.get());
    private static final SurfaceRules.RuleSource SULFUR_DEPOSIT = makeStateRule(InstantHealModBlocks.SULFUR_DEPOSIT_BLOCK.get());
    private static final SurfaceRules.RuleSource SULFURIC_ACID = makeStateRule(InstantHealModBlocks.SULFURIC_ACID_BLOCK.get());
    private static final SurfaceRules.RuleSource ORANGE_TERRACOTTA = makeStateRule(Blocks.ORANGE_TERRACOTTA);
    private static final SurfaceRules.RuleSource YELLOW_TERRACOTTA = makeStateRule(Blocks.YELLOW_TERRACOTTA);
    private static final SurfaceRules.RuleSource LIGHT_GRAY_TERRACOTTA = makeStateRule(Blocks.LIGHT_GRAY_TERRACOTTA);
    private static final SurfaceRules.RuleSource COARSE_DIRT = makeStateRule(Blocks.COARSE_DIRT);

    public static SurfaceRules.RuleSource makeRules() {
        // ★★★ "SULFURIC_WASTES" を "SULFURIC_HOT_SPRING" に修正 ★★★
        return SurfaceRules.ifTrue(SurfaceRules.isBiome(InstanthealBIomes.SULFURIC_HOT_SPRING), createSulfuricWastesRule());
    }


    private static SurfaceRules.RuleSource createSulfuricWastesRule() {
        return SurfaceRules.sequence(
                // ルール1: もし水で満たされるべき場所なら、硫酸で満たす
                SurfaceRules.ifTrue(SurfaceRules.waterBlockCheck(-1, 0), SULFURIC_ACID),

                // ルール2: 地表を荒い土にする
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, COARSE_DIRT),

                // ルール3: 地中を凝灰岩にする
                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, TUFF)
        );
    }

    private static SurfaceRules.RuleSource makeStateRule(Block block) {
        return SurfaceRules.state(block.defaultBlockState());
    }
}