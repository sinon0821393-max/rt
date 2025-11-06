package com.Cell_SINON.InstantHealMod.datagen;


import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.CompletableFuture;

@Mod.EventBusSubscriber(modid = InstantHealMod.MOD_id, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        // ★★★ この一行を追加してください ★★★
        generator.addProvider(event.includeServer(), new ModWorldGenProvider(packOutput, lookupProvider));


        // ... (もし他のプロバイダーがあれば、それはそのまま)
    }

}
