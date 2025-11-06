package com.Cell_SINON.InstantHealMod.item.electrode;

public class GoldElectrodeItem extends ElectrodeItem {
    // 鉄の電極の最大耐久値を定義
    private static final int MAX_DURABILITY = 3;

    public GoldElectrodeItem(Properties pProperties) {
        // 親クラス(ElectrodeItem)に、プロパティと最大耐久値を渡します
        super(pProperties, MAX_DURABILITY);
    }
}
