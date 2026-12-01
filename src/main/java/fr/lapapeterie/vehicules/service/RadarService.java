package fr.lapapeterie.vehicules.service;

import fr.lapapeterie.economie.bank.EconomyAPI;
import fr.lapapeterie.economie.money.MoneyFormat;
import fr.lapapeterie.vehicules.LaPapeterieVehicules;
import fr.lapapeterie.vehicules.config.VehiclesConfig;
import fr.lapapeterie.vehicules.mts.MtsBridge;
import fr.lapapeterie.vehicules.network.FlashPacket;
import fr.lapapeterie.vehicules.network.ModNetwork;
import fr.lapapeterie.vehicules.registration.RegistrationData;
import minecrafttransportsimulator.entities.instances.EntityVehicleF_Physics;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.UUID;

/** Calcul des excès de vitesse et des amendes, inspiré du barème français. */
public final class RadarService {
    private RadarService() {}

    /**
     * Vitesse retenue après la marge technique :
     * 5 km/h jusqu'à 100 km/h, 5 % au-delà.
     */
    public static int retainedSpeed(double measured) {
        double margin = measured <= 100 ? 5 : measured * 0.05;
        return (int) Math.floor(measured - margin);
    }

    /** Montant de l'amende (centimes) selon l'excès retenu. */
    public static long fineFor(int excess, int limit) {
        double euros;
        if (excess >= 50) {
            euros = VehiclesConfig.FINE_LARGE.get();
        } else if (excess >= 20) {
            euros = VehiclesConfig.FINE_MEDIUM.get();
        } else if (limit > 50) {
            euros = VehiclesConfig.FINE_SMALL_HIGH_LIMIT.get();
        } else {
            euros = VehiclesConfig.FINE_SMALL_LOW_LIMIT.get();
        }
        return MoneyFormat.toCents(euros);
    }

    public static void flash(ServerLevel level, BlockPos radarPos, EntityVehicleF_Physics vehicle,
                             int measured, int retained, int limit) {
        RegistrationData.Registration registration = RegistrationData.get(level.getServer()).byVehicle(MtsBridge.id(vehicle));
        UUID driver = MtsBridge.driver(vehicle);
        UUID payer = registration != null ? registration.owner : driver;
        String plate = registration != null ? registration.plate : "non immatriculé";

        long fine = fineFor(retained - limit, limit);
        if (registration == null) {
            fine += MoneyFormat.toCents(VehiclesConfig.FINE_UNREGISTERED.get());
        }

        // Effets : flash lumineux et déclic.
        level.sendParticles(ParticleTypes.FLASH, radarPos.getX() + 0.5, radarPos.getY() + 1.2, radarPos.getZ() + 0.5, 1, 0, 0, 0, 0);
        level.playSound(null, radarPos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, 1.6F);

        String label = "Amende radar " + plate + " (" + retained + " km/h pour " + limit + ")";
        if (payer != null) {
            EconomyAPI.forceWithdraw(payer, fine, label);
        }
        LaPapeterieVehicules.LOGGER.info("[Radar {}] {} flashé à {} km/h (retenu {} / limite {}), amende {} pour {}",
                radarPos.toShortString(), plate, measured, retained, limit, MoneyFormat.format(fine),
                payer == null ? "personne" : EconomyAPI.getName(payer));

        Component notice = Component.literal("📸 Flashé ! ").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)
                .append(Component.literal(retained + " km/h retenus pour " + limit + " km/h autorisés — "
                        + MtsBridge.modelName(vehicle) + " (" + plate + "). ").withStyle(ChatFormatting.WHITE))
                .append(Component.literal("Amende : " + MoneyFormat.format(fine) + " prélevée sur le compte du titulaire.")
                        .withStyle(ChatFormatting.GOLD));

        ServerPlayer driverPlayer = driver == null ? null : level.getServer().getPlayerList().getPlayer(driver);
        if (driverPlayer != null) {
            ModNetwork.sendTo(driverPlayer, new FlashPacket());
            driverPlayer.sendSystemMessage(notice);
        }
        if (payer != null && !payer.equals(driver)) {
            ServerPlayer owner = level.getServer().getPlayerList().getPlayer(payer);
            if (owner != null) {
                owner.sendSystemMessage(Component.literal("✉ Avis de contravention : ").withStyle(ChatFormatting.GOLD)
                        .append(Component.literal("votre véhicule " + plate + " a été flashé à " + retained
                                + " km/h (" + limit + " autorisés). Amende de " + MoneyFormat.format(fine) + ".")
                                .withStyle(ChatFormatting.WHITE)));
            }
        }
    }
}
