package org.aegox.plugins.security.audit;

import org.aegox.plugins.core.Main;

import java.util.*;
import java.util.regex.*;

public class InputSanitizer {

    private final Main plugin;
    private final List<Pattern> dangerousPatterns;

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

        String[] dangerousWords = {
                "nazi", "naz1", "n4zi", "sexo", "s3xo", "porno", "p0rno",
                "hack", "h4ck", "exploit", "3xploit", "cheat", "ch34t",
                "dox", "d0x", "swat", "sw4t", "terror", "t3rror"
        };

        for (String word : dangerousWords) {
            patterns.add(Pattern.compile(word, Pattern.CASE_INSENSITIVE));
        }

        patterns.add(Pattern.compile("(<|>|&|#|;|\\$|`|\\|)", Pattern.CASE_INSENSITIVE));
        patterns.add(Pattern.compile("(script|javascript|eval|expression)", Pattern.CASE_INSENSITIVE));
        patterns.add(Pattern.compile("(SELECT|INSERT|UPDATE|DELETE|DROP|ALTER|CREATE|EXEC|EXECUTE)", Pattern.CASE_INSENSITIVE));
        patterns.add(Pattern.compile("(--|#|/\\*|\\*/)", Pattern.CASE_INSENSITIVE));

        return patterns;
    }

    public boolean isSafe(String text) {
        if (text == null || text.isEmpty()) return true;
        for (Pattern pattern : dangerousPatterns) {
            if (pattern.matcher(text).find()) {
                return false;
            }
        }
        return true;
    }

    public boolean isValidTeamName(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        String trimmed = name.trim();
        if (trimmed.length() < MIN_TEAM_NAME_LENGTH || trimmed.length() > MAX_TEAM_NAME_LENGTH) return false;
        return isSafe(trimmed);
    }

    public boolean isValidWarpName(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        String trimmed = name.trim();
        if (trimmed.length() < 1 || trimmed.length() > MAX_WARP_NAME_LENGTH) return false;
        return isSafe(trimmed);
    }

    public boolean isValidDescription(String description) {
        if (description == null) return true;
        if (description.length() > MAX_DESCRIPTION_LENGTH) return false;
        return isSafe(description);
    }

    public boolean isValidTag(String tag) {
        if (tag == null || tag.trim().isEmpty()) return true;
        String trimmed = tag.trim();
        if (trimmed.length() > MAX_TAG_LENGTH) return false;
        return isSafe(trimmed);
    }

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
        return text.replaceAll("[\\p{Cntrl}]", "");
    }
}
