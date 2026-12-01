package fr.lapapeterie.vehicules.block;

import fr.lapapeterie.vehicules.registry.ModBlockEntities;
import fr.lapapeterie.vehicules.station.StationPrices;
import fr.lapapeterie.vehicules.station.StationRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/** Totem de prix : prix de la station et nom affiché, partagés avec les pompes du même gérant. */
public class PriceBoardBlockEntity extends OwnedBlockEntity {
    public static final int MAX_NAME = 20;

    private final StationPrices prices = new StationPrices();
    private String stationName = "LA PAPETERIE";
    /** Liste affichée (synchronisée vers les clients). */
    private List<StationPrices.Display> display = new ArrayList<>();

    public PriceBoardBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TOTEM.get(), pos, state);
    }

    public StationPrices prices() {
        return prices;
    }

    public String getStationName() {
        return stationName;
    }

    public void setStationName(String name) {
        String trimmed = name.trim();
        stationName = trimmed.isEmpty() ? "LA PAPETERIE" : trimmed.substring(0, Math.min(MAX_NAME, trimmed.length()));
    }

    public List<StationPrices.Display> getDisplay() {
        return display;
    }

    /** Recalcule la liste affichée (après un changement de prix ou de config). */
    public void refreshDisplay() {
        display = prices.displayList();
        sync();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            StationRegistry.addTotem(level, worldPosition);
            display = prices.displayList();
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && !level.isClientSide) {
            StationRegistry.removeTotem(level, worldPosition);
        }
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (level != null && !level.isClientSide) {
            StationRegistry.removeTotem(level, worldPosition);
        }
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(2.5, 0, 2.5).expandTowards(0, 5, 0);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Prix", prices.save());
        tag.putString("NomStation", stationName);
        tag.put("Affichage", StationPrices.saveDisplay(display));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        prices.load(tag.getCompound("Prix"));
        if (tag.contains("NomStation")) {
            stationName = tag.getString("NomStation");
        }
        display = StationPrices.loadDisplay(tag, "Affichage");
    }
}
