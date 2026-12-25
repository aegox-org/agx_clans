package org.aegox.plugins.security.audit;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.*;

/**
 * Pruebas para InputSanitizer (M19).
 */
class InputSanitizerTest {

    private final InputSanitizer sanitizer = new InputSanitizer(Mockito.mock(org.aegox.plugins.core.Main.class));

    @Test
    void textoSeguroDebePasar() {
        assertThat(sanitizer.isSafe("MiClan123")).isTrue();
        assertThat(sanitizer.isSafe("Warp_Hogar")).isTrue();
    }

    @Test
    void palabrasPeligrosasDebenBloquearse() {
        assertThat(sanitizer.isSafe("NaziClan")).isFalse();
        assertThat(sanitizer.isSafe("naz1clan")).isFalse();
        assertThat(sanitizer.isSafe("MiS3xo")).isFalse();
        assertThat(sanitizer.isSafe("P0rnoWarp")).isFalse();
    }

    @Test
    void caracteresPeligrososDebenBloquearse() {
        assertThat(sanitizer.isSafe("clan<script>")).isFalse();
        assertThat(sanitizer.isSafe("clan;drop table")).isFalse();
        assertThat(sanitizer.isSafe("clan`eval`")).isFalse();
    }

    @Test
    void getUnsafeReasonDebeRetornarMotivo() {
        String reason = sanitizer.getUnsafeReason("NaziClan");
        assertThat(reason).isNotEmpty();
        assertThat(reason).contains("nazi");
    }

    @Test
    void sanitizeDebeRemoverCaracteresDeControl() {
        String clean = sanitizer.sanitize("Clan\nCon\tSaltos\r");
        assertThat(clean).doesNotContain("\n");
        assertThat(clean).doesNotContain("\r");
    }
}
