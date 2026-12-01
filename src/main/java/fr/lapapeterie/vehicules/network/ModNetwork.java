package fr.lapapeterie.vehicules.network;

import fr.lapapeterie.vehicules.LaPapeterieVehicules;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(LaPapeterieVehicules.MODID, "main"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private ModNetwork() {}

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(PumpStatePacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PumpStatePacket::encode).decoder(PumpStatePacket::new)
                .consumerMainThread(PumpStatePacket::handle).add();
        CHANNEL.messageBuilder(PumpActionPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PumpActionPacket::encode).decoder(PumpActionPacket::new)
                .consumerMainThread(PumpActionPacket::handle).add();
        CHANNEL.messageBuilder(PrefectureStatePacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(PrefectureStatePacket::encode).decoder(PrefectureStatePacket::new)
                .consumerMainThread(PrefectureStatePacket::handle).add();
        CHANNEL.messageBuilder(PrefectureActionPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PrefectureActionPacket::encode).decoder(PrefectureActionPacket::new)
                .consumerMainThread(PrefectureActionPacket::handle).add();
        CHANNEL.messageBuilder(RadarStatePacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(RadarStatePacket::encode).decoder(RadarStatePacket::new)
                .consumerMainThread(RadarStatePacket::handle).add();
        CHANNEL.messageBuilder(RadarConfigPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(RadarConfigPacket::encode).decoder(RadarConfigPacket::new)
                .consumerMainThread(RadarConfigPacket::handle).add();
        CHANNEL.messageBuilder(FlashPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(FlashPacket::encode).decoder(FlashPacket::new)
                .consumerMainThread(FlashPacket::handle).add();
    }

    public static void sendTo(ServerPlayer player, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static void sendToServer(Object message) {
        CHANNEL.sendToServer(message);
    }
}
