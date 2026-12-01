package fr.lapapeterie.vehicules.registry;

import fr.lapapeterie.vehicules.LaPapeterieVehicules;
import fr.lapapeterie.vehicules.item.CarteGriseItem;
import fr.lapapeterie.vehicules.item.RadarMobileItem;
import fr.lapapeterie.vehicules.item.StationLinkerItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, LaPapeterieVehicules.MODID);

    public static final RegistryObject<Item> POMPE = ITEMS.register("pompe_a_essence",
            () -> new BlockItem(ModBlocks.POMPE.get(), new Item.Properties()));
    public static final RegistryObject<Item> TOTEM = ITEMS.register("totem_prix",
            () -> new BlockItem(ModBlocks.TOTEM.get(), new Item.Properties()));
    public static final RegistryObject<Item> RADAR = ITEMS.register("radar_fixe",
            () -> new BlockItem(ModBlocks.RADAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> PREFECTURE = ITEMS.register("borne_prefecture",
            () -> new BlockItem(ModBlocks.PREFECTURE.get(), new Item.Properties()));
    public static final RegistryObject<Item> OUTIL_LIAISON = ITEMS.register("outil_liaison",
            () -> new StationLinkerItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> CARTE_GRISE = ITEMS.register("carte_grise",
            () -> new CarteGriseItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> RADAR_MOBILE = ITEMS.register("radar_mobile",
            () -> new RadarMobileItem(new Item.Properties().stacksTo(1)));

    private ModItems() {}
}
