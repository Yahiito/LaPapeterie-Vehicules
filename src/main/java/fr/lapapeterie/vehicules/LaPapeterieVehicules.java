package fr.lapapeterie.vehicules;

import com.mojang.logging.LogUtils;
import fr.lapapeterie.vehicules.config.VehiclesConfig;
import fr.lapapeterie.vehicules.network.ModNetwork;
import fr.lapapeterie.vehicules.registry.ModBlockEntities;
import fr.lapapeterie.vehicules.registry.ModBlocks;
import fr.lapapeterie.vehicules.registry.ModCreativeTabs;
import fr.lapapeterie.vehicules.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * La Papeterie - Véhicules : addon pour Immersive Vehicles.
 * Radars, cartes grises (immatriculation) et stations-service payantes.
 */
@Mod(LaPapeterieVehicules.MODID)
public class LaPapeterieVehicules {
    public static final String MODID = "lapapeterie_vehicules";
    public static final Logger LOGGER = LogUtils.getLogger();

    public LaPapeterieVehicules() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        modBus.addListener(this::commonSetup);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, VehiclesConfig.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
        event.enqueueWork(fr.lapapeterie.vehicules.mts.PhoneBluetooth::init);
    }
}
