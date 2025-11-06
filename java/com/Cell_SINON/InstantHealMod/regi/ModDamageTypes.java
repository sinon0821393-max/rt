package com.Cell_SINON.InstantHealMod.regi;

import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;

public class ModDamageTypes {
    // 1. 私たちがJSONで定義したダメージタイプへの「参照キー」を作成する
    public static final ResourceKey<DamageType> SULFURIC_ACID_DAMAGE = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            new ResourceLocation(InstantHealMod.MOD_id, "sulfuric_acid")
    );

    public static final ResourceKey<DamageType> HYDROGEN_SULFIDE_DAMAGE = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            new ResourceLocation(InstantHealMod.MOD_id, "hydrogen_sulfide")
    );


    // 2. ダメージソースを簡単に取得するためのヘルパーメソッド
    public static DamageSource of(Level level, ResourceKey<DamageType> key) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key));
    }
}
