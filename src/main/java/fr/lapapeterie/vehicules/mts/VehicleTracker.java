package fr.lapapeterie.vehicules.mts;

import fr.lapapeterie.vehicules.LaPapeterieVehicules;
import minecrafttransportsimulator.entities.instances.EntityVehicleF_Physics;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Mémorise le dernier conducteur de chaque véhicule.
 * Sert à vérifier qu'un joueur a bien conduit le véhicule qu'il veut immatriculer.
 */
@Mod.EventBusSubscriber(modid = LaPapeterieVehicules.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VehicleTracker {
    private static final Map<UUID, UUID> LAST_DRIVER = new HashMap<>();
    private static int ticks;

    private VehicleTracker() {}

    @Nullable
    public static UUID lastDriver(UUID vehicle) {
        return LAST_DRIVER.get(vehicle);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ++ticks % 20 != 0) {
            return;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        for (ServerLevel level : server.getAllLevels()) {
            try {
                for (EntityVehicleF_Physics vehicle : MtsBridge.vehicles(level)) {
                    UUID driver = MtsBridge.driver(vehicle);
                    if (driver != null) {
                        LAST_DRIVER.put(MtsBridge.id(vehicle), driver);
                    }
                }
            } catch (RuntimeException e) {
                LaPapeterieVehicules.LOGGER.debug("Suivi des véhicules impossible dans {}", level.dimension().location(), e);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        LAST_DRIVER.clear();
    }
}
