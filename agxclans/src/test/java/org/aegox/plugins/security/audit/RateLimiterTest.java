package org.aegox.plugins.security.audit;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.*;

/**
 * Pruebas para RateLimiter (M19).
 */
class RateLimiterTest {

    private final RateLimiter limiter = new RateLimiter(Mockito.mock(org.aegox.plugins.core.Main.class));

    @Test
    void debePermitirHastaElLimite() {
        assertThat(limiter.canExecute("player1", "clan.create", 3)).isTrue();
        assertThat(limiter.canExecute("player1", "clan.create", 3)).isTrue();
        assertThat(limiter.canExecute("player1", "clan.create", 3)).isTrue();
        assertThat(limiter.canExecute("player1", "clan.create", 3)).isFalse();
    }

    @Test
    void diferentesJugadoresTienenLimitesIndependientes() {
        assertThat(limiter.canExecute("player1", "clan.create", 1)).isTrue();
        assertThat(limiter.canExecute("player1", "clan.create", 1)).isFalse();
        assertThat(limiter.canExecute("player2", "clan.create", 1)).isTrue();
    }

    @Test
    void cooldownFunciona() {
        limiter.setCooldown("player1", "clan.warp", 5);
        assertThat(limiter.isOnCooldown("player1", "clan.warp")).isTrue();
        assertThat(limiter.getRemainingCooldown("player1", "clan.warp")).isGreaterThan(0);
    }
}
