package org.aegox.plugins.security.audit;

import org.aegox.plugins.core.Main;

import java.util.*;
import java.util.regex.*;

/**
 * Sanitización de entrada de usuarios.
 * Bloquea palabras peligrosas y patrones maliciosos en nombres de clanes, warps, descripciones.
 */
public class InputSanitizer {

    private final Main plugin;
    private final List<Pattern> dangerousPatterns;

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

        // Patrones de inyección
        patterns.add(Pattern.compile("(<|>|&|#|;|\\$|`|\\|)", Pattern.CASE_INSENSITIVE));
        patterns.add(Pattern.compile("(script|javascript|eval|expression)", Pattern.CASE_INSENSITIVE));

        return patterns;
    }

    /**
     * Valida si un texto es seguro.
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
        // Remover caracteres de control y códigos de color no deseados
        return text.replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", "");
    }
}
