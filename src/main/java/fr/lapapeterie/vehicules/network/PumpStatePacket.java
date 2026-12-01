package fr.lapapeterie.vehicules.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Serveur → client : état de la pompe (écran client ou écran gérant). */
public class PumpStatePacket {
    public record Product(String name, String unit, long price) {}

    public final BlockPos pos;
    public final boolean config;
    public final String ownerName;
    public final List<Product> products;
    public final boolean hasVehicle;
    public final String vehicleName;
    public final String plate;
    public final double level;
    public final double capacity;
    public final String fluid;
    public final int mbPerUnit;
    public final long cash;
    public final boolean hasCard;
    public final long turnover;
    public final String message;
    public final boolean error;

    public PumpStatePacket(BlockPos pos, boolean config, String ownerName, List<Product> products, boolean hasVehicle,
                           String vehicleName, String plate, double level, double capacity, String fluid, int mbPerUnit,
                           long cash, boolean hasCard, long turnover, String message, boolean error) {
        this.pos = pos;
        this.config = config;
        this.ownerName = ownerName;
        this.products = products;
        this.hasVehicle = hasVehicle;
        this.vehicleName = vehicleName;
        this.plate = plate;
        this.level = level;
        this.capacity = capacity;
        this.fluid = fluid;
        this.mbPerUnit = mbPerUnit;
        this.cash = cash;
        this.hasCard = hasCard;
        this.turnover = turnover;
        this.message = message;
        this.error = error;
    }

    public PumpStatePacket(FriendlyByteBuf buf) {
        pos = buf.readBlockPos();
        config = buf.readBoolean();
        ownerName = buf.readUtf();
        int size = buf.readVarInt();
        products = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            products.add(new Product(buf.readUtf(), buf.readUtf(), buf.readLong()));
        }
        hasVehicle = buf.readBoolean();
        vehicleName = buf.readUtf();
        plate = buf.readUtf();
        level = buf.readDouble();
        capacity = buf.readDouble();
        fluid = buf.readUtf();
        mbPerUnit = buf.readVarInt();
        cash = buf.readLong();
        hasCard = buf.readBoolean();
        turnover = buf.readLong();
        message = buf.readUtf();
        error = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeBoolean(config);
        buf.writeUtf(ownerName);
        buf.writeVarInt(products.size());
        for (Product product : products) {
            buf.writeUtf(product.name());
            buf.writeUtf(product.unit());
            buf.writeLong(product.price());
        }
        buf.writeBoolean(hasVehicle);
        buf.writeUtf(vehicleName);
        buf.writeUtf(plate);
        buf.writeDouble(level);
        buf.writeDouble(capacity);
        buf.writeUtf(fluid);
        buf.writeVarInt(mbPerUnit);
        buf.writeLong(cash);
        buf.writeBoolean(hasCard);
        buf.writeLong(turnover);
        buf.writeUtf(message);
        buf.writeBoolean(error);
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> fr.lapapeterie.vehicules.client.ClientPacketHandler.handlePump(this));
    }
}
