package org.aegox.plugins.allies.relations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Pruebas para ClanRelationManager (M15).
 */
class ClanRelationManagerTest {

    private ClanRelationManager manager;
    private UUID clanA;
    private UUID clanB;

    @BeforeEach
    void setUp() {
        manager = new ClanRelationManager(null);
        clanA = UUID.randomUUID();
        clanB = UUID.randomUUID();
    }

    @Test
    void debeEstablecerYObtenerAlianzaBasica() {
        manager.setAlliance(clanA, clanB, AllianceLevel.BASIC);
        assertThat(manager.isAllied(clanA, clanB)).isTrue();
        assertThat(manager.getAllianceLevel(clanA, clanB)).isEqualTo(AllianceLevel.BASIC);
        assertThat(manager.isAllied(clanB, clanA)).isTrue(); // Simétrica
    }

    @Test
    void debeDeclararGuerraYRemoverAlianza() {
        manager.setAlliance(clanA, clanB, AllianceLevel.ADVANCED);
        manager.declareWar(clanA, clanB);
        assertThat(manager.isEnemy(clanA, clanB)).isTrue();
        assertThat(manager.isAllied(clanA, clanB)).isFalse();
    }

    @Test
    void alianzaAvanzadaPermiteWarAssist() {
        manager.setAlliance(clanA, clanB, AllianceLevel.ADVANCED);
        ClanRelation rel = manager.getRelation(clanA, clanB);
        assertThat(rel.canWarAssist()).isTrue();
    }

    @Test
    void alianzaBasicaNoPermiteWarAssist() {
        manager.setAlliance(clanA, clanB, AllianceLevel.BASIC);
        ClanRelation rel = manager.getRelation(clanA, clanB);
        assertThat(rel.canWarAssist()).isFalse();
    }

    @Test
    void solicitudDeAlianzaConExpiracion() {
        boolean requested = manager.requestAlliance(clanA, clanB, 60000);
        assertThat(requested).isTrue();
        assertThat(manager.hasPendingRequest(clanA, clanB)).isTrue();
    }

    @Test
    void aceptarAlianzaEliminaSolicitud() {
        manager.requestAlliance(clanA, clanB, 60000);
        manager.acceptAlliance(clanA, clanB, AllianceLevel.BASIC);
        assertThat(manager.hasPendingRequest(clanA, clanB)).isFalse();
        assertThat(manager.isAllied(clanA, clanB)).isTrue();
    }

    @Test
    void obtenerAliadosYEnemigos() {
        manager.setAlliance(clanA, clanB, AllianceLevel.BASIC);
        assertThat(manager.getAllies(clanA)).contains(clanB);
        assertThat(manager.getEnemies(clanA)).isEmpty();

        manager.declareWar(clanA, clanB);
        assertThat(manager.getEnemies(clanA)).contains(clanB);
        assertThat(manager.getAllies(clanA)).isEmpty();
    }

    @Test
    void maxAlliesPorNivel() {
        assertThat(manager.getMaxAllies(5)).isEqualTo(3);
        assertThat(manager.getMaxAllies(15)).isEqualTo(5);
        assertThat(manager.getMaxAllies(30)).isEqualTo(8);
    }
}
