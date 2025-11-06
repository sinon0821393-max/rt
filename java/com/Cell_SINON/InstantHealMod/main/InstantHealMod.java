package com.Cell_SINON.InstantHealMod.main;
import com.Cell_SINON.InstantHealMod.Recipe.ModRecipes;
import com.Cell_SINON.InstantHealMod.regi.*;
import com.Cell_SINON.InstantHealMod.regi.tab.InstantHealTabs;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
@SuppressWarnings({ "unchecked", "removal" })

@Mod(InstantHealMod.MOD_id)
public class InstantHealMod {
    public static final String MOD_id = "instanthealmod";

    public InstantHealMod() {




        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

  InstantHealModBlocks.register(modEventBus);
        InstantHealModPotions.register(modEventBus);
        InstantHealModItems.register(modEventBus);
        ModRecipes.register(modEventBus);
        InstantHealModEntities.register(modEventBus);
        InstantHealModMenuTypes.register(modEventBus);
        InstantHealTabs.register(modEventBus);
        ModFluids.register(modEventBus);
        ModFluidTypes.register(modEventBus);




        modEventBus.register(new PotionsRecipes());
    }

}
