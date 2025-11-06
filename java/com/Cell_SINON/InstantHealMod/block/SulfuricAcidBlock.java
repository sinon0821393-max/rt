package com.Cell_SINON.InstantHealMod.block;

import com.Cell_SINON.InstantHealMod.regi.InstantHealModBlocks;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModItems;
import com.Cell_SINON.InstantHealMod.regi.ModDamageTypes; // ★ 作成したクラスをimport
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.Supplier;

import static com.Cell_SINON.InstantHealMod.block.HydrogenSulfideGasBlock.DENSITY;

public class SulfuricAcidBlock extends LiquidBlock {
    public SulfuricAcidBlock(Supplier<? extends FlowingFluid> pFluid, Properties pProperties) {
        super(pFluid, pProperties);
    }

    @Override
    public void entityInside(BlockState pState, Level pLevel, BlockPos pPos, Entity pEntity) {
        // ★★★ ダメージを与えるのではなく、カスタムNBTタグに時間を記録する ★★★
        // "in_sulfuric_acid" という名前のNBTタグに、値として 10 をセットする
        // この値は、エンティティが硫酸の外に出た後、何ティック効果が続くかを意味する
        pEntity.getPersistentData().putInt("in_sulfuric_acid", 10);

        super.entityInside(pState, pLevel, pPos, pEntity);
    }

    // --- ▼▼▼ 以下のメソッドを追記 ▼▼▼ ---

    /**
     * このブロックがランダムティックを受け取るように設定する
     */
    @Override
    public boolean isRandomlyTicking(BlockState pState) {
        // 水源ブロックの場合のみ、ガスを発生させるようにする
        // (流れの途中の液体ブロックまでガスを発生させると処理が重くなるため)
        return pState.getValue(LEVEL) == 0;
    }

    /**
     * ランダムティックごとに呼び出される処理
     */
    @Override
    public void randomTick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
        // 50%の確率でガスを発生させる（この確率を調整して発生頻度を変える）
        if (pRandom.nextInt(2) == 0) {

            // 1. ガスを発生させる座標をランダムに決定する
            //    現在の硫酸ブロックの周囲3x3x3の範囲
            BlockPos gasPos = pPos.offset(
                    pRandom.nextInt(3) - 1, // -1, 0, 1 のいずれか
                    1,                      // 基本的に上方向に発生させる
                    pRandom.nextInt(3) - 1  // -1, 0, 1 のいずれか
            );

            // 2. もしその座標が空気ブロックなら、ガスを設置する
            if (pLevel.getBlockState(gasPos).isAir()) {
                // 最も濃度の濃いガスを設置
                pLevel.setBlock(gasPos, InstantHealModBlocks.HYDROGEN_SULFIDE_GAS_BLOCK.get().defaultBlockState(), 2);
            }
        }

        super.randomTick(pState, pLevel, pPos, pRandom);
    }
    // --- ▲▲▲ 追記はここまで ▲▲▲ ---

    // --- ▼▼▼ 以下の `use` メソッドを追記 ▼▼▼ ---

    /**
     * プレイヤーがこのブロックを右クリックした時の処理
     */

    @Override
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        ItemStack itemInHand = pPlayer.getItemInHand(pHand);

        // プレイヤーが手に持っているのがガラス瓶かどうかをチェック
        if (itemInHand.is(Items.GLASS_BOTTLE)) {
            // サーバー側でのみ処理を実行
            if (!pLevel.isClientSide) {
                // ガラス瓶を1つ消費
                itemInHand.shrink(1);

                // 硫酸入り瓶をプレイヤーに与える
                ItemStack sulfuricAcidBottle = new ItemStack(InstantHealModItems.SULFURIC_ACID_BOTTLE.get());
                if (!pPlayer.getInventory().add(sulfuricAcidBottle)) {
                    // インベントリがいっぱいなら、その場にドロップ
                    pPlayer.drop(sulfuricAcidBottle, false);
                }

                // 水を汲む音を再生
                pLevel.playSound(null, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F);
            }
            // アクションが成功したことを伝える
            return InteractionResult.sidedSuccess(pLevel.isClientSide);
        }

        // ガラス瓶以外でクリックした場合は、通常の動作（バケツで汲むなど）を許可
        return super.use(pState, pLevel, pPos, pPlayer, pHand, pHit);
    }

    // --- ▼▼▼ 以下のメソッドを追記 ▼▼▼ ---

    /**
     * ブロックの周りで、ランダムなアニメーション（パーティクルなど）を発生させる。
     * このメソッドはクライアントサイドでのみ呼び出される。
     */
    @Override
    public void animateTick(BlockState pState, Level pLevel, BlockPos pPos, RandomSource pRandom) {
        // 水源ブロックの場合のみ、煙を発生させる
        if (pState.getValue(LEVEL) == 0) {

            // 煙を発生させる確率 (数値が小さいほど頻度が高い)
            // 例えば 4 なら、約25%の確率で毎ティック煙が出る
            if (pRandom.nextInt(5) == 0) {

                // 煙が発生する中心座標を計算（液面の少し上）
                double d0 = (double)pPos.getX() + 0.5D;
                double d1 = (double)pPos.getY() + 0.8D; // 液面の高さに合わせて調整
                double d2 = (double)pPos.getZ() + 0.5D;

                // ★★★ ここで、発生させるパーティクルの種類を選ぶ ★★★
                // バニラには多種多様なパーティクルが用意されている

                // 候補1: 焚き火の煙 (CAMPFIRE_COSY_SMOKE)
                //       ゆっくりと立ち上る、濃いめの煙
                pLevel.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, d0, d1, d2, 0.0D, 0.07D, 0.0D);

                // 候補2: 大きな煙 (LARGE_SMOKE)
                //       モワッと広がる、より大きな煙
//                 pLevel.addParticle(ParticleTypes.LARGE_SMOKE, d0, d1, d2, 0.0D, 0.0D, 0.0D);

                // 候補3: 白い灰 (WHITE_ASH)
                //       火山灰のように舞い上がる、白い粒子
//                 pLevel.addParticle(ParticleTypes.WHITE_ASH, d0, d1, d2, 0.0D, 0.05D, 0.0D);

                // 候補4: ダメージポーションのパーティクル (EFFECT)
                //       紫色の不気味な渦巻き。いかにも危険な雰囲気になる
//                 pLevel.addParticle(ParticleTypes.EFFECT, d0, d1, d2, 0.0D, 0.0D, 0.0D);
            }
        }
    }
    // --- ▲▲▲ 追記はここまで ▲▲▲ ---


}

