package com.mapinfo.client;

import com.mapinfo.MapInfoText;
import com.mapinfo.MapPreviewData;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import java.util.ArrayList;
import java.util.List;

/**
 * Tooltip del mapa: imagen arriba, una etiqueta de estado (ORIGINAL / COPIA /
 * SIN REGISTRO) y debajo el panel de información con una franja de color.
 */
@Environment(EnvType.CLIENT)
public class MapPreviewClientComponent implements ClientTooltipComponent {

    private static final Identifier MAP_BACKGROUND =
            Identifier.withDefaultNamespace("textures/map/map_background.png");

    private static final int FRAME = 66;
    private static final int LINE_HEIGHT = 10;
    private static final int BADGE_HEIGHT = 12;
    private static final int INDENT = 6;

    private final MapPreviewData data;
    private final MapItemSavedData mapData; // null si el cliente no tiene los píxeles
    private final MapInfoText.Status status;
    private final Component badge;
    private final List<Component> lines = new ArrayList<>();

    public MapPreviewClientComponent(MapPreviewData data) {
        this.data = data;

        Minecraft mc = Minecraft.getInstance();
        MapItemSavedData saved = null;
        if (data.mapId() != null && mc.level != null) {
            saved = mc.level.getMapData(new MapId(data.mapId()));
        }
        this.mapData = saved;

        this.status = MapInfoText.status(data);
        this.badge = MapInfoText.badge(status);

        boolean showUuid = Screen.hasShiftDown() || mc.options.advancedItemTooltips;
        this.lines.addAll(MapInfoText.lines(data, showUuid));
        if (!showUuid && (data.creatorUuid() != null || data.duplicatorUuid() != null)) {
            this.lines.add(Component.literal("Shift: ver UUID")
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
    }

    private int imageBlock() {
        return mapData != null ? FRAME : 0;
    }

    private int badgeWidth(Font font) {
        return font.width(badge) + 8;
    }

    @Override
    public int getHeight(Font font) {
        return imageBlock() + BADGE_HEIGHT + 2 + lines.size() * LINE_HEIGHT + 2;
    }

    @Override
    public int getWidth(Font font) {
        int textWidth = 0;
        for (Component line : lines) {
            textWidth = Math.max(textWidth, font.width(line));
        }
        return Math.max(Math.max(imageBlock(), badgeWidth(font)), INDENT + textWidth);
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        int fullWidth = getWidth(font);
        int top = y;

        // 1) Imagen del mapa (centrada)
        if (mapData != null) {
            int imgX = x + (fullWidth - FRAME) / 2;
            int imgY = y - 2;

            graphics.blit(RenderPipelines.GUI_TEXTURED, MAP_BACKGROUND,
                    imgX, imgY, 0f, 0f, FRAME, FRAME, FRAME, FRAME);

            MapRenderState state = new MapRenderState();
            Minecraft.getInstance().getMapRenderer()
                    .extractRenderState(new MapId(data.mapId()), mapData, state);

            graphics.pose().pushMatrix();
            graphics.pose().translate(imgX + 4, imgY + 4);
            graphics.pose().scale(0.45F, 0.45F);
            graphics.map(state);
            graphics.pose().popMatrix();

            top += FRAME;
        }

        // 2) Etiqueta de estado (centrada, con fondo de color)
        int color = MapInfoText.statusColor(status);
        int bw = badgeWidth(font);
        int bx = x + (fullWidth - bw) / 2;
        graphics.fill(bx, top, bx + bw, top + BADGE_HEIGHT - 1, color);
        graphics.text(font, badge, bx + 4, top + 2, 0xFFFFFFFF);
        top += BADGE_HEIGHT + 2;

        // 3) Panel de información con franja lateral del color del estado
        graphics.fill(x, top, x + 2, top + lines.size() * LINE_HEIGHT - 1, color);
        int textY = top;
        for (Component line : lines) {
            graphics.text(font, line, x + INDENT, textY, 0xFFFFFFFF);
            textY += LINE_HEIGHT;
        }
    }
}
