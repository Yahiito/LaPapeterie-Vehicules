package fr.lapapeterie.vehicules.registry;

import fr.lapapeterie.vehicules.LaPapeterieVehicules;
import fr.lapapeterie.vehicules.block.PompeBlockEntity;
import fr.lapapeterie.vehicules.block.PriceBoardBlockEntity;
import fr.lapapeterie.vehicules.block.RadarBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, LaPapeterieVehicules.MODID);

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<PompeBlockEntity>> POMPE = BLOCK_ENTITIES.register("pompe_a_essence",
            () -> BlockEntityType.Builder.of(PompeBlockEntity::new, ModBlocks.POMPE.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<PriceBoardBlockEntity>> TOTEM = BLOCK_ENTITIES.register("totem_prix",
            () -> BlockEntityType.Builder.of(PriceBoardBlockEntity::new, ModBlocks.TOTEM.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<RadarBlockEntity>> RADAR = BLOCK_ENTITIES.register("radar_fixe",
            () -> BlockEntityType.Builder.of(RadarBlockEntity::new, ModBlocks.RADAR.get()).build(null));

    private ModBlockEntities() {}
}
