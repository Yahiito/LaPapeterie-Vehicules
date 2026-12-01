package fr.lapapeterie.vehicules.network;

import fr.lapapeterie.vehicules.service.PrefectureService;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/** Client → serveur : démarche à la préfecture. */
public class PrefectureActionPacket {
    public enum Action { REGISTER, DUPLICATE, TRANSFER }

    public final BlockPos pos;
    public final Action action;
    public final UUID vehicle;
    public final String target;

    public PrefectureActionPacket(BlockPos pos, Action action, UUID vehicle, String target) {
        this.pos = pos;
        this.action = action;
        this.vehicle = vehicle;
        this.target = target;
    }

    public PrefectureActionPacket(FriendlyByteBuf buf) {
        pos = buf.readBlockPos();
        action = buf.readEnum(Action.class);
        vehicle = buf.readUUID();
        target = buf.readUtf(32);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeEnum(action);
        buf.writeUUID(vehicle);
        buf.writeUtf(target, 32);
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player != null) {
            PrefectureService.handle(player, this);
        }
    }
}
