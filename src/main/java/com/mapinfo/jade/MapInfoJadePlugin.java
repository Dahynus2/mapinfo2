package com.mapinfo.jade;

import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;

/** Integración opcional con Jade: solo se carga si Jade está instalado. */
public class MapInfoJadePlugin implements IWailaPlugin {

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        // Mapas colocados en marcos (incluye marcos luminosos)...
        registration.registerEntityComponent(MapInfoJadeProvider.INSTANCE, ItemFrame.class);
        // ...y mapas tirados en el suelo.
        registration.registerEntityComponent(MapInfoJadeProvider.INSTANCE, ItemEntity.class);
    }
}
