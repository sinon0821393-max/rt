package com.Cell_SINON.InstantHealMod.regi;

import com.Cell_SINON.InstantHealMod.block.ChemicalReactor.ChemicalReactorMenu;
import com.Cell_SINON.InstantHealMod.block.Distiller.DistillerMenu;
//import com.Cell_SINON.InstantHealMod.block.Electrolysis.ElectrolysisMenu;
//import com.Cell_SINON.InstantHealMod.block.Pyrolysis.PyrolysisMenu;
//import com.Cell_SINON.InstantHealMod.block.fermentation.FermentationMenu;
import com.Cell_SINON.InstantHealMod.block.Electrolysis.ElectrolysisMenu;
import com.Cell_SINON.InstantHealMod.block.Fermentation.FermentationMenu;
import com.Cell_SINON.InstantHealMod.block.Pyrolyzer.PyrolyzerMenu;
import com.Cell_SINON.InstantHealMod.main.InstantHealMod;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.IContainerFactory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class InstantHealModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, InstantHealMod.MOD_id);

    public static final RegistryObject<MenuType<FermentationMenu>> FERMENTATION_MENU =
            MENUS.register("fermentation_menu", ()-> IForgeMenuType.create(FermentationMenu::new));

    public static final RegistryObject<MenuType<ElectrolysisMenu>> ELECTROLYSIS_MENU =
            MENUS.register("electrolysismenu", ()-> IForgeMenuType.create(ElectrolysisMenu::new));


    public static final RegistryObject<MenuType<DistillerMenu>> DISTILLER_MENU =
          registerMenuType("distiller_menu",  DistillerMenu::new);

    public static final RegistryObject<MenuType<ChemicalReactorMenu>> CHEMICAL_REACTOR_MENU =
            registerMenuType("chemical_reactor_menu", ChemicalReactorMenu::new);

    public static final RegistryObject<MenuType<PyrolyzerMenu>> PYROLYSIS_MENU =
            MENUS.register("pyrolysis_menu", ()-> IForgeMenuType.create(PyrolyzerMenu::new));

    private static <T extends AbstractContainerMenu>RegistryObject<MenuType<T>> registerMenuType(String name, IContainerFactory<T> factory) {
        return MENUS.register(name, ()-> IForgeMenuType.create(factory));
    }



    public static void register(IEventBus eventBus){
        MENUS.register(eventBus);
    }
}
