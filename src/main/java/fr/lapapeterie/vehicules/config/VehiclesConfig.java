package fr.lapapeterie.vehicules.config;

import fr.lapapeterie.economie.money.MoneyFormat;
import fr.lapapeterie.vehicules.LaPapeterieVehicules;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.List;

/**
 * Configuration serveur : {@code <monde>/serverconfig/lapapeterie_vehicules-server.toml}.
 */
public final class VehiclesConfig {
    public static final ForgeConfigSpec SPEC;

    // Station-service
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> FUEL_PRODUCTS;
    public static final ForgeConfigSpec.IntValue MB_PER_LITRE;
    public static final ForgeConfigSpec.DoubleValue PUMP_RANGE;
    public static final ForgeConfigSpec.DoubleValue FUEL_FLOW;
    public static final ForgeConfigSpec.IntValue STATION_RADIUS;

    // Carte grise
    public static final ForgeConfigSpec.DoubleValue REGISTRATION_PRICE;
    public static final ForgeConfigSpec.DoubleValue DUPLICATE_PRICE;
    public static final ForgeConfigSpec.DoubleValue TRANSFER_PRICE;
    public static final ForgeConfigSpec.DoubleValue PREFECTURE_RANGE;
    public static final ForgeConfigSpec.ConfigValue<String> PLATE_ITEM;

    // Radars
    public static final ForgeConfigSpec.IntValue RADAR_DEFAULT_LIMIT;
    public static final ForgeConfigSpec.IntValue RADAR_DEFAULT_RANGE;
    public static final ForgeConfigSpec.IntValue RADAR_COOLDOWN_SECONDS;
    public static final ForgeConfigSpec.DoubleValue FINE_SMALL_LOW_LIMIT;
    public static final ForgeConfigSpec.DoubleValue FINE_SMALL_HIGH_LIMIT;
    public static final ForgeConfigSpec.DoubleValue FINE_MEDIUM;
    public static final ForgeConfigSpec.DoubleValue FINE_LARGE;
    public static final ForgeConfigSpec.DoubleValue FINE_UNREGISTERED;
    public static final ForgeConfigSpec.IntValue MOBILE_RADAR_RANGE;

    // Avis de contravention
    public static final ForgeConfigSpec.IntValue PAYMENT_DELAY_HOURS;
    public static final ForgeConfigSpec.IntValue MAJORATION_DELAY_HOURS;
    public static final ForgeConfigSpec.BooleanValue AUTO_DEBIT;
    public static final ForgeConfigSpec.DoubleValue FINE_MAJORED_SMALL;
    public static final ForgeConfigSpec.DoubleValue FINE_MAJORED_MEDIUM;
    public static final ForgeConfigSpec.DoubleValue FINE_MAJORATION_MULTIPLIER;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Station-service").push("station");
        FUEL_PRODUCTS = b.comment(
                        "Carburants vendus par les pompes. Format : \"Nom|fluide MTS|prix par défaut en €|unité\".",
                        "Le fluide doit correspondre aux noms de la config « fuels » d'Immersive Vehicles (gasoline, diesel, ethanol, electricity...).",
                        "Le gérant de chaque pompe peut ensuite fixer ses propres prix.")
                .defineListAllowEmpty("carburants",
                        List.of("Gazole|diesel|1.79|L",
                                "SP95-E10|gasoline|1.82|L",
                                "SP98|gasoline|1.93|L",
                                "E85 (Superéthanol)|ethanol|0.84|L",
                                "Recharge électrique|electricity|0.45|kWh"),
                        o -> o instanceof String s && s.split("\\|").length >= 3);
        MB_PER_LITRE = b.comment("Nombre d'unités de fluide MTS (mB) correspondant à 1 litre vendu.")
                .defineInRange("mbParLitre", 1000, 1, 1_000_000);
        PUMP_RANGE = b.comment("Distance maximale (en blocs) entre la pompe et le véhicule à remplir.")
                .defineInRange("porteePompe", 8.0, 2.0, 32.0);
        FUEL_FLOW = b.comment("Débit des pompes, en litres (ou kWh) par seconde. Le plein se fait progressivement.")
                .defineInRange("debitParSeconde", 1.5, 0.1, 100.0);
        STATION_RADIUS = b.comment("Distance maximale (blocs) entre une pompe et le totem auquel on la relie avec l'outil de liaison.")
                .defineInRange("distanceMaxLiaison", 64, 4, 512);
        b.pop();

