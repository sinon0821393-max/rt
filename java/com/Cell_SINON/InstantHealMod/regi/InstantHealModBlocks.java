package com.Cell_SINON.InstantHealMod.regi;

import com.Cell_SINON.InstantHealMod.block.ChemicalReactor.Chemical_Reactor_Block;
import com.Cell_SINON.InstantHealMod.block.Distiller.DistillerBlock;
//import com.Cell_SINON.InstantHealMod.block.Electrolysis.ElectrolysisBlock;
//import com.Cell_SINON.InstantHealMod.block.Pyrolysis.PyrolysisBlock;
//import com.Cell_SINON.InstantHealMod.block.fermentation.FermentationBlock;
import com.Cell_SINON.InstantHealMod.block.Electrolysis.ElectrolysisBlock;
import com.Cell_SINON.InstantHealMod.block.Fermentation.FermentationBlock;
import com.Cell_SINON.InstantHealMod.block.HydrogenSulfideGasBlock;
import com.Cell_SINON.InstantHealMod.block.Pyrolyzer.PyrolyzerBlock;
import com.Cell_SINON.InstantHealMod.block.SulfuricAcidBlock;
import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class InstantHealModBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, InstantHealMod.MOD_id);

    public static final RegistryObject<Block> FERMENTATIONBLOCK = BLOCKS.register("fermentationblock", ()-> new FermentationBlock(BlockBehaviour.Properties.of()
            .strength(3.5F)
            .sound(SoundType.STONE)
            .noOcclusion()
            .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> ELECTROLYSIS_BLOCK = BLOCKS.register("electrolysis_block", ()-> new ElectrolysisBlock(BlockBehaviour.Properties.of()
            .strength(3.5F)
            .sound(SoundType.STONE)
            .noOcclusion()
            .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> DISTILLER_BLOCK = BLOCKS.register("distiller_block", ()-> new DistillerBlock(BlockBehaviour.Properties.of()
            .strength(3.5F)
            .sound(SoundType.STONE)
            .noOcclusion()
            .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> CHEMICAL_REACTOR_BLOCK = BLOCKS.register("chemical_reactor_block", ()-> new Chemical_Reactor_Block(BlockBehaviour.Properties.of()
            .strength(3.5F)
            .sound(SoundType.STONE)
            .noOcclusion()
            .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> PYROLYZER_BLOCK = BLOCKS.register("pyrolyzer_block", ()-> new PyrolyzerBlock(BlockBehaviour.Properties.of()
            .strength(3.5F)
            .sound(SoundType.STONE)
            .noOcclusion()
            .requiresCorrectToolForDrops()));




    public static final RegistryObject<LiquidBlock> SULFURIC_ACID_BLOCK = BLOCKS.register("sulfuric_acid_block",
            () -> new SulfuricAcidBlock(ModFluids.SOURCE_SULFURIC_ACID, Block.Properties.copy(Blocks.WATER).noLootTable()));

    public static final RegistryObject<Block> HYDROGEN_SULFIDE_GAS_BLOCK = BLOCKS.register("hydrogen_sulfide_gas_block",
            () -> new HydrogenSulfideGasBlock(Block.Properties.copy(Blocks.AIR).noCollission().noOcclusion()));

    public static final RegistryObject<Block> SULFUR_DEPOSIT_BLOCK = BLOCKS.register("sulfur_deposit_block",
            () -> new Block(Block.Properties.copy(Blocks.SANDSTONE).strength(0.8f)));

    // ★★★ 火山灰ブロックを新しく追加 ★★★
    public static final RegistryObject<Block> VOLCANIC_ASH_BLOCK = BLOCKS.register("volcanic_ash",
            () -> new Block(Block.Properties.copy(Blocks.SAND).strength(0.5f)));

    public static void register(IEventBus eventBus) {

        BLOCKS.register(eventBus);
    }
 }
