package org.aegox.plugins.warp.system;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Pruebas para WarpManager (M10).
 */
class WarpManagerTest {

    private WarpManager warpManager;
    private org.aegox.plugins.team.domain.Team mockTeam;

    @BeforeEach
    void setUp() {
        warpManager = new WarpManager(Mockito.mock(org.aegox.plugins.core.Main.class));
        mockTeam = Mockito.mock(org.aegox.plugins.team.domain.Team.class);
        Mockito.when(mockTeam.getId()).thenReturn(UUID.randomUUID());
        Mockito.when(mockTeam.getLevel()).thenReturn(5);
    }

    @Test
    void debeEstablecerYObtenerWarp() {
        org.bukkit.Location loc = Mockito.mock(org.bukkit.Location.class);
        boolean result = warpManager.setWarp("hogar", mockTeam, loc, null, true);
        assertThat(result).isTrue();
        assertThat(warpManager.getWarp("hogar")).isNotNull();
    }

    @Test
    void noDebePermitirWarpDuplicado() {
        org.bukkit.Location loc = Mockito.mock(org.bukkit.Location.class);
        warpManager.setWarp("hogar", mockTeam, loc, null, true);
        boolean result = warpManager.setWarp("hogar", mockTeam, loc, null, true);
        assertThat(result).isFalse();
    }

    @Test
    void warpPublicoEsAccesible() {
        org.bukkit.Location loc = Mockito.mock(org.bukkit.Location.class);
        warpManager.setWarp("publico", mockTeam, loc, null, true);
        org.bukkit.entity.Player mockPlayer = Mockito.mock(org.bukkit.entity.Player.class);
        Mockito.when(mockPlayer.getUniqueId()).thenReturn(UUID.randomUUID());
        assertThat(warpManager.canUseWarp(mockPlayer, warpManager.getWarp("publico"))).isTrue();
    }

    @Test
    void maxWarpsPorNivel() {
        assertThat(warpManager.getMaxWarps(5)).isEqualTo(2);
        assertThat(warpManager.getMaxWarps(15)).isEqualTo(4);
        assertThat(warpManager.getMaxWarps(30)).isEqualTo(8);
    }
}
