package fr.lapapeterie.vehicules.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Serveur → client : flash blanc à l'écran du conducteur flashé. */
public class FlashPacket {
    public FlashPacket() {}

    public FlashPacket(FriendlyByteBuf buf) {}

    public void encode(FriendlyByteBuf buf) {}

    public void handle(Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> fr.lapapeterie.vehicules.client.FlashOverlay::trigger);
    }
}
