package com.Cell_SINON.InstantHealMod.datagen;

import com.Cell_SINON.InstantHealMod.Worldgen.ModBiomeModifiers;
import com.Cell_SINON.InstantHealMod.Worldgen.ModFeatures;
import com.Cell_SINON.InstantHealMod.Worldgen.ModPlacedFeatures;
import com.Cell_SINON.InstantHealMod.Worldgen.biome.InstanthealBIomes;
import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryBuilder;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class ModWorldGenProvider extends DatapackBuiltinEntriesProvider {
    // ここで、コードで定義したすべてのワールド生成関連のクラスを「束」にします
    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            // 1番目: 「何を作るか」(ConfiguredFeature)
            .add(Registries.CONFIGURED_FEATURE, ModFeatures::bootstrap)

            // 2番目: 「どこに置くか」(PlacedFeature)
            .add(Registries.PLACED_FEATURE, ModPlacedFeatures::bootstrap)

            // 3番目: 上記2つを使って「バイオーム」を組み立てる
            .add(Registries.BIOME, InstanthealBIomes::bootstrap)

            // (これは他と依存関係がないので、どこにあっても良い)
            .add(ForgeRegistries.Keys.BIOME_MODIFIERS, ModBiomeModifiers::bootstrap);

    public ModWorldGenProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, BUILDER, Set.of(InstantHealMod.MOD_id));
    }
}
