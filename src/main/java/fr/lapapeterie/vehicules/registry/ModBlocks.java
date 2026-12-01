package fr.lapapeterie.vehicules.registry;

import fr.lapapeterie.vehicules.LaPapeterieVehicules;
import fr.lapapeterie.vehicules.block.PompeBlock;
import fr.lapapeterie.vehicules.block.PrefectureBlock;
import fr.lapapeterie.vehicules.block.PriceBoardBlock;
import fr.lapapeterie.vehicules.block.StructurePartBlock;
import fr.lapapeterie.vehicules.block.RadarBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, LaPapeterieVehicules.MODID);

    public static final RegistryObject<Block> POMPE = BLOCKS.register("pompe_a_essence",
            () -> new PompeBlock(metal(MapColor.COLOR_RED).lightLevel(s -> 6).noOcclusion()));
    public static final RegistryObject<Block> RADAR = BLOCKS.register("radar_fixe",
            () -> new RadarBlock(metal(MapColor.COLOR_GRAY)));
    public static final RegistryObject<Block> PREFECTURE = BLOCKS.register("borne_prefecture",
            () -> new PrefectureBlock(metal(MapColor.SNOW).lightLevel(s -> 4)));
    public static final RegistryObject<Block> TOTEM = BLOCKS.register("totem_prix",
            () -> new PriceBoardBlock(metal(MapColor.COLOR_ORANGE).noOcclusion()));
    /** Partie invisible des structures multi-blocs (pompe, totem). */
    public static final RegistryObject<Block> PARTIE = BLOCKS.register("partie_structure",
            () -> new StructurePartBlock(metal(MapColor.METAL).noOcclusion().noLootTable()));

    private static BlockBehaviour.Properties metal(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(5.0F, 1200.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL);
    }

    private ModBlocks() {}
}
