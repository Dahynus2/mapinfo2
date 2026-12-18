package com.mapinfo;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;

public class MapInfoMod implements ModInitializer {

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            // Seguridad: nunca dejar un jugador "colgado" entre ticks.
            MapCreationContext.CURRENT = null;

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                MapInfo.claimDuplicates(player);
            }

            // Enviar los píxeles de los mapas que hay en contenedores abiertos.
            MapPreviewSync.tick(server);
        });
    }
}
