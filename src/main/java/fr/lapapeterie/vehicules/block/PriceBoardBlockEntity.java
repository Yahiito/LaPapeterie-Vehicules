package fr.lapapeterie.vehicules.block;

import fr.lapapeterie.vehicules.registry.ModBlockEntities;
import fr.lapapeterie.vehicules.station.StationPrices;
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
    /** Entreprise MineBusiness propriétaire de la station (vide = le gérant). */
    private String business = "";
    /** Joueur qui a relié les pompes : lui seul (ou un admin) peut changer les prix. */
    @org.jetbrains.annotations.Nullable
    private java.util.UUID linker;
    /** Liste affichée (synchronisée vers les clients). */
    private List<StationPrices.Display> display = new ArrayList<>();

    public PriceBoardBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TOTEM.get(), pos, state);
    }

    public StationPrices prices() {
        return prices;
    }

    public void setLinker(net.minecraft.world.entity.player.Player player) {
        linker = player.getUUID();
        setChanged();
    }

    /** Changer les prix : le joueur qui a relié la station (à défaut le poseur), ou un admin. */
    public boolean canEditPrices(net.minecraft.server.level.ServerPlayer player) {
        if (player.hasPermissions(2)) {
            return true;
        }
        java.util.UUID manager = linker != null ? linker : owner;
        return manager != null && manager.equals(player.getUUID());
    }

    public String getBusiness() {
        return business;
    }

    public void setBusiness(String id) {
        business = id == null ? "" : id;
        setChanged();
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
            display = prices.displayList();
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
        tag.putString("Entreprise", business);
        if (linker != null) {
            tag.putUUID("Lieur", linker);
        }
        tag.put("Affichage", StationPrices.saveDisplay(display));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        prices.load(tag.getCompound("Prix"));
        business = tag.getString("Entreprise");
        linker = tag.hasUUID("Lieur") ? tag.getUUID("Lieur") : null;
        if (tag.contains("NomStation")) {
            stationName = tag.getString("NomStation");
        }
        display = StationPrices.loadDisplay(tag, "Affichage");
    }
}
