package com.mapinfo;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.saveddata.maps.MapId;

/**
 * Lee y escribe la información del mapa dentro del componente
 * CUSTOM_DATA del ItemStack (se guarda en el propio item y se sincroniza
 * solo con los clientes).
 */
public final class MapInfo {

    /** Las coordenadas se redondean a múltiplos de este valor (bloques). */
    public static final int APPROX_STEP = 50;

    private static final String K_CREATOR = "mapinfo_creator";
    private static final String K_CREATOR_UUID = "mapinfo_creator_uuid";
    private static final String K_X = "mapinfo_x";
    private static final String K_Z = "mapinfo_z";
    private static final String K_DIM = "mapinfo_dim";
    private static final String K_DUP = "mapinfo_dup";
    private static final String K_DUP_UUID = "mapinfo_dup_uuid";
    private static final String K_PENDING = "mapinfo_pending";

    private MapInfo() {
    }

    // ------------------------------------------------------------------
    // Escritura (solo servidor)
    // ------------------------------------------------------------------

    /** Marca el mapa recién creado con el creador y las coordenadas aproximadas. */
    public static void stampCreated(ItemStack stack, ServerPlayer player) {
        if (stack == null || !stack.is(Items.FILLED_MAP)) {
            return;
        }
        CompoundTag tag = tagOf(stack);
        tag.putString(K_CREATOR, player.getName().getString());
        tag.putString(K_CREATOR_UUID, player.getUUID().toString());
        tag.putInt(K_X, approx(player.getBlockX()));
        tag.putInt(K_Z, approx(player.getBlockZ()));
        tag.putString(K_DIM, player.level().dimension().identifier().toString());
        save(stack, tag);
    }

    /** Marca el resultado de la mesa de cartografía como "copia pendiente". */
    public static void markPendingDuplicate(ItemStack stack) {
        CompoundTag tag = tagOf(stack);
        if (tag.getBoolean(K_PENDING).orElse(false)) {
            return;
        }
        tag.putBoolean(K_PENDING, true);
        save(stack, tag);
    }

    /** Revisa el inventario del jugador y reclama las copias pendientes. */
    public static void claimDuplicates(ServerPlayer player) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            claim(inv.getItem(i), player);
        }
        claim(player.containerMenu.getCarried(), player);
    }

    private static void claim(ItemStack stack, ServerPlayer player) {
        if (stack.isEmpty() || !stack.is(Items.FILLED_MAP)) {
            return;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return;
        }
        CompoundTag tag = data.copyTag();
        if (!tag.getBoolean(K_PENDING).orElse(false)) {
            return;
        }
        tag.remove(K_PENDING);
        tag.putString(K_DUP, player.getName().getString());
        tag.putString(K_DUP_UUID, player.getUUID().toString());
        save(stack, tag);
    }

    // ------------------------------------------------------------------
    // Lectura (cliente y servidor)
    // ------------------------------------------------------------------

    public static MapPreviewData read(ItemStack stack) {
        MapId id = stack.get(DataComponents.MAP_ID);
        Integer mapId = id == null ? null : id.id();

        String creator = null;
        String creatorUuid = null;
        String dim = null;
        String dup = null;
        String dupUuid = null;
        Integer x = null;
        Integer z = null;
        boolean pending = false;

        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            CompoundTag tag = data.copyTag();
            creator = tag.getString(K_CREATOR).orElse(null);
            creatorUuid = tag.getString(K_CREATOR_UUID).orElse(null);
            dim = tag.getString(K_DIM).orElse(null);
            dup = tag.getString(K_DUP).orElse(null);
            dupUuid = tag.getString(K_DUP_UUID).orElse(null);
            pending = tag.getBoolean(K_PENDING).orElse(false);
            if (tag.contains(K_X) && tag.contains(K_Z)) {
                x = tag.getInt(K_X).orElse(0);
                z = tag.getInt(K_Z).orElse(0);
            }
        }

        // Las coordenadas se conservan en el item, pero la interfaz NO las
        // muestra cuando el mapa es un duplicado (lo decide MapInfoText).
        boolean duplicate = dup != null || pending;
        return new MapPreviewData(mapId, creator, creatorUuid, dim, x, z, dup, dupUuid, duplicate);
    }

    // ------------------------------------------------------------------

    private static int approx(int value) {
        return (int) (Math.round(value / (double) APPROX_STEP) * APPROX_STEP);
    }

    private static CompoundTag tagOf(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }

    private static void save(ItemStack stack, CompoundTag tag) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
}