        b.comment("Préfecture et carte grise").push("prefecture");
        REGISTRATION_PRICE = b.comment("Prix d'une immatriculation (carte grise) en euros.")
                .defineInRange("prixImmatriculation", 150.0, 0.0, 1_000_000.0);
        DUPLICATE_PRICE = b.comment("Prix d'un duplicata de carte grise en euros.")
                .defineInRange("prixDuplicata", 30.0, 0.0, 1_000_000.0);
        TRANSFER_PRICE = b.comment("Frais de changement de titulaire (vente du véhicule) en euros.")
                .defineInRange("prixCession", 50.0, 0.0, 1_000_000.0);
        PREFECTURE_RANGE = b.comment("Distance (en blocs) à laquelle la borne détecte les véhicules.")
                .defineInRange("porteeBorne", 16.0, 4.0, 64.0);
        PLATE_ITEM = b.comment("Pièce Immersive Vehicles posée automatiquement à l'avant et à l'arrière à l'immatriculation (pack.nom). Vide = aucune.")
                .define("piecePlaque", "gvp.eu_plate");
        b.pop();

        b.comment("Radars et amendes").push("radar");
        RADAR_DEFAULT_LIMIT = b.comment("Limitation par défaut d'un radar fraîchement posé (km/h).")
                .defineInRange("limiteParDefaut", 50, 10, 300);
        RADAR_DEFAULT_RANGE = b.comment("Portée par défaut d'un radar (blocs).")
                .defineInRange("porteeParDefaut", 20, 4, 64);
        RADAR_COOLDOWN_SECONDS = b.comment("Délai minimum (secondes) avant qu'un même radar flashe à nouveau le même véhicule.")
                .defineInRange("delaiEntreFlashs", 10, 1, 3600);
        FINE_SMALL_LOW_LIMIT = b.comment("Amende pour un excès < 20 km/h quand la limite est ≤ 50 km/h (€).")
                .defineInRange("amendeMoins20Agglomeration", 135.0, 0.0, 1_000_000.0);
        FINE_SMALL_HIGH_LIMIT = b.comment("Amende pour un excès < 20 km/h quand la limite est > 50 km/h (€).")
                .defineInRange("amendeMoins20HorsAgglomeration", 68.0, 0.0, 1_000_000.0);
        FINE_MEDIUM = b.comment("Amende pour un excès entre 20 et 49 km/h (€).")
                .defineInRange("amende20a49", 135.0, 0.0, 1_000_000.0);
        FINE_LARGE = b.comment("Amende pour un grand excès de vitesse, 50 km/h et plus (€).")
                .defineInRange("amendePlus50", 1500.0, 0.0, 1_000_000.0);
        FINE_UNREGISTERED = b.comment("Amende supplémentaire si le véhicule flashé n'a pas de carte grise (€).")
                .defineInRange("amendeSansCarteGrise", 135.0, 0.0, 1_000_000.0);
        MOBILE_RADAR_RANGE = b.comment("Portée du radar mobile (jumelles) en blocs.")
                .defineInRange("porteeRadarMobile", 96, 8, 256);
        b.pop();

        b.comment("Avis de contravention (payés ou contestés depuis l'appli Amendes / la commande /amendes)").push("amendes");
        PAYMENT_DELAY_HOURS = b.comment("Délai (heures réelles) pour payer ou désigner le conducteur avant majoration.")
                .defineInRange("delaiPaiementHeures", 168, 1, 24 * 365);
        MAJORATION_DELAY_HOURS = b.comment("Délai (heures réelles) après majoration avant le prélèvement automatique.")
                .defineInRange("delaiPrelevementHeures", 168, 1, 24 * 365);
        AUTO_DEBIT = b.comment("Prélever automatiquement l'amende majorée sur le compte à la fin du second délai (le compte peut devenir négatif).")
                .define("prelevementAutomatique", true);
        FINE_MAJORED_SMALL = b.comment("Montant majoré d'une amende de 68 € (€).")
                .defineInRange("majoree68", 180.0, 0.0, 1_000_000.0);
        FINE_MAJORED_MEDIUM = b.comment("Montant majoré d'une amende de 135 € (€).")
                .defineInRange("majoree135", 375.0, 0.0, 1_000_000.0);
        FINE_MAJORATION_MULTIPLIER = b.comment("Coefficient de majoration pour les grands excès de vitesse.")
                .defineInRange("coefficientMajorationGrandExces", 2.5, 1.0, 100.0);
        b.pop();

        SPEC = b.build();
    }

    private VehiclesConfig() {}

    /** Un carburant vendu en station. */
    public record FuelProduct(String name, String fluid, long defaultPriceCents, String unit) {}

    public static List<FuelProduct> fuelProducts() {
        List<FuelProduct> products = new ArrayList<>();
        for (String entry : FUEL_PRODUCTS.get()) {
            String[] parts = entry.split("\\|");
            try {
                String unit = parts.length >= 4 ? parts[3].trim() : "L";
                long price = MoneyFormat.toCents(Double.parseDouble(parts[2].trim().replace(',', '.')));
                products.add(new FuelProduct(parts[0].trim(), parts[1].trim(), price, unit));
            } catch (RuntimeException e) {
                LaPapeterieVehicules.LOGGER.warn("Carburant mal configuré ignoré : {}", entry);
            }
        }
        return products;
    }
}
