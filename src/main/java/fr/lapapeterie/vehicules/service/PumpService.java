package fr.lapapeterie.vehicules.service;

import fr.lapapeterie.economie.bank.EconomyAPI;
import fr.lapapeterie.economie.money.CashHelper;
import fr.lapapeterie.economie.money.MoneyFormat;
import fr.lapapeterie.vehicules.LaPapeterieVehicules;
import fr.lapapeterie.vehicules.block.PompeBlockEntity;
import fr.lapapeterie.vehicules.config.VehiclesConfig;
import fr.lapapeterie.vehicules.mts.MtsBridge;
import fr.lapapeterie.vehicules.network.ModNetwork;
import fr.lapapeterie.vehicules.network.PumpActionPacket;
import fr.lapapeterie.vehicules.network.PumpStatePacket;
import fr.lapapeterie.vehicules.registration.RegistrationData;
import minecrafttransportsimulator.entities.instances.EntityVehicleF_Physics;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Logique serveur de la station-service. */
public final class PumpService {
    private static final double MAX_PLAYER_DISTANCE_SQ = 8 * 8;

    private PumpService() {}

    @Nullable
    private static EntityVehicleF_Physics nearestVehicle(PompeBlockEntity pump) {
        if (!(pump.getLevel() instanceof ServerLevel level)) {
            return null;
        }
        List<EntityVehicleF_Physics> vehicles = MtsBridge.vehiclesNear(level, Vec3.atCenterOf(pump.getBlockPos()),
                VehiclesConfig.PUMP_RANGE.get());
        return vehicles.isEmpty() ? null : vehicles.get(0);
    }

    public static void open(ServerPlayer player, PompeBlockEntity pump, String message, boolean error) {
        send(player, pump, false, message, error);
    }

    public static void openConfig(ServerPlayer player, PompeBlockEntity pump) {
        send(player, pump, true, "", false);
    }

    private static void send(ServerPlayer player, PompeBlockEntity pump, boolean config, String message, boolean error) {
        List<PumpStatePacket.Product> products = new ArrayList<>();
        for (VehiclesConfig.FuelProduct product : VehiclesConfig.fuelProducts()) {
            products.add(new PumpStatePacket.Product(product.name(), product.unit(), pump.getPrice(product)));
        }
        EntityVehicleF_Physics vehicle = nearestVehicle(pump);
        String vehicleName = "";
        String plate = "";
        double level = 0;
        double capacity = 0;
        String fluid = "";
        if (vehicle != null) {
            vehicleName = MtsBridge.modelName(vehicle);
            RegistrationData.Registration registration = RegistrationData.get(player.server).byVehicle(MtsBridge.id(vehicle));
            plate = registration != null ? registration.plate : "";
            level = MtsBridge.fuelLevel(vehicle);
            capacity = MtsBridge.fuelCapacity(vehicle);
            fluid = MtsBridge.fuelFluid(vehicle);
        }
        ModNetwork.sendTo(player, new PumpStatePacket(
                pump.getBlockPos(), config, pump.getOwnerName(), products,
                vehicle != null, vehicleName, plate, level, capacity, fluid,
                VehiclesConfig.MB_PER_LITRE.get(),
                CashHelper.countCash(player), EconomyAPI.hasValidCard(player),
                config ? pump.getTurnover() : 0,
                message, error));
    }

    public static void handle(ServerPlayer player, PumpActionPacket packet) {
        if (player.distanceToSqr(Vec3.atCenterOf(packet.pos)) > MAX_PLAYER_DISTANCE_SQ
                || !(player.level().getBlockEntity(packet.pos) instanceof PompeBlockEntity pump)) {
            return;
        }
        List<VehiclesConfig.FuelProduct> products = VehiclesConfig.fuelProducts();
        switch (packet.action) {
            case SAVE_PRICES -> {
                if (!pump.canManage(player)) {
                    return;
                }
                for (int i = 0; i < Math.min(products.size(), packet.prices.length); i++) {
                    if (packet.prices[i] >= 0) {
                        pump.setPrice(products.get(i).name(), packet.prices[i]);
                    }
                }
                send(player, pump, true, "Prix enregistrés.", false);
            }
            case BUY -> buy(player, pump, products, packet);
        }
    }

