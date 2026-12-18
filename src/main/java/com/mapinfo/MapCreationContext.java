package com.mapinfo;

import net.minecraft.server.level.ServerPlayer;

/**
 * Guarda temporalmente al jugador que está usando un mapa vacío, para saber
 * quién creó el mapa lleno cuando el juego lo genera.
 */
public final class MapCreationContext {
    public static ServerPlayer CURRENT = null;

    private MapCreationContext() {
    }
}
