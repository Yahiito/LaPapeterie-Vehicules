package fr.lapapeterie.vehicules.station;

import fr.lapapeterie.vehicules.block.PompeBlockEntity;
import fr.lapapeterie.vehicules.block.PriceBoardBlockEntity;
import fr.lapapeterie.vehicules.config.VehiclesConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Positions des totems et des pompes chargés côté serveur, pour relier les pompes
 * au totem de leur station et propager les changements de prix.
 */
public final class StationRegistry {
    private static final Map<ResourceKey<Level>, Set<BlockPos>> TOTEMS = new HashMap<>();
    private static final Map<ResourceKey<Level>, Set<BlockPos>> PUMPS = new HashMap<>();

    private StationRegistry() {}

    public static void addTotem(Level level, BlockPos pos) {
        TOTEMS.computeIfAbsent(level.dimension(), k -> new HashSet<>()).add(pos.immutable());
    }

    public static void removeTotem(Level level, BlockPos pos) {
        Set<BlockPos> set = TOTEMS.get(level.dimension());
        if (set != null) {
            set.remove(pos);
        }
    }

    public static void addPump(Level level, BlockPos pos) {
        PUMPS.computeIfAbsent(level.dimension(), k -> new HashSet<>()).add(pos.immutable());
    }

    public static void removePump(Level level, BlockPos pos) {
        Set<BlockPos> set = PUMPS.get(level.dimension());
        if (set != null) {
            set.remove(pos);
        }
    }

    public static void clear() {
        TOTEMS.clear();
        PUMPS.clear();
    }

    /** Totem le plus proche appartenant au même gérant que la pompe, dans le rayon de station. */
    @Nullable
    public static PriceBoardBlockEntity totemFor(PompeBlockEntity pump) {
        Level level = pump.getLevel();
        if (level == null) {
            return null;
        }
        Set<BlockPos> set = TOTEMS.get(level.dimension());
        if (set == null) {
            return null;
        }
        double radius = VehiclesConfig.STATION_RADIUS.get();
        double best = radius * radius;
        PriceBoardBlockEntity result = null;
        for (BlockPos pos : set) {
            double distance = pos.distSqr(pump.getBlockPos());
            if (distance <= best && level.isLoaded(pos)
                    && level.getBlockEntity(pos) instanceof PriceBoardBlockEntity totem
                    && Objects.equals(totem.getOwner(), pump.getOwner())) {
                best = distance;
                result = totem;
            }
        }
        return result;
    }

    /** Pompes qui pourraient dépendre d'un totem (à rafraîchir après un changement de prix). */
    public static List<PompeBlockEntity> pumpsAround(Level level, BlockPos center) {
        List<PompeBlockEntity> result = new ArrayList<>();
        Set<BlockPos> set = PUMPS.get(level.dimension());
        if (set == null) {
            return result;
        }
        double radius = VehiclesConfig.STATION_RADIUS.get() * 2.0;
        for (BlockPos pos : new ArrayList<>(set)) {
            if (pos.distSqr(center) <= radius * radius && level.isLoaded(pos)
                    && level.getBlockEntity(pos) instanceof PompeBlockEntity pump) {
                result.add(pump);
            }
        }
        return result;
    }
}
