package com.Cell_SINON.InstantHealMod.regi;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.Tags;

public class ModTags {
    public static class Items {
        public static final TagKey<Item> ELECTRODES =
                itemTag("electrodes"); // あなたのelectrodeItemグループのタグ

        private static TagKey<Item> itemTag(String name) {
            return TagKey.create(net.minecraft.core.registries.Registries.ITEM, new ResourceLocation(InstantHealMod.MOD_id, name));
        }
    }
}