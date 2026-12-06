package fr.lapapeterie.vehicules;

import fr.lapapeterie.vehicules.command.FinesCommands;
import fr.lapapeterie.vehicules.command.ImmatCommands;
import fr.lapapeterie.vehicules.fines.FineService;
import fr.lapapeterie.vehicules.fines.PhotoStore;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

@Mod.EventBusSubscriber(modid = LaPapeterieVehicules.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ServerEvents {
    private static int ticks;

    private ServerEvents() {}

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        ImmatCommands.register(event.getDispatcher());
        FinesCommands.register(event.getDispatcher());
    }

    /** Vérifie les échéances des amendes toutes les minutes. */
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && ++ticks % 1200 == 0 && ServerLifecycleHooks.getCurrentServer() != null) {
            FineService.processDeadlines(ServerLifecycleHooks.getCurrentServer());
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PhotoStore.clear();
        fr.lapapeterie.vehicules.station.StationRegistry.clear();
        fr.lapapeterie.vehicules.station.StationNetworks.clear();
    }
}
