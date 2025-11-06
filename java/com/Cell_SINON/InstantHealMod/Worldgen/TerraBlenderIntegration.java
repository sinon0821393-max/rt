package com.Cell_SINON.InstantHealMod.Worldgen;

import com.Cell_SINON.InstantHealMod.Worldgen.biome.VolcanicWastesRegion;
import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import terrablender.api.Regions;
import terrablender.api.SurfaceRuleManager;


@Mod.EventBusSubscriber(modid = InstantHealMod.MOD_id, bus = Mod.EventBusSubscriber.Bus.MOD)
public class TerraBlenderIntegration {

    // ★★★ 2. FMLCommonSetupEventをリッスンするメソッドを作成 ★★★
    // このメソッドは、MODの基本的なセットアップが完了したタイミングで自動的に呼び出されます。
    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        // event.enqueueWork() を使うことで、安全なタイミングで登録処理が実行される
        event.enqueueWork(() -> {
            // この中身は以前と同じです
            System.out.println("DEBUG: Registering TerraBlender regions and rules for " + InstantHealMod.MOD_id);

            // 1. 私たちが作った「地域」をTerraBlenderに登録します。
            Regions.register(new VolcanicWastesRegion(new ResourceLocation(InstantHealMod.MOD_id, "volcanic_wastes"), 2));

            // 2. 私たちが作った「地表ルール」を、オーバーワールドの生成ルールに追加します。
            SurfaceRuleManager.addSurfaceRules(SurfaceRuleManager.RuleCategory.OVERWORLD, InstantHealMod.MOD_id, ModSurfaceRules.makeRules());
        });
    }
}
