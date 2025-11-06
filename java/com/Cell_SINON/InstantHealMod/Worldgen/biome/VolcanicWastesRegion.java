package com.Cell_SINON.InstantHealMod.Worldgen.biome;

import com.Cell_SINON.InstantHealMod.Worldgen.biome.InstanthealBIomes; // あなたのBiomeクラスをimport
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.ParameterUtils;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

public class VolcanicWastesRegion extends Region {
    public VolcanicWastesRegion(ResourceLocation name, int weight) {
        super(name, RegionType.OVERWORLD, 4);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        // ★★★ このメソッドを、バニラのClimate.Parameter.spanを直接使う方法に書き換える ★★★

        // --- 火山の麓から斜面にかけての地形を定義 ---
        this.addBiome(mapper,
                new Climate.ParameterPoint(
                        Climate.Parameter.span(0.6f, 1.0f),    // 温度: 暑い
                        Climate.Parameter.span(-1.0f, -0.2f),  // 湿度: 乾燥
                        Climate.Parameter.span(0.3f, 1.0f),    // ★大陸性: 内陸部のみに生成
                        Climate.Parameter.span(0.4f, 1.0f),    // ★侵食: 非常に険しい山岳
                        Climate.Parameter.span(0.5f, 1.0f),    // ★奇妙さ: 周囲から際立った特殊な形状
                        Climate.Parameter.span(0.7f, 1.0f),    // ★深度: 地形全体の標高を高く持ち上げる
                        0L
                ),
                InstanthealBIomes.SULFURIC_HOT_SPRING
        );

        // --- ★クレーターの中心部（湖）の地形を定義★ ---
        this.addBiome(mapper,
                new Climate.ParameterPoint(
                        Climate.Parameter.span(0.7f, 1.0f),    // 温度: 暑い
                        Climate.Parameter.span(-1.0f, -0.2f),  // 湿度: 乾燥
                        Climate.Parameter.span(0.3f, 1.0f),    // ★大陸性: 内陸部
                        Climate.Parameter.span(-0.2f, 0.2f),   // ★侵食: 平坦にする（窪地の底）
                        Climate.Parameter.span(0.7f, 1.0f),    // ★奇妙さ
                        Climate.Parameter.span(0.0f, 0.4f),    // ★深度: 標高を少し下げる（窪ませるための鍵）
                        0L
                ),
                InstanthealBIomes.SULFURIC_HOT_SPRING
        );
    }
}