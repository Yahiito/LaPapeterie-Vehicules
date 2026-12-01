package fr.lapapeterie.vehicules.util;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.ModList;

/** Messages aux joueurs : avec MinePhone, rien dans le chat (barre d'action seulement). */
public final class Chat {
    private Chat() {}

    public static boolean phone() {
        return ModList.get().isLoaded("minephone");
    }

    public static void send(ServerPlayer player, Component message) {
        if (phone()) {
            player.displayClientMessage(message, true);
        } else {
            player.sendSystemMessage(message);
        }
    }
}
