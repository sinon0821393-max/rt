
package com.Cell_SINON.InstantHealMod.regi;

import com.Cell_SINON.InstantHealMod.item.*;
import com.Cell_SINON.InstantHealMod.item.electrode.GoldElectrodeItem;
import com.Cell_SINON.InstantHealMod.item.electrode.IronElectrodeItem;
import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import net.minecraft.world.item.*;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class InstantHealModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, InstantHealMod.MOD_id);



    public static final RegistryObject<Item> INSTANTRECOVERYAGENTS = ITEMS.register("instantrecoveryagents",
            () -> new ItemInstantRecoveryagents(new Item.Properties()
                    .stacksTo(20)));
//    回復パック


    public static final RegistryObject<Item> HEROITEM = ITEMS.register("heroitem",
            ()->new FoodEmeraldApple(new Item.Properties().food(Heroitem.HEROITEM)));
//  エメラルドリンゴ





    public static final RegistryObject<Item> MATERIAL = ITEMS.register("material",
            () -> new Item(new Item.Properties().stacksTo(20)));
//    仮材料


    public static final RegistryObject<Item> CHLORINE_BOTTLE = ITEMS.register("chlorine_bottle",
            () -> new Item(new Item.Properties()
                    .stacksTo(1)
                    .craftRemainder(Items.GLASS_BOTTLE)
            ));
//    塩素瓶


    public static final RegistryObject<Item> HYDROGEN_BOTTLE = ITEMS.register("hydrogen_bottle",
            () -> new Item(new Item.Properties()
                    .stacksTo(1)
            ));
    //  水素瓶



    public static final RegistryObject<Item> WASTE_ITEM = ITEMS.register("waste_item",
            () -> new Item(new Item.Properties()));
//廃材

    public static final RegistryObject<Item> FERMENTED_LIQUID_BUCKET = ITEMS.register("fermented_liquid_bucket",
            () -> new Item(new Item.Properties()
                    .stacksTo(1)
                    .craftRemainder(Items.BUCKET)
            ));
    // 発酵液入りバケツ



    public static final RegistryObject<Item> ETHANOL_BOTTLE = ITEMS.register("ethanol_bottle",
            () -> new Item(new Item.Properties().stacksTo(1).craftRemainder(Items.GLASS_BOTTLE)));
//    エタノール瓶



    public static final RegistryObject<Item> WASTE_LIQUID_BUCKET = ITEMS.register("waste_liquid_bucket",
            () -> new Item(new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
//    廃液入りバケツ


    public static final RegistryObject<Item> FERMENTATIONBLOCkITEM = ITEMS.register("fermentationblock",
            ()->new BlockItem(InstantHealModBlocks.FERMENTATIONBLOCK.get(), new Item.Properties()));
//    発酵炉


    public static final RegistryObject<Item> ELECTROLYSIS_BLOCK_ITEM  = ITEMS.register("electrolysis_block",
            ()->new BlockItem(InstantHealModBlocks.ELECTROLYSIS_BLOCK.get(), new Item.Properties()));
//    電気分解機

    public static final RegistryObject<Item> DISTILLER_BLOCK_ITEM = ITEMS.register("distiller_block",
            ()->new BlockItem(InstantHealModBlocks.DISTILLER_BLOCK.get(), new Item.Properties()));
//    蒸留機

    public static final RegistryObject<Item> CHEMICAL_REACTOR_BLOCK_ITEM = ITEMS.register("chemical_reactor_block",
            ()->new BlockItem(InstantHealModBlocks.CHEMICAL_REACTOR_BLOCK.get(), new Item.Properties()));
//    化学反応機

    public static final RegistryObject<Item> PYROLYZER_BLOCK_ITEM  = ITEMS.register("pyrolyzer_block",
            ()->new BlockItem(InstantHealModBlocks.PYROLYZER_BLOCK.get(), new Item.Properties()));
//    熱分解炉



    public static final RegistryObject<Item> IRON_ELECTRODE_ITEM = ITEMS.register("iron_electrode_item",
            ()->new IronElectrodeItem(new Item.Properties()));
//    鉄の電極

    public static final RegistryObject<Item> GOLD_ELECTRODE_ITEM = ITEMS.register("gold_electrode_item",
            ()->new GoldElectrodeItem(new Item.Properties()));
//    金の電極

    public static final RegistryObject<Item> GLASS_BUCKET = ITEMS.register("glass_bucket",
            () -> new CustomEmptyBucketItem(new Item.Properties().stacksTo(16)));
//    ガラスバケツ




    public static final RegistryObject<Item> SULFURIC_ACID_BUCKET = ITEMS.register("sulfuric_acid_bucket",
            () -> new CustomFluidBucketItem(ModFluids.SOURCE_SULFURIC_ACID, GLASS_BUCKET, new Item.Properties().stacksTo(1))
    );
    // 硫酸入りバケツ



    public static final RegistryObject<Item> WATER_GLASS_BUCKET = ITEMS.register("water_glass_bucket",
            () -> new CustomFluidBucketItem(() -> Fluids.WATER, GLASS_BUCKET, new Item.Properties().stacksTo(1))
    );
    // 水入りガラスバケツ



    public static final RegistryObject<Item> LAVA_GLASS_BUCKET = ITEMS.register("lava_glass_bucket",
            () -> new CustomFluidBucketItem(() -> Fluids.LAVA, GLASS_BUCKET, new Item.Properties().stacksTo(1))
    );
    // 溶岩入りガラスバケツ



    public static final RegistryObject<Item> HYDROGEN_SULFIDE_GAS_BLOCK = ITEMS.register("hydrogen_sulfide_gas_block",
            ()->new BlockItem(InstantHealModBlocks.HYDROGEN_SULFIDE_GAS_BLOCK.get(), new Item.Properties()));
//硫化水素ガスブロック


    public static final RegistryObject<Item> HYDROGEN_SULFIDE_BOTTLE = ITEMS.register("hydrogen_sulfide_bottle",
            () -> new Item(new Item.Properties()));
//硫化水素入り瓶

    public static final RegistryObject<Item> SULFURIC_ACID_BOTTLE = ITEMS.register("sulfuric_acid_bottle",
            () -> new Item(new Item.Properties()));
//硫酸入り瓶

    public static final RegistryObject<Item> GAS_MASK = ITEMS.register("gas_mask",
            () -> new ArmorItem(InstantHealModArmorMaterials.GAS_MASK, // 先ほど定義した材質
                    ArmorItem.Type.HELMET,                 // 装備スロットは「頭」
                    new Item.Properties()));
//ガスマスク


    // ★★★ 以下のアイテムを追記 ★★★
    public static final RegistryObject<Item> WOOD_ASH = ITEMS.register("wood_ash",
            () -> new Item(new Item.Properties()));
//木灰


    // 1. 塩化ナトリウム
    public static final RegistryObject<Item> SODIUM_CHLORIDE = ITEMS.register("sodium_chloride",
            () -> new Item(new Item.Properties()));

    // 2. 木灰水入りバケツ
    //    精錬後に空のバケツが返ってくるように、craftRemainder を設定
    public static final RegistryObject<Item> WOOD_ASH_WATER_BUCKET = ITEMS.register("wood_ash_water_bucket",
            () -> new Item(new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    public static final RegistryObject<Item> SULFUR_DEPOSIT_BLOCK  = ITEMS.register("sulfur_deposit_block",
            ()->new BlockItem(InstantHealModBlocks.SULFUR_DEPOSIT_BLOCK.get(), new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }






    public static final String MOD_id = "instanthealmod";




}