    private static void buy(ServerPlayer player, PompeBlockEntity pump, List<VehiclesConfig.FuelProduct> products,
                            PumpActionPacket packet) {
        if (packet.productIndex < 0 || packet.productIndex >= products.size()) {
            open(player, pump, "Choisissez un carburant.", true);
            return;
        }
        VehiclesConfig.FuelProduct product = products.get(packet.productIndex);
        EntityVehicleF_Physics vehicle = nearestVehicle(pump);
        if (vehicle == null) {
            open(player, pump, "Aucun véhicule à proximité de la pompe.", true);
            return;
        }

        switch (MtsBridge.checkFuel(vehicle, product.fluid())) {
            case NO_ENGINE -> {
                open(player, pump, "Ce véhicule n'a pas de moteur.", true);
                return;
            }
            case INCOMPATIBLE -> {
                open(player, pump, "Le moteur de ce véhicule n'accepte pas le " + product.name() + " !", true);
                return;
            }
            case OTHER_FUEL_IN_TANK -> {
                open(player, pump, "Le réservoir contient déjà un autre carburant.", true);
                return;
            }
            default -> {
            }
        }

        int mbPerUnit = VehiclesConfig.MB_PER_LITRE.get();
        double space = MtsBridge.fuelCapacity(vehicle) - MtsBridge.fuelLevel(vehicle);
        double requested = packet.quantity <= 0 ? space : packet.quantity * mbPerUnit;
        double amount = MtsBridge.simulateFill(vehicle, product.fluid(), Math.min(requested, space));
        if (amount < 1) {
            open(player, pump, "Le réservoir est déjà plein.", true);
            return;
        }

        long price = pump.getPrice(product);
        long cost = Math.round(amount / mbPerUnit * price);
        String quantityText = String.format(Locale.FRANCE, "%.2f %s", amount / mbPerUnit, product.unit());
        String label = "Carburant " + product.name() + " " + quantityText;

        if (cost > 0) {
            EconomyAPI.PaymentResult result = packet.payByCard
                    ? EconomyAPI.payByCard(player, cost, label)
                    : EconomyAPI.payInCash(player, cost);
            if (result == EconomyAPI.PaymentResult.NO_CARD) {
                open(player, pump, "Carte bancaire absente ou refusée.", true);
                return;
            }
            if (result == EconomyAPI.PaymentResult.INSUFFICIENT_FUNDS) {
                open(player, pump, (packet.payByCard ? "Paiement refusé : solde insuffisant (" : "Pas assez de liquide (")
                        + MoneyFormat.format(cost) + ").", true);
                return;
            }
        }

        double filled = MtsBridge.fill(vehicle, product.fluid(), amount);
        if (cost > 0 && pump.getOwner() != null) {
            EconomyAPI.deposit(pump.getOwner(), cost, "Vente " + product.name() + " à " + player.getGameProfile().getName());
        }
        pump.addTurnover(cost);
        player.level().playSound(null, pump.getBlockPos(), SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 0.8F);
        LaPapeterieVehicules.LOGGER.info("[Station {}] {} : {} de {} pour {}", pump.getBlockPos().toShortString(),
                player.getGameProfile().getName(), quantityText, product.name(), MoneyFormat.format(cost));
        open(player, pump, String.format(Locale.FRANCE, "%.2f %s de %s servis — %s payés %s.",
                filled / mbPerUnit, product.unit(), product.name(), MoneyFormat.format(cost),
                packet.payByCard ? "par carte" : "en espèces"), false);
    }
}
