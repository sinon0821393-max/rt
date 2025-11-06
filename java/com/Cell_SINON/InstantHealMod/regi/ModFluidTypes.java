package com.Cell_SINON.InstantHealMod.regi;

import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.common.SoundAction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.joml.Vector3f;

public class ModFluidTypes {
    public static final ResourceLocation WATER_STILL_RL = new ResourceLocation("block/water_still");
    public static final ResourceLocation WATER_FLOWING_RL = new ResourceLocation("block/water_flow");
    public static final ResourceLocation WATER_OVERLAY_RL = new ResourceLocation("block/water_overlay");

    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, InstantHealMod.MOD_id);

    public static final RegistryObject<FluidType> SULFURIC_ACID_TYPE = register("sulfuric_acid",
            FluidType.Properties.create().lightLevel(2).density(15).temperature(300)
                    .sound(SoundAction.get("drink"), SoundEvents.GENERIC_DRINK));

    private static RegistryObject<FluidType> register(String name, FluidType.Properties properties) {
        return FLUID_TYPES.register(name, () -> new BaseFluidType(WATER_STILL_RL, WATER_FLOWING_RL, WATER_OVERLAY_RL,
                0xFF00FFFF, // ← ここで液体の色を16進数で指定 (例: 黄緑色)
                new Vector3f(153f / 255f, 255f / 255f, 51f / 255f), // 霧の色のRGB
                properties));
    }

    public static void register(IEventBus eventBus) {
        FLUID_TYPES.register(eventBus);
    }
}
