package com.mapinfo;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Minecraft solo envía los píxeles de un mapa al jugador que lo lleva en su
 * inventario. Esta clase envía también los de los mapas que hay dentro de un
 * contenedor abierto (cofre, barril, ender chest...), para que la
 * previsualización funcione sin tener el mapa encima.
 */
public final class MapPreviewSync {

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    private static int counter = 0;

    private static final class Session {
        int containerId = -1;
        final Set<Integer> sent = new HashSet<>();
    }

    private MapPreviewSync() {
    }

    public static void tick(MinecraftServer server) {
        // Revisar solo cada 10 ticks (0,5 s) para no gastar rendimiento.
        if (++counter % 10 != 0) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            sync(server, player);
        }
    }

    private static void sync(MinecraftServer server, ServerPlayer player) {
        AbstractContainerMenu menu = player.containerMenu;
        if (menu == player.inventoryMenu) {
            SESSIONS.remove(player.getUUID());
            return;
        }

        Session session = SESSIONS.computeIfAbsent(player.getUUID(), k -> new Session());
        if (session.containerId != menu.containerId) {
            session.containerId = menu.containerId;
            session.sent.clear();
        }

        for (Slot slot : menu.slots) {
            ItemStack stack = slot.getItem();
            if (!stack.is(Items.FILLED_MAP)) {
                continue;
            }
            MapId id = stack.get(DataComponents.MAP_ID);
            if (id == null || !session.sent.add(id.id())) {
                continue;
            }
            MapItemSavedData data = server.overworld().getMapData(id);
            if (data == null) {
                continue;
            }
            player.connection.send(new ClientboundMapItemDataPacket(
                    id,
                    data.scale,
                    data.locked,
                    List.of(),
                    new MapItemSavedData.MapPatch(0, 0, 128, 128, data.colors)
            ));
        }
    }
}
