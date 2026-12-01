package fr.lapapeterie.vehicules.client;

import fr.lapapeterie.vehicules.LaPapeterieVehicules;
import fr.lapapeterie.vehicules.client.fines.FinesClient;
import fr.lapapeterie.vehicules.client.render.PompeRenderer;
import fr.lapapeterie.vehicules.client.render.PriceBoardRenderer;
import fr.lapapeterie.vehicules.registry.ModBlockEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Initialisation côté client. */
public final class ClientEvents {
    private ClientEvents() {}

    @Mod.EventBusSubscriber(modid = LaPapeterieVehicules.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        private ModEvents() {}

        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(ModBlockEntities.POMPE.get(), PompeRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntities.TOTEM.get(), PriceBoardRenderer::new);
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
