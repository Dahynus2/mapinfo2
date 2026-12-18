package com.mapinfo.jade;

import com.mapinfo.MapInfo;
import com.mapinfo.MapInfoText;
import com.mapinfo.MapPreviewData;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Muestra la información del mapa cuando miras un marco o un mapa en el suelo. */
public class MapInfoJadeProvider implements IEntityComponentProvider {

    public static final MapInfoJadeProvider INSTANCE = new MapInfoJadeProvider();
    private static final Identifier UID = Identifier.fromNamespaceAndPath("mapinfo", "map_info");

    @Override
    public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
        Entity entity = accessor.getEntity();

        ItemStack stack = ItemStack.EMPTY;
        if (entity instanceof ItemFrame frame) {
            stack = frame.getItem();
        } else if (entity instanceof ItemEntity item) {
            stack = item.getItem();
        }
        if (stack.isEmpty() || !stack.is(Items.FILLED_MAP)) {
            return;
        }

        MapPreviewData data = MapInfo.read(stack);
        tooltip.add(MapInfoText.badgeColored(MapInfoText.status(data)));
        for (Component line : MapInfoText.lines(data, Screen.hasShiftDown())) {
            tooltip.add(line);
        }
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
