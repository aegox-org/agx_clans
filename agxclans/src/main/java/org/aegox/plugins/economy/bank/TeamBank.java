package org.aegox.plugins.economy.bank;

import org.aegox.plugins.core.Main;
import org.aegox.plugins.team.domain.Team;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Banco de equipo. Usa Vault si está disponible, si no usa sistema interno.
 * Impuestos (team tax) configurables y aplicados automáticamente.
 */
public class TeamBank {

    private final Main plugin;
    private Economy vaultEconomy = null;
    private boolean useVault = false;
    private final Map<UUID, Double> internalBalances = new HashMap<>();

    public TeamBank(Main plugin) {
        this.plugin = plugin;
        setupEconomy();
    }

    private void setupEconomy() {
        if (plugin.getConfig().getBoolean("useVault", true)) {
            RegisteredServiceProvider<Economy> rsp = plugin.getServer().getServicesManager().getRegistration(Economy.class);
            if (rsp != null) {
                vaultEconomy = rsp.getProvider();
                useVault = true;
                plugin.getLogger().info("Economía: Vault conectado");
            } else {
                plugin.getLogger().warning("Vault no encontrado, usando economía interna");
            }
        } else {
            plugin.getLogger().info("Economía: sistema interno habilitado");
        }
    }

    public boolean hasVault() {
        return useVault;
    }

    public double getBalance(Team team) {
        if (useVault && vaultEconomy != null) {
            return vaultEconomy.getBalance(plugin.getServer().getOfflinePlayer(team.getId().toString()));
        }
        return internalBalances.getOrDefault(team.getId(), 0.0);
    }

    public void setBalance(Team team, double amount) {
        if (useVault && vaultEconomy != null) {
            double current = vaultEconomy.getBalance(plugin.getServer().getOfflinePlayer(team.getId().toString()));
            vaultEconomy.withdrawPlayer(plugin.getServer().getOfflinePlayer(team.getId().toString()), current);
            vaultEconomy.depositPlayer(plugin.getServer().getOfflinePlayer(team.getId().toString()), amount);
        } else {
            internalBalances.put(team.getId(), amount);
        }
        team.setBalance(amount);
    }

    /**
     * Deposita dinero al banco del equipo. Si está habilitado el impuesto de equipo,
     * un porcentaje se retiene automáticamente.
     *
     * @param team   el equipo
     * @param amount cantidad a depositar
     * @return true si el depósito se realizó con éxito
     */
    public boolean deposit(Team team, double amount) {
        if (amount <= 0) return false;

        double amountToDeposit = amount;
        double taxAmount = 0.0;

        // Aplicar impuesto de equipo si está habilitado
        if (plugin.getConfig().getBoolean("teamTaxEnabled", false)) {
            double percentage = plugin.getConfig().getDouble("teamTaxPercentage", 5.0);
            taxAmount = amount * (percentage / 100.0);
            amountToDeposit = amount - taxAmount;

            if (taxAmount > 0) {
                plugin.getLogger().info("Impuesto de equipo aplicado: " + taxAmount + " de " + amount);
            }
        }

        double current = getBalance(team);
        setBalance(team, current + amountToDeposit);
        return true;
    }

    public boolean withdraw(Team team, double amount) {
        if (amount <= 0) return false;
        double current = getBalance(team);
        if (current < amount) return false;
        setBalance(team, current - amount);
        return true;
    }

    /**
     * Aplica impuesto de equipo (team tax) sobre una ganancia individual.
     * Retorna la cantidad que va al banco del equipo.
     */
    public double applyTax(double amount, UUID playerUUID) {
        if (!plugin.getConfig().getBoolean("teamTaxEnabled", false)) {
            return 0.0;
        }
        double percentage = plugin.getConfig().getDouble("teamTaxPercentage", 5.0);
        return amount * (percentage / 100.0);
    }

    /**
     * Verifica límite de balance según nivel del equipo.
     */
    public boolean exceedsLimit(Team team, double newBalance) {
        int level = team.getLevel();
        double maxBalance;

        if (level <= 10) {
            maxBalance = plugin.getConfig().getDouble("maxBalanceLevel1", 10000.0);
        } else if (level <= 25) {
            maxBalance = plugin.getConfig().getDouble("maxBalanceLevel10", 100000.0);
        } else {
            maxBalance = plugin.getConfig().getDouble("maxBalanceLevel10", 100000.0) * (level / 10.0);
        }

        return newBalance > maxBalance;
    }

    /**
     * Calcula el impuesto que se aplicaría a una cantidad dada.
     * Útil para mostrar al usuario cuánto se retendrá antes de hacer el depósito.
     */
    public double calculateTax(double amount) {
        if (!plugin.getConfig().getBoolean("teamTaxEnabled", false)) {
            return 0.0;
        }
        double percentage = plugin.getConfig().getDouble("teamTaxPercentage", 5.0);
        return amount * (percentage / 100.0);
    }
}
