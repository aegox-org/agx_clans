package org.aegox.plugins.security.audit;

import org.aegox.plugins.core.Main;

import java.util.*;
import java.util.regex.*;

/**
 * Sanitización de entrada de usuarios.
 * Bloquea palabras peligrosas, patrones maliciosos y valida longitudes en nombres de clanes,
 * warps, descripciones y otros campos de usuario.
 */
public class InputSanitizer {

    private final Main plugin;
    private final List<Pattern> dangerousPatterns;

    // Límites configurables
    private static final int MAX_TEAM_NAME_LENGTH = 32;
    private static final int MIN_TEAM_NAME_LENGTH = 2;
    private static final int MAX_WARP_NAME_LENGTH = 32;
    private static final int MAX_DESCRIPTION_LENGTH = 256;
    private static final int MAX_TAG_LENGTH = 12;

    public InputSanitizer(Main plugin) {
        this.plugin = plugin;
        this.dangerousPatterns = buildDangerousPatterns();
    }

    private List<Pattern> buildDangerousPatterns() {
        List<Pattern> patterns = new ArrayList<>();

        // Palabras peligrosas (incluyendo variantes con números)
        String[] dangerousWords = {
                "nazi", "naz1", "n4zi", "sexo", "s3xo", "porno", "p0rno",
                "hack", "h4ck", "exploit", "3xploit", "cheat", "ch34t",
                "dox", "d0x", "swat", "sw4t", "terror", "t3rror"
        };

        for (String word : dangerousWords) {
            patterns.add(Pattern.compile(word, Pattern.CASE_INSENSITIVE));
        }

        // Patrones de inyección SQL y comandos
        patterns.add(Pattern.compile("(<|>|&|#|;|\\$|`|\\|)", Pattern.CASE_INSENSITIVE));
        patterns.add(Pattern.compile("(script|javascript|eval|expression)", Pattern.CASE_INSENSITIVE));
        patterns.add(Pattern.compile("(SELECT|INSERT|UPDATE|DELETE|DROP|ALTER|CREATE|EXEC|EXECUTE)", Pattern.CASE_INSENSITIVE));
        patterns.add(Pattern.compile("(--|#|/\\*|\\*/)", Pattern.CASE_INSENSITIVE));

        return patterns;
    }

    /**
     * Valida si un texto es seguro (no contiene palabras peligrosas ni inyección).
     * @return true si es seguro, false si contiene contenido peligroso
     */
    public boolean isSafe(String text) {
        if (text == null || text.isEmpty()) return true;
        for (Pattern pattern : dangerousPatterns) {
            if (pattern.matcher(text).find()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Valida si un nombre de equipo es válido (longitud, caracteres, sin contenido peligroso).
     * @return true si es válido
     */
    public boolean isValidTeamName(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        String trimmed = name.trim();
        if (trimmed.length() < MIN_TEAM_NAME_LENGTH || trimmed.length() > MAX_TEAM_NAME_LENGTH) return false;
        return isSafe(trimmed);
    }

    /**
     * Valida si un nombre de warp es válido.
     * @return true si es válido
     */
    public boolean isValidWarpName(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        String trimmed = name.trim();
        if (trimmed.length() < 1 || trimmed.length() > MAX_WARP_NAME_LENGTH) return false;
        return isSafe(trimmed);
    }

    /**
     * Valida si una descripción es válida.
     * @return true si es válida
     */
    public boolean isValidDescription(String description) {
        if (description == null) return true; // null es válido (sin descripción)
        if (description.length() > MAX_DESCRIPTION_LENGTH) return false;
        return isSafe(description);
    }

    /**
     * Valida si un tag es válido.
     * @return true si es válido
     */
    public boolean isValidTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) return true; // tag vacío es válido
        String trimmed = tag.trim();
        if (trimmed.length() > MAX_TAG_LENGTH) return false;
        return isSafe(trimmed);
    }

    /**
     * Devuelve la razón por la que un texto no es seguro.
     */
    public String getUnsafeReason(String text) {
        if (text == null || text.isEmpty()) return "";
        for (Pattern pattern : dangerousPatterns) {
            if (pattern.matcher(text).find()) {
                return "Contenido prohibido detectado: " + pattern.pattern();
            }
        }
        return "";
    }

    public String sanitize(String text) {
        if (text == null) return "";
        // Remover caracteres de control incluyendo \r, \n, \t
        return text.replaceAll("[\\p{Cntrl}]", "");
    }
}
