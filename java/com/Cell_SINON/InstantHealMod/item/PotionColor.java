package com.Cell_SINON.InstantHealMod.item;

import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModPotions;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = InstantHealMod.MOD_id, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)

public class PotionColor {    @SubscribeEvent
public static void registerItemColors(RegisterColorHandlersEvent.Item event) {


    int heroPotionColor = 0x36F2B5; // 例：エメラルドグリーン


    event.getItemColors().register(

            (itemStack, tintIndex) -> {


                if (tintIndex > 0){
                    return -1;
                }

                Potion potion = PotionUtils.getPotion(itemStack);


                if (potion == InstantHealModPotions.HEROPOTION.get()) {

                    return heroPotionColor;
                }


                return PotionUtils.getColor(itemStack);
            },

            Items.POTION

    );
}
}

