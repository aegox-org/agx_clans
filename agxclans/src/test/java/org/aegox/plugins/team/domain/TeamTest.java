package org.aegox.plugins.team.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

import org.aegox.plugins.storage.engine.TeamStorage;

/**
 * Pruebas unitarias para la clase Team (M2).
 */
class TeamTest {

    private Team team;
    private TeamStorage mockStorage;

    @BeforeEach
    void setUp() {
        team = new Team(UUID.randomUUID(), mockStorage);
        team.setName("EquipoTest");
        team.setTag("ET");
    }

    @Test
    void debeCrearEquipoConNombreYTag() {
        assertThat(team.getName()).isEqualTo("EquipoTest");
        assertThat(team.getTag()).isEqualTo("ET");
    }

    @Test
    void debeAgregarYEliminarMiembro() {
        UUID uuid = UUID.randomUUID();
        assertThat(team.addMember(uuid, "DEFAULT")).isTrue();
        assertThat(team.isMember(uuid)).isTrue();
        assertThat(team.removeMember(uuid)).isTrue();
        assertThat(team.isMember(uuid)).isFalse();
    }

    @Test
    void noDebeAgregarMiembroDuplicado() {
        UUID uuid = UUID.randomUUID();
        team.addMember(uuid, "DEFAULT");
        assertThat(team.addMember(uuid, "ADMIN")).isFalse();
    }

    @Test
    void debeAsignarYObtenerRol() {
        UUID uuid = UUID.randomUUID();
        team.addMember(uuid, "ADMIN");
        assertThat(team.getRole(uuid)).isEqualTo("ADMIN");
    }

    @Test
    void debeAgregarYRemoverAliado() {
        UUID other = UUID.randomUUID();
        team.addAlly(other);
        assertThat(team.isAlly(other)).isTrue();
        team.removeAlly(other);
        assertThat(team.isAlly(other)).isFalse();
    }

    @Test
    void debeAgregarYRemoverEnemigo() {
        UUID enemy = UUID.randomUUID();
        team.addEnemy(enemy);
        assertThat(team.isEnemy(enemy)).isTrue();
        team.removeEnemy(enemy);
        assertThat(team.isEnemy(enemy)).isFalse();
    }

    @Test
    void alAgregarAliadoNoDebeSerEnemigo() {
        UUID other = UUID.randomUUID();
        team.addEnemy(other);
        team.addAlly(other);
        assertThat(team.isEnemy(other)).isFalse();
        assertThat(team.isAlly(other)).isTrue();
    }

    @Test
    void debeObtenerLimiteDeMiembrosPorNivel() {
        team.setLevel(1);
        assertThat(team.getMemberLimit()).isEqualTo(5);
        team.setLevel(15);
        assertThat(team.getMemberLimit()).isEqualTo(10);
        team.setLevel(30);
        assertThat(team.getMemberLimit()).isEqualTo(20);
    }

    @Test
    void equipoNoDebeEstarDisueltoPorDefecto() {
        assertThat(team.isDisbanded()).isFalse();
    }
}
