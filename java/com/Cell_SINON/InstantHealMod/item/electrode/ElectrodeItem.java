package com.Cell_SINON.InstantHealMod.item.electrode;

import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

// ★★★ abstract class として定義します ★★★
public abstract class ElectrodeItem extends Item {

    public ElectrodeItem(Properties pProperties, int maxDurability) {
        // 各電極の「最大耐久値」を、子クラスから受け取れるようにします
        super(pProperties.defaultDurability(maxDurability));
    }

    // --- (耐久値バーの描画ロジックは、すべての子クラスで共通です) ---

    @Override
    public boolean isBarVisible(ItemStack pStack) {
        return pStack.isDamaged(); // ダメージを受けた時だけバーを表示
    }

    @Override
    public int getBarWidth(ItemStack pStack) {
        return Math.round(13.0F - (float)pStack.getDamageValue() * 13.0F / (float)this.getMaxDamage(pStack));
    }

    @Override
    public int getBarColor(ItemStack pStack) {
        float stackMaxDamage = this.getMaxDamage(pStack);
        float f = Math.max(0.0F, (stackMaxDamage - (float)pStack.getDamageValue()) / stackMaxDamage);
        return Mth.hsvToRgb(f / 3.0F, 1.0F, 1.0F);
    }
}