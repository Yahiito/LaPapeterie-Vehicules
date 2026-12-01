package fr.lapapeterie.vehicules.client;

import fr.lapapeterie.vehicules.LaPapeterieVehicules;
import fr.lapapeterie.vehicules.client.fines.FinesClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Initialisation côté client. */
public final class ClientEvents {
    private ClientEvents() {}

    @Mod.EventBusSubscriber(modid = LaPapeterieVehicules.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        private ModEvents() {}

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            if (ModList.get().isLoaded("minephone")) {
                event.enqueueWork(() -> {
                    try {
                        // Chargé par réflexion : l'addon fonctionne sans MinePhone.
                        Class.forName("fr.lapapeterie.vehicules.compat.minephone.MinePhoneCompat")
                                .getMethod("init").invoke(null);
                        LaPapeterieVehicules.LOGGER.info("MinePhone détecté : appli « Amendes » ajoutée au Store.");
                    } catch (Throwable t) {
                        LaPapeterieVehicules.LOGGER.warn("Intégration MinePhone impossible", t);
                    }
                });
            }
        }
    }

    @Mod.EventBusSubscriber(modid = LaPapeterieVehicules.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ForgeEvents {
        private ForgeEvents() {}

        @SubscribeEvent
        public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            FinesClient.clear();
        }
    }
}
