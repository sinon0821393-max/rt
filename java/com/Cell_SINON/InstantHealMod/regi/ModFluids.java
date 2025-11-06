package com.Cell_SINON.InstantHealMod.regi;

import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static com.Cell_SINON.InstantHealMod.regi.ModFluidTypes.SULFURIC_ACID_TYPE;

public class ModFluids {
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(ForgeRegistries.FLUIDS, InstantHealMod.MOD_id);

    // 硫酸の「水源」
    public static final RegistryObject<FlowingFluid> SOURCE_SULFURIC_ACID = FLUIDS.register("sulfuric_acid",
            () -> new ForgeFlowingFluid.Source(ModFluids.SULFURIC_ACID_PROPERTIES));

    // 硫酸の「流れ」
    public static final RegistryObject<FlowingFluid> FLOWING_SULFURIC_ACID = FLUIDS.register("flowing_sulfuric_acid",
            () -> new ForgeFlowingFluid.Flowing(ModFluids.SULFURIC_ACID_PROPERTIES));

    // RegistryObjectを直接渡すのではなく、「get()を呼び出す処理」そのもの (Supplier) を渡す
    public static final ForgeFlowingFluid.Properties SULFURIC_ACID_PROPERTIES = new ForgeFlowingFluid.Properties(
            // FluidTypeを参照するようにする
            ModFluidTypes.SULFURIC_ACID_TYPE,
            SOURCE_SULFURIC_ACID,
            FLOWING_SULFURIC_ACID
    )
            .slopeFindDistance(2)
            .levelDecreasePerBlock(2)
            // ★★★ .block() と .bucket() の記述をここから削除する ★★★
            .block(() -> InstantHealModBlocks.SULFURIC_ACID_BLOCK.get())
            .bucket(() -> InstantHealModItems.SULFURIC_ACID_BUCKET.get());


    public static void register(IEventBus eventBus) {
        FLUIDS.register(eventBus);
    }
}
