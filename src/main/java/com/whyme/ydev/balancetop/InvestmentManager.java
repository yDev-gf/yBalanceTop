package com.whyme.ydev.balancetop;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class InvestmentManager {

    private final Main plugin;
    private final DataManager dataManager;
    private final EconomyManager economyManager;

    private final Map<UUID, Long> cooldowns = new HashMap<>();

    private long minAmount;
    private long maxAmount;
    private long cooldownSeconds;

    public InvestmentManager(Main plugin, DataManager dataManager, EconomyManager economyManager) {
        this.plugin = plugin;
        this.dataManager = dataManager;
        this.economyManager = economyManager;
        loadConfig();
    }

    public void loadConfig() {
        plugin.reloadConfig();
        this.minAmount = plugin.getConfig().getLong("limits.min-amount", 100);
        this.maxAmount = plugin.getConfig().getLong("limits.max-amount", 10000);
        this.cooldownSeconds = plugin.getConfig().getLong("limits.cooldown", 300);
    }

    public InvestmentResult invest(Player player, long amount) {
        UUID playerUUID = player.getUniqueId();

        if (amount < minAmount) {
            return InvestmentResult.MIN_AMOUNT_EXCEEDED;
        }

        if (maxAmount > 0 && amount > maxAmount) {
            return InvestmentResult.MAX_AMOUNT_EXCEEDED;
        }

        if (cooldownSeconds > 0) {
            long lastInvestment = cooldowns.getOrDefault(playerUUID, 0L);
            long currentTime = System.currentTimeMillis() / 1000;
            long timeSinceLastInvestment = currentTime - lastInvestment;

            if (timeSinceLastInvestment < cooldownSeconds) {
                return InvestmentResult.COOLDOWN_ACTIVE;
            }
        }

        if (!economyManager.withdrawPlayer(player, amount)) {
            return InvestmentResult.INSUFFICIENT_FUNDS;
        }

        dataManager.addInvestment(playerUUID, amount);
        cooldowns.put(playerUUID, System.currentTimeMillis() / 1000);

        return InvestmentResult.SUCCESS;
    }

    public long getCooldownRemaining(UUID playerUUID) {
        if (cooldownSeconds <= 0) {
            return 0;
        }

        long lastInvestment = cooldowns.getOrDefault(playerUUID, 0L);
        long currentTime = System.currentTimeMillis() / 1000;
        long timeSinceLastInvestment = currentTime - lastInvestment;

        if (timeSinceLastInvestment >= cooldownSeconds) {
            return 0;
        }

        return cooldownSeconds - timeSinceLastInvestment;
    }

    public long getMinAmount() {
        return minAmount;
    }

    public long getMaxAmount() {
        return maxAmount;
    }

    public long getCooldownSeconds() {
        return cooldownSeconds;
    }

    public enum InvestmentResult {
        SUCCESS("Инвестиция успешна"),
        INSUFFICIENT_FUNDS("Недостаточно средств"),
        MIN_AMOUNT_EXCEEDED("Сумма ниже минимума"),
        MAX_AMOUNT_EXCEEDED("Сумма выше максимума"),
        COOLDOWN_ACTIVE("Кулдаун активен");

        private final String description;

        InvestmentResult(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
