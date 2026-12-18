package com.mapinfo.client;

import com.mapinfo.MapPreviewData;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;

public class MapInfoClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientTooltipComponentCallback.EVENT.register(data -> {
            if (data instanceof MapPreviewData preview) {
                return new MapPreviewClientComponent(preview);
            }
            return null;
        });
    }
}
