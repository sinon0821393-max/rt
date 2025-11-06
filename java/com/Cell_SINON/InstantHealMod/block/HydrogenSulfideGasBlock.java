package com.Cell_SINON.InstantHealMod.block;

import com.Cell_SINON.InstantHealMod.regi.InstantHealModBlocks;
import com.Cell_SINON.InstantHealMod.regi.InstantHealModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class HydrogenSulfideGasBlock extends Block {
    // ガスの濃度/寿命を管理するためのプロパティ (7が最大、1で消える)
    public static final IntegerProperty DENSITY = IntegerProperty.create("density", 1, 7);

    public HydrogenSulfideGasBlock(Properties pProperties) {
        // 親クラスに渡す前に、プロパティをさらに変更する
        super(pProperties.randomTicks());
        this.registerDefaultState(this.stateDefinition.any().setValue(DENSITY, 7));
    }

    // ブロックがランダムなタイミングで更新(tick)されるようにする
    @Override
    public boolean isRandomlyTicking(BlockState pState) {
        return true;
    }


    private boolean reactWithWater(Level level, BlockPos pos) {
        boolean waterFound = false;
        // まず、周囲6方向に水があるかどうかだけをチェック
        for (Direction direction : Direction.values()) {
            if (level.getFluidState(pos.relative(direction)).is(Fluids.WATER)) {
                waterFound = true;
                break;
            }
        }

        // もし水が見つかったら、攻撃的な反応プロセスを開始
        if (waterFound) {
            // サーバーサイドでのみブロックを実際に変更
            if (!level.isClientSide) {

                // 1. 反応の中心である、元のガスブロックを硫酸に変える
                level.setBlock(pos, InstantHealModBlocks.SULFURIC_ACID_BLOCK.get().defaultBlockState(), 3);

                // 2. さらに、周囲3x3x3の範囲をスキャン
                for (BlockPos checkPos : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                    // もしその場所が水（水源または水流、水位に関わらず）なら
                    if (level.getFluidState(checkPos).is(Fluids.WATER)) {
                        // それも問答無用で硫酸の源泉に変える
                        level.setBlock(checkPos, InstantHealModBlocks.SULFURIC_ACID_BLOCK.get().defaultBlockState(), 2);
                    }
                }
                // 3. 化学反応の音を再生
                level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.0F);
            }
            return true; // 反応が起きたことを示す
        }

        return false; // 水は見つからなかった
    }

    // --- ▼▼▼ 新しいメソッドを3つ追加 ▼▼▼ ---

    /**
     * ブロックを設置しようとした時の挙動
     * これにより、ガスのある空間にブロックを置けなくする
     */
    @Override
    public boolean canBeReplaced(BlockState pState, net.minecraft.world.item.context.BlockPlaceContext pUseContext) {
        // ★★★ いかなる場合でも false を返すように変更 ★★★
        // これにより、スニーク中であっても、このガスブロックを他のブロックで上書きできなくなります。
        return false;
    }

    /**
     * ピストンなどで押された時の挙動
     * これにより、ガスが上書きされたり押し出されたりするのを防ぐ
     */
