package fr.lapapeterie.vehicules.network;

import fr.lapapeterie.vehicules.LaPapeterieVehicules;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String VERSION = "4";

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

        // Avis de contravention et photos radar
        CHANNEL.messageBuilder(FinePackets.FinesList.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(FinePackets.FinesList::encode).decoder(FinePackets.FinesList::decode)
                .consumerMainThread(FinePackets.FinesList::handle).add();
        CHANNEL.messageBuilder(FinePackets.FineNotice.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(FinePackets.FineNotice::encode).decoder(FinePackets.FineNotice::decode)
                .consumerMainThread(FinePackets.FineNotice::handle).add();
        CHANNEL.messageBuilder(FinePackets.TakePhoto.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(FinePackets.TakePhoto::encode).decoder(FinePackets.TakePhoto::decode)
                .consumerMainThread(FinePackets.TakePhoto::handle).add();
        CHANNEL.messageBuilder(FinePackets.PhotoData.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(FinePackets.PhotoData::encode).decoder(FinePackets.PhotoData::decode)
                .consumerMainThread(FinePackets.PhotoData::handle).add();
        CHANNEL.messageBuilder(FinePackets.RequestList.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(FinePackets.RequestList::encode).decoder(FinePackets.RequestList::decode)
                .consumerMainThread(FinePackets.RequestList::handle).add();
        CHANNEL.messageBuilder(FinePackets.Action.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(FinePackets.Action::encode).decoder(FinePackets.Action::decode)
                .consumerMainThread(FinePackets.Action::handle).add();
        CHANNEL.messageBuilder(FinePackets.RequestPhoto.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(FinePackets.RequestPhoto::encode).decoder(FinePackets.RequestPhoto::decode)
                .consumerMainThread(FinePackets.RequestPhoto::handle).add();
        CHANNEL.messageBuilder(FinePackets.PhotoChunk.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(FinePackets.PhotoChunk::encode).decoder(FinePackets.PhotoChunk::decode)
                .consumerMainThread(FinePackets.PhotoChunk::handle).add();

        // Personnalisation du totem (clé d'Immersive Vehicles)
        CHANNEL.messageBuilder(TotemStylePacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(TotemStylePacket::encode).decoder(TotemStylePacket::new)
                .consumerMainThread(TotemStylePacket::handle).add();
        CHANNEL.messageBuilder(TotemStyleSavePacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(TotemStyleSavePacket::encode).decoder(TotemStyleSavePacket::new)
                .consumerMainThread(TotemStyleSavePacket::handle).add();

        // Régulateur / limiteur de vitesse
        CHANNEL.messageBuilder(SpeedActionPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SpeedActionPacket::encode).decoder(SpeedActionPacket::new)
                .consumerMainThread(SpeedActionPacket::handle).add();
        CHANNEL.messageBuilder(SpeedStatePacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SpeedStatePacket::encode).decoder(SpeedStatePacket::new)
                .consumerMainThread(SpeedStatePacket::handle).add();
    }

    public static void sendTo(ServerPlayer player, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static void sendToServer(Object message) {
        CHANNEL.sendToServer(message);
    }
}
