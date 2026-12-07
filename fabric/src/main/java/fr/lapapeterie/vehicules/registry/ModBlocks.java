package fr.lapapeterie.vehicules.registry;

import fr.lapapeterie.vehicules.LaPapeterieVehicules;
import fr.lapapeterie.vehicules.block.PompeBlock;
import fr.lapapeterie.vehicules.block.PrefectureBlock;
import fr.lapapeterie.vehicules.block.PriceBoardBlock;
import fr.lapapeterie.vehicules.block.RadarBlock;
import fr.lapapeterie.vehicules.block.StructurePartBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Supplier;

/** Blocs (Fabric) : mêmes identifiants et propriétés que la version Forge. */
public final class ModBlocks {
    public static final Supplier<Block> POMPE = register("pompe_a_essence",
            new PompeBlock(metal(MapColor.COLOR_RED).lightLevel(s -> 6).noOcclusion()));
    public static final Supplier<Block> RADAR = register("radar_fixe",
            new RadarBlock(metal(MapColor.COLOR_GRAY)));
    public static final Supplier<Block> PREFECTURE = register("borne_prefecture",
            new PrefectureBlock(metal(MapColor.SNOW).lightLevel(s -> 4)));
    public static final Supplier<Block> TOTEM = register("totem_prix",
            new PriceBoardBlock(metal(MapColor.COLOR_ORANGE).noOcclusion()));
    /** Partie invisible des structures multi-blocs (pompe, totem). */
    public static final Supplier<Block> PARTIE = register("partie_structure",
            new StructurePartBlock(metal(MapColor.METAL).noOcclusion().noLootTable()));

    private static BlockBehaviour.Properties metal(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(5.0F, 1200.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL);
    }

    private static Supplier<Block> register(String id, Block block) {
        Block registered = Registry.register(BuiltInRegistries.BLOCK, new ResourceLocation(LaPapeterieVehicules.MODID, id), block);
        return () -> registered;
    }

    private ModBlocks() {}
}
