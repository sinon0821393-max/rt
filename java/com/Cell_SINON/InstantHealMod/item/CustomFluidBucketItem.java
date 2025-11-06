package com.Cell_SINON.InstantHealMod.item;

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
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;
import java.util.function.Supplier;

public class CustomFluidBucketItem extends BucketItem {
    private final Supplier<? extends Fluid> fluidSupplier;
    private final Supplier<? extends Item> emptyBucketSupplier;

    public CustomFluidBucketItem(Supplier<? extends Fluid> fluidSupplier, Supplier<? extends Item> emptyBucketSupplier, Properties properties) {
        // 親クラスには fluidSupplier を渡すが、自分でも保持しておく
        super(fluidSupplier, properties);
        this.fluidSupplier = fluidSupplier;
        this.emptyBucketSupplier = emptyBucketSupplier;
    }

    // ★★★ BucketItemのuseメソッドを完全にオーバーライドし、最後の戻り値だけを変更 ★★★
    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pHand) {
        ItemStack itemStackInHand = pPlayer.getItemInHand(pHand);
        // getPlayerPOVHitResult は protected なので、親クラスのメソッドをそのまま使う
        BlockHitResult blockhitresult = getPlayerPOVHitResult(pLevel, pPlayer, ClipContext.Fluid.NONE);

        // --- ここから下は、バニラのBucketItem.use()とほぼ同じロジック ---
        // (液体を設置する部分だけを抜き出して簡略化)

        BlockPos blockpos = blockhitresult.getBlockPos();
        BlockPos blockpos1 = this.canBlockContainFluid(pLevel, blockpos, pLevel.getBlockState(blockpos)) ? blockpos : blockhitresult.getBlockPos().relative(blockhitresult.getDirection());

        if (this.emptyContents(pPlayer, pLevel, blockpos1, blockhitresult)) {
            this.checkExtraContent(pPlayer, pLevel, itemStackInHand, blockpos1);
            if (pPlayer instanceof ServerPlayer) {
                CriteriaTriggers.PLACED_BLOCK.trigger((ServerPlayer)pPlayer, blockpos1, itemStackInHand);
            }

            pPlayer.awardStat(Stats.ITEM_USED.get(this));

            // ★★★ 最大の変更点 ★★★
            // pPlayer.getAbilities().instabuild はクリエイティブモードかどうかをチェック
            // クリエイティブでなければ、新しい「空のガラスバケツ」を返す。
            // ItemUtils.createFilledResult は、スタック数を正しく処理してくれる便利なメソッド。
            return InteractionResultHolder.sidedSuccess(
                    pPlayer.getAbilities().instabuild ? itemStackInHand : new ItemStack(this.emptyBucketSupplier.get()),
                    pLevel.isClientSide()
            );
        } else {
            return InteractionResultHolder.fail(itemStackInHand);
        }
    }
}