//    @Override
//    public PushReaction getPistonPushReaction(BlockState pState) {
//        return PushReaction.BLOCK; // ガスを「動かせないブロック」として振る舞わせる
//    }

    /**
     * プレイヤーが右クリックした時の挙動
     * これが、ガラス瓶でガスをすくう処理の本体
     */
    @Override
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        ItemStack heldItem = pPlayer.getItemInHand(pHand);

        // プレイヤーが手にガラス瓶を持っている場合のみ処理
        if (heldItem.is(Items.GLASS_BOTTLE)) {

            // サーバーサイドでのみ処理を実行
            if (!pLevel.isClientSide) {
                int currentDensity = pState.getValue(DENSITY);

                // 濃度を1下げる
                int newDensity = currentDensity - 1;

                // もし濃度が0以下になるなら、ガスブロックを消滅させる
                if (newDensity <= 0) {
                    pLevel.setBlock(pPos, Blocks.AIR.defaultBlockState(), 3);
                } else {
                    // そうでなければ、濃度を下げた状態でブロックを更新
                    pLevel.setBlock(pPos, pState.setValue(DENSITY, newDensity), 3);
                }

                // ガラス瓶を1つ消費
                if (!pPlayer.getAbilities().instabuild) {
                    heldItem.shrink(1);
                }

                // 硫化水素入り瓶をプレイヤーに与える
                ItemStack gasBottle = new ItemStack(InstantHealModItems.HYDROGEN_SULFIDE_BOTTLE.get());
                if (!pPlayer.getInventory().add(gasBottle)) {
                    // インベントリがいっぱいなら、その場にドロップ
                    pPlayer.drop(gasBottle, false);
                }

                // すくう音を再生
                pLevel.playSound(null, pPos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            return InteractionResult.sidedSuccess(pLevel.isClientSide);
        }

        // ガラス瓶以外で右クリックした場合は、何も起こらない
        return InteractionResult.PASS;
    }
    // --- ▲▲▲ 新しいメソッドはここまで ▲▲▲ ---

    @Override
    public void tick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
        // ここで実際にブロックを硫酸に置き換える
        pLevel.setBlock(pPos, InstantHealModBlocks.SULFURIC_ACID_BLOCK.get().defaultBlockState(), 2);
    }
    // --- ▲▲▲ 追記はここまで ▲▲▲ ---







    // ランダムティックごとの処理 (ガスの拡散と消滅)
    @Override
    public void randomTick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {


        if (checkForWaterAndReact(pLevel, pPos)) {
            return;
        }
        // --- 1. 水や雨との反応 ---
        if (this.reactWithWater(pLevel, pPos)) {
            return; // 反応が起きたら、それ以降の拡散処理などは行わない
        }

        if (pLevel.isRainingAt(pPos) && pLevel.canSeeSky(pPos)) {
            BlockPos.MutableBlockPos mutablePos = pPos.mutable();
            while (mutablePos.getY() > pLevel.getMinBuildHeight()) {
                mutablePos.move(Direction.DOWN);
                BlockState stateBelow = pLevel.getBlockState(mutablePos);
                if (stateBelow.isSolidRender(pLevel, mutablePos)) {
                    BlockPos placePos = mutablePos.above();
                    if (pLevel.getBlockState(placePos).canBeReplaced()) {
                        pLevel.setBlock(placePos, InstantHealModBlocks.SULFURIC_ACID_BLOCK.get().defaultBlockState(), 2);
                    }
                    pLevel.setBlock(pPos, Blocks.AIR.defaultBlockState(), 2);
                    return;
                }
                if (!pLevel.getBlockState(mutablePos).isAir()) break;
            }
            pLevel.setBlock(pPos, Blocks.AIR.defaultBlockState(), 2);
            return;
        }

        // --- 2. 硫酸源からの距離による消滅 ---
        boolean nearSulfuricAcid = false;
        int searchRadius = 4;
        for (BlockPos checkPos : BlockPos.betweenClosed(pPos.offset(-searchRadius, -searchRadius, -searchRadius), pPos.offset(searchRadius, searchRadius, searchRadius))) {
            if (pLevel.getBlockState(checkPos).is(InstantHealModBlocks.SULFURIC_ACID_BLOCK.get())) {
                nearSulfuricAcid = true;
                break;
            }
        }
        if (!nearSulfuricAcid) {
            if (pRandom.nextBoolean()) {
                pLevel.setBlock(pPos, Blocks.AIR.defaultBlockState(), 2);
                return;
            }
        }

        // --- 3. 重力による下降、拡散、濃度低下 ---
        int currentDensity = pState.getValue(DENSITY);

        BlockPos posBelow = pPos.below();

        // --- ▼▼▼ 周囲への拡散ロジックを、以下のように変更 ▼▼▼ ---

        // 周囲への拡散ロジック（下方向と水平方向を優先しつつ、たまに上にも拡散）
        Direction chosenDir;

        // 5回に1回(20%)の確率で、上方向への拡散を試みる
        if (pRandom.nextInt(4) == 0) {
            chosenDir = Direction.UP;
        } else {
            // それ以外(80%)の場合は、下または水平方向へ拡散する
            Direction[] heavyDirections = {Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
            chosenDir = heavyDirections[pRandom.nextInt(heavyDirections.length)];
        }

        BlockPos adjacentPos = pPos.relative(chosenDir);

        // もし選ばれた方向が空気ブロックなら、そこに拡散する
        if (pLevel.getBlockState(adjacentPos).isAir()) {
            // 拡散先のガスは濃度を1つ下げる
            pLevel.setBlock(adjacentPos, this.defaultBlockState().setValue(DENSITY, Math.max(1, currentDensity - 1)), 2);
        }
        // --- ▲▲▲ 拡散ロジックの変更はここまで ▲▲▲ ---
    }
    // エンティティが通り抜けられるように、当たり判定をなくす
    @Override
    public VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return net.minecraft.world.phys.shapes.Shapes.empty();
    }

    // ブロックの見た目を半透明にする（クライアント側での設定が必要）
    @Override
    public float getShadeBrightness(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
        return 1.0F;
    }

    @Override
    public boolean propagatesSkylightDown(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
        return true;
    }

    // state containerにプロパティを追加
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(DENSITY);
    }

    // ★★★ 硫酸の時と同じく、エンティティが中に入ったことを検知する ★★★
    @Override
    public void entityInside(BlockState pState, Level pLevel, BlockPos pPos, Entity pEntity) {
        // 新しいNBTタグ "in_h2s_gas" をエンティティに付与する
        pEntity.getPersistentData().putInt("in_h2s_gas", 10);
        super.entityInside(pState, pLevel, pPos, pEntity);
    }

    @Override
    public void neighborChanged(BlockState pState, Level pLevel, BlockPos pPos, Block pBlock, BlockPos pFromPos, boolean pIsMoving) {
        if (!pLevel.isClientSide) {
            // 隣接ブロックが変わった時も、周囲に水がないかチェックし、反応させる
            this.reactWithWater(pLevel, pPos);
        }
        super.neighborChanged(pState, pLevel, pPos, pBlock, pFromPos, pIsMoving);
    }
    // --- ▲▲▲ 新しいメソッドはここまで ▲▲▲ ---

    // --- ▼▼▼ 水をチェックするためのヘルパーメソッドを新しく作成 ▼▼▼ ---
    /**
     * 指定した座標の周囲6方向をチェックし、水（水源または水流）があるかどうかを返す
     * @return 水があれば true, なければ false
     */

    // --- ▲▲▲ ヘルパーメソッドはここまで ▲▲▲ ---

    @Override
    public void onPlace(BlockState pState, Level pLevel, BlockPos pPos, BlockState pOldState, boolean pIsMoving) {
        if (!pLevel.isClientSide) {
            // 置かれた瞬間に、周囲に水がないかチェックし、反応させる
            this.reactWithWater(pLevel, pPos);
        }
        super.onPlace(pState, pLevel, pPos, pOldState, pIsMoving);
    }

    // --- ▲▲▲ 追記はここまで ▲▲▲ ---






    private boolean checkForWaterAndReact(Level level, BlockPos pos) {
        boolean waterFound = false;
        // まず、周囲に水があるかどうかだけをチェック
        for (Direction direction : Direction.values()) {
            if (level.getFluidState(pos.relative(direction)).is(Fluids.WATER)) {
                waterFound = true;
                break;
            }
        }

        // もし水が見つかったら、反応プロセスを開始
        if (waterFound) {
            // サーバーサイドでのみブロックを実際に変更
            if (!level.isClientSide) {
                // 反応の中心である、元のガスブロックを硫酸に変える
                level.setBlock(pos, InstantHealModBlocks.SULFURIC_ACID_BLOCK.get().defaultBlockState(), 3);

                // さらに、周囲3x3x3の範囲をスキャン
                for (BlockPos checkPos : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                    // もしその場所が水（水源または水流）なら、それも硫酸に変える
                    if (level.getFluidState(checkPos).is(Fluids.WATER)) {
                        level.setBlock(checkPos, InstantHealModBlocks.SULFURIC_ACID_BLOCK.get().defaultBlockState(), 2);
                    }
                }
                // 化学反応の音を再生
                level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.0F);
            }
            return true; // 反応が起きたことを示す
        }

        return false; // 水は見つからなかった
    }








}
