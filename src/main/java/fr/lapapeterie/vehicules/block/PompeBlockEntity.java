package fr.lapapeterie.vehicules.block;

import fr.lapapeterie.vehicules.config.VehiclesConfig;
import fr.lapapeterie.vehicules.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

/** Données d'une pompe : gérant et prix au litre fixés par lui. */
public class PompeBlockEntity extends OwnedBlockEntity {
    /** Prix personnalisés (centimes par unité), par nom de carburant. */
    private final Map<String, Long> prices = new HashMap<>();
    /** Chiffre d'affaires cumulé de la pompe (centimes). */
    private long turnover;

    public PompeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POMPE.get(), pos, state);
    }

    public long getPrice(VehiclesConfig.FuelProduct product) {
        return prices.getOrDefault(product.name(), product.defaultPriceCents());
    }

    public void setPrice(String productName, long cents) {
        prices.put(productName, Math.max(0, cents));
        setChanged();
    }

    public long getTurnover() {
        return turnover;
    }

    public void addTurnover(long cents) {
        turnover += cents;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        CompoundTag priceTag = new CompoundTag();
        prices.forEach(priceTag::putLong);
        tag.put("Prix", priceTag);
        tag.putLong("ChiffreAffaires", turnover);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        prices.clear();
        CompoundTag priceTag = tag.getCompound("Prix");
        for (String key : priceTag.getAllKeys()) {
            prices.put(key, priceTag.getLong(key));
        }
        turnover = tag.getLong("ChiffreAffaires");
    }
}
