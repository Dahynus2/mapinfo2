package com.mapinfo;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;

/** Textos compartidos por el tooltip, Jade y el comando. */
public final class MapInfoText {

    public enum Status {
        ORIGINAL, COPY, UNKNOWN
    }

    private MapInfoText() {
    }

    public static Status status(MapPreviewData d) {
        if (d.duplicate()) {
            return Status.COPY;
        }
        return d.creator() != null ? Status.ORIGINAL : Status.UNKNOWN;
    }

    /** Color de fondo (ARGB) de la etiqueta de estado. */
    public static int statusColor(Status status) {
        return switch (status) {
            case ORIGINAL -> 0xFF2E9E4F;
            case COPY -> 0xFFC0392B;
            case UNKNOWN -> 0xFF6B7280;
        };
    }

    private static String statusName(Status status) {
        return switch (status) {
            case ORIGINAL -> "ORIGINAL";
            case COPY -> "COPIA";
            case UNKNOWN -> "SIN REGISTRO";
        };
    }

    /** Texto blanco en negrita, pensado para dibujarse sobre un fondo de color. */
    public static MutableComponent badge(Status status) {
        return Component.literal(statusName(status)).withStyle(ChatFormatting.BOLD, ChatFormatting.WHITE);
    }

    /** Texto de color (sin fondo), para Jade y el chat. */
    public static MutableComponent badgeColored(Status status) {
        ChatFormatting color = switch (status) {
            case ORIGINAL -> ChatFormatting.GREEN;
            case COPY -> ChatFormatting.RED;
            case UNKNOWN -> ChatFormatting.GRAY;
        };
        return Component.literal("● " + statusName(status)).withStyle(ChatFormatting.BOLD, color);
    }

    public static List<Component> lines(MapPreviewData d, boolean showUuid) {
        List<Component> out = new ArrayList<>();

        out.add(line("Creador: ", d.creator() != null ? d.creator() : "desconocido", ChatFormatting.WHITE));
        if (showUuid && d.creatorUuid() != null) {
            out.add(uuidLine(d.creatorUuid()));
        }

        if (d.duplicate()) {
            // En los duplicados NO se muestran las coordenadas.
            out.add(line("Duplicado por: ",
                    d.duplicator() != null ? d.duplicator() : "(al sacarlo)", ChatFormatting.RED));
            if (showUuid && d.duplicatorUuid() != null) {
                out.add(uuidLine(d.duplicatorUuid()));
            }
        } else if (d.x() != null && d.z() != null) {
            out.add(line("Coords aprox.: ", "X " + d.x() + "   Z " + d.z(), ChatFormatting.YELLOW));
            if (d.dimension() != null) {
                out.add(line("Dimensión: ", prettyDimension(d.dimension()), dimensionColor(d.dimension())));
            }
        }

        if (d.mapId() != null) {
            out.add(line("ID del mapa: ", "#" + d.mapId(), ChatFormatting.GRAY));
        }
        return out;
    }

    public static String prettyDimension(String id) {
        return switch (id) {
            case "minecraft:overworld" -> "Overworld";
            case "minecraft:the_nether" -> "Nether";
            case "minecraft:the_end" -> "End";
            default -> id;
        };
    }

    private static ChatFormatting dimensionColor(String id) {
        return switch (id) {
            case "minecraft:overworld" -> ChatFormatting.GREEN;
            case "minecraft:the_nether" -> ChatFormatting.RED;
            case "minecraft:the_end" -> ChatFormatting.LIGHT_PURPLE;
            default -> ChatFormatting.AQUA;
        };
    }

    private static MutableComponent line(String label, String value, ChatFormatting valueColor) {
        return Component.literal(label).withStyle(ChatFormatting.GRAY)
                .append(Component.literal(value).withStyle(valueColor));
    }

    private static MutableComponent uuidLine(String uuid) {
        return Component.literal("  UUID: " + uuid).withStyle(ChatFormatting.DARK_GRAY);
    }
}
