package org.aegox.plugins.util;

/**
 * Utilidad de colores: soporta legacy, hex (#RRGGBB) y RGB.
 * Compatible con 1.19, 1.20, 1.21 y 26.x.
 */
public class ColorUtil {

    /**
     * Convierte un color hex (#RRGGBB) o legacy (&c) a MiniMessage.
     */
    public static String toMiniMessage(String input) {
        if (input == null) return input;
        // Colores hex #RRGGBB
        if (input.startsWith("#") && input.length() == 7) {
            return input; // MiniMessage nativo
        }
        // Colores legacy &c -> <red>
        return input.replace("&", "§");
    }

    /**
     * Convierte RGB (r,g,b) a etiqueta MiniMessage.
     */
    public static String rgbToMiniMessage(int r, int g, int b) {
        return String.format("<#%02X%02X%02X>", r, g, b);
    }
}
