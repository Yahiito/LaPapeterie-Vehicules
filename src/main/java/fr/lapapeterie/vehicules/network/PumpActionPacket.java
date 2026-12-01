package fr.lapapeterie.vehicules.network;

import fr.lapapeterie.vehicules.service.PumpService;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client → serveur : achat de carburant ou réglage des prix. */
public class PumpActionPacket {
    public enum Action { BUY, SAVE_PRICES }

    public final BlockPos pos;
    public final Action action;
    public final int productIndex;
    /** Quantité en litres (ou kWh) ; 0 ou moins = le plein. */
    public final double quantity;
    public final boolean payByCard;
    public final long[] prices;
    public final String pin;

    public PumpActionPacket(BlockPos pos, Action action, int productIndex, double quantity, boolean payByCard, long[] prices, String pin) {
        this.pin = pin;
        this.pos = pos;
        this.action = action;
        this.productIndex = productIndex;
        this.quantity = quantity;
        this.payByCard = payByCard;
        this.prices = prices;
    }

    public static PumpActionPacket buy(BlockPos pos, int productIndex, double quantity, boolean payByCard, String pin) {
        return new PumpActionPacket(pos, Action.BUY, productIndex, quantity, payByCard, new long[0], pin);
    }

    public static PumpActionPacket savePrices(BlockPos pos, long[] prices) {
        return new PumpActionPacket(pos, Action.SAVE_PRICES, -1, 0, false, prices, "");
    }

    public PumpActionPacket(FriendlyByteBuf buf) {
        pos = buf.readBlockPos();
        action = buf.readEnum(Action.class);
        productIndex = buf.readVarInt();
        quantity = buf.readDouble();
        payByCard = buf.readBoolean();
        prices = buf.readLongArray(null, 64);
        pin = buf.readUtf(8);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeEnum(action);
        buf.writeVarInt(productIndex);
        buf.writeDouble(quantity);
        buf.writeBoolean(payByCard);
        buf.writeLongArray(prices);
        buf.writeUtf(pin, 8);
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player != null) {
            PumpService.handle(player, this);
        }
    }
}
