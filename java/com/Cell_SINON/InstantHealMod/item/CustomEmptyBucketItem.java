package com.Cell_SINON.InstantHealMod.item;

import com.Cell_SINON.InstantHealMod.regi.InstantHealModItems;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.function.Supplier;

import com.Cell_SINON.InstantHealMod.regi.InstantHealModItems;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class CustomEmptyBucketItem extends BucketItem {
    public CustomEmptyBucketItem(Properties builder) {
        super(() -> Fluids.EMPTY, builder);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pHand) {
        ItemStack itemStackInHand = pPlayer.getItemInHand(pHand);
        BlockHitResult blockhitresult = getPlayerPOVHitResult(pLevel, pPlayer, ClipContext.Fluid.SOURCE_ONLY);

        if (blockhitresult.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(itemStackInHand);
        }

        BlockPos blockpos = blockhitresult.getBlockPos();
        BlockState blockstate = pLevel.getBlockState(blockpos);

        // もし見ているブロックが液体をすくい出せるタイプなら
        if (blockstate.getBlock() instanceof BucketPickup bucketpickup) {
            // ブロックから液体をすくい出し、対応する「液体入りアイテム」を取得する
            ItemStack filledStack = bucketpickup.pickupBlock(pLevel, blockpos, blockstate);

            // もし、何かがすくえたなら
            if (!filledStack.isEmpty()) {
                pPlayer.awardStat(Stats.ITEM_USED.get(this));
                bucketpickup.getPickupSound().ifPresent(p_150709_ -> pPlayer.playSound(p_150709_, 1.0F, 1.0F));
                pLevel.gameEvent(pPlayer, GameEvent.FLUID_PICKUP, blockpos);

                // ★★★ ここからが、バニラ液体をMODのバケツに変換する魔法 ★★★
                ItemStack finalBucket;
                // pickupBlockが返したアイテムが、バニラの水バケツなら
                if (filledStack.is(net.minecraft.world.item.Items.WATER_BUCKET)) {
                    finalBucket = new ItemStack(InstantHealModItems.WATER_GLASS_BUCKET.get());
                    // pickupBlockが返したアイテムが、バニラの溶岩バケツなら
                } else if (filledStack.is(net.minecraft.world.item.Items.LAVA_BUCKET)) {
                    finalBucket = new ItemStack(InstantHealModItems.LAVA_GLASS_BUCKET.get());
                    // それ以外（MODの液体など）なら、そのまま使う
                } else {
                    finalBucket = filledStack;
                }

                // ★★★ プレイヤーに正しいアイテムを返すための、最も安全な方法 ★★★
                ItemStack resultStack = ItemUtils.createFilledResult(itemStackInHand, pPlayer, finalBucket);
                return InteractionResultHolder.sidedSuccess(resultStack, pLevel.isClientSide());
            }
        }

        return InteractionResultHolder.fail(itemStackInHand);
    }
}