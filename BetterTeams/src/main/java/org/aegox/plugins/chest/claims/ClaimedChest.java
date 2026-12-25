package org.aegox.plugins.chest.claims;

import org.aegox.plugins.team.domain.Team;
import org.bukkit.Location;

import java.util.UUID;

/**
 * Representa un cofre reclamado por un clan.
 */
public class ClaimedChest {

    private final Location location;
    private final UUID clanId;
    private final boolean allowAllies; // Configurable por clan

    public ClaimedChest(Location location, UUID clanId, boolean allowAllies) {
        this.location = location;
        this.clanId = clanId;
        this.allowAllies = allowAllies;
    }

    public Location getLocation() {
        return location;
    }

    public UUID getClanId() {
        return clanId;
    }

    public boolean isAllowAllies() {
        return allowAllies;
    }

    public void setAllowAllies(boolean allowAllies) {
        // Nota: esta clase es inmutable, pero se deja para futura mutabilidad
    }
}
