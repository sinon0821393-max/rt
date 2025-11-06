package com.Cell_SINON.InstantHealMod.event;

import com.Cell_SINON.InstantHealMod.Worldgen.ModSurfaceRules;
import com.Cell_SINON.InstantHealMod.Worldgen.biome.VolcanicWastesRegion;
import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModBlocks;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModItems;
import com.Cell_SINON.InstantHealMod.regi.ModDamageTypes;
import com.Cell_SINON.InstantHealMod.regi.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.DataGenerator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.GenericEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import terrablender.api.Regions;
import terrablender.api.SurfaceRuleManager;

import static com.Cell_SINON.InstantHealMod.main.InstantHealMod.MOD_id;

// このクラスは両サイドで実行される、FORGEイベントバスを購読する
// bus=... や value=... の指定はしない
@Mod.EventBusSubscriber(modid = MOD_id)
public class ModEvents {


    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        // サーバーサイドのワールドでのみ、Tickの最後に処理を実行
        if (event.phase == TickEvent.Phase.END && !event.level.isClientSide()) {

            // Level を ServerLevel にキャストする
            ServerLevel serverLevel = (ServerLevel) event.level;

            // --- ▼▼▼ これが1.20.1で全エンティティをループする唯一の正しい方法 ▼▼▼ ---
            for (Entity entity : serverLevel.getEntities().getAll()) {

                // 1. エンティティが LivingEntity（ライフを持つ生物）かどうかをチェック
                if (entity instanceof LivingEntity livingEntity) {

                    // 2. ここから下のロジックは、以前のままで、すでに完成しています
                    CompoundTag data = livingEntity.getPersistentData();

                    handleHazardEffects(livingEntity, data);
                }


            }


        }
    }
    // --- ▼▼▼ 以下のメソッドを追加 ▼▼▼ ---

    /**
     * プレイヤーがブロックを右クリックした時に呼び出されるイベント
     */
    @SubscribeEvent
    public static void onFillBucket(FillBucketEvent event) {
        ItemStack emptyBucket = event.getEmptyBucket();

        if (emptyBucket.is(Items.BUCKET)) {
            HitResult target = event.getTarget();
            if (!(target instanceof BlockHitResult blockHitResult)) return;

            BlockPos blockPos = blockHitResult.getBlockPos();
            Level level = event.getLevel();
            Fluid fluid = level.getFluidState(blockPos).getType();

            if (level.getFluidState(blockPos).isSource() && fluid == ModFluids.SOURCE_SULFURIC_ACID.get()) {

                // --- ▼▼▼ ここからが重要な変更点 ▼▼▼ ---

                // 1. プレイヤーのインスタンスを取得する
                Player player = event.getEntity();

                // 2. プレイヤーがサバイバルモードの場合、手持ちのバケツを1つ減らす
                if (!player.getAbilities().instabuild) {
                    player.getItemInHand(event.getEntity().getUsedItemHand()).shrink(1);
                }

                // 3. バケツが溶ける音を再生
                if (!level.isClientSide) {
                    level.playSound(null, blockPos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
                }

                // 4. イベントの結果を「空」に設定
                event.setFilledBucket(ItemStack.EMPTY);

                // 5. イベントを「成功」としてマーク
                event.setResult(Event.Result.ALLOW);

                // 6. バニラの処理をキャンセル
                event.setCanceled(true);

                // --- ▲▲▲ ここまでが変更点 ▲▲▲ ---
            }
            }
        }

    private static void handleHazardEffects(LivingEntity livingEntity, CompoundTag data) {

        // --- 1. ガスマスクを装備しているかどうかのチェック ---
        boolean hasGasMask = livingEntity.getItemBySlot(EquipmentSlot.HEAD).is(InstantHealModItems.GAS_MASK.get());

        // --- 2. 硫酸の処理 ---
        if (data.contains("in_sulfuric_acid") && data.getInt("in_sulfuric_acid") > 0) {

            // ★★★ 硫酸の処理ブロックからは、ガスマスクのチェックを削除 ★★★
            // これにより、ガスマスクを装備していても、硫酸のダメージとエフェクトは必ず受けるようになる

            if (livingEntity.invulnerableTime > 0) {
                livingEntity.invulnerableTime = 0;
            }
            livingEntity.hurt(ModDamageTypes.of(livingEntity.level(), ModDamageTypes.SULFURIC_ACID_DAMAGE), 2.0F);

            livingEntity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60, 1));
            livingEntity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 1));
            livingEntity.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 1));
            livingEntity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 1));
            livingEntity.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 1));

            data.putInt("in_sulfuric_acid", data.getInt("in_sulfuric_acid") - 1);
        }

        // --- 3. 硫化水素ガスの処理 ---
        if (data.contains("in_h2s_gas") && data.getInt("in_h2s_gas") > 0) {

            // ★★★ ガスの処理ブロックでは、ガスマスクのチェックを維持する ★★★
            if (!hasGasMask) {
                // 無敵時間をデフォルトの半分にするロジック
                if (livingEntity.invulnerableTime == 0) {
                    livingEntity.hurt(ModDamageTypes.of(livingEntity.level(), ModDamageTypes.HYDROGEN_SULFIDE_DAMAGE), 1.0F);
                    livingEntity.invulnerableTime = 10;

                    livingEntity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60, 0));
                    livingEntity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                    livingEntity.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
                    livingEntity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
                    livingEntity.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
                }
            }
            data.putInt("in_h2s_gas", data.getInt("in_h2s_gas") - 1);
        }
    }



    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(()-> {
            Regions.register(new VolcanicWastesRegion(
                    new ResourceLocation(
                            MOD_id, "overworld"
                    ),
                    7));

            SurfaceRuleManager.addSurfaceRules(SurfaceRuleManager.RuleCategory.OVERWORLD,
                    MOD_id, ModSurfaceRules.makeRules());
        });


    }


}




