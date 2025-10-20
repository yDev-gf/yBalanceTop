package com.whyme.ydev.balancetop;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

public class EconomyManager {

    private final Main plugin;
    private Economy economy;
    private boolean enabled = false;

    public EconomyManager(Main plugin) {
        this.plugin = plugin;
        setupEconomy();
    }

    private boolean setupEconomy() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            plugin.getLogger().severe("Vault не найден! Плагин не сможет работать с экономикой.");
            return false;
        }

        RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            plugin.getLogger().severe("Экономика Vault не найдена! Установите плагин экономики.");
            return false;
        }

        economy = rsp.getProvider();
        enabled = true;

        plugin.getLogger().info("Интеграция с экономикой Vault установлена: " + economy.getName());
        return true;
    }

    public void retryEconomySetup() {
        plugin.getLogger().info("Повторная попытка инициализации экономики...");
        setupEconomy();
    }

    public boolean isEnabled() {
        return enabled && economy != null;
    }

    public boolean withdrawPlayer(Player player, double amount) {
        if (!isEnabled()) {
            plugin.getLogger().warning("Экономика не доступна!");
            return false;
        }

        double balance = economy.getBalance(player);
        plugin.getLogger().info(String.format("Попытка списания %.2f у игрока %s (баланс: %.2f)",
            amount, player.getName(), balance));

        if (balance < amount) {
            plugin.getLogger().warning(String.format("Недостаточно средств! Баланс: %.2f, требуется: %.2f",
                balance, amount));
            return false;
        }

        boolean result = economy.withdrawPlayer(player, amount).transactionSuccess();
        plugin.getLogger().info(String.format("Результат списания для %s: %s", player.getName(), result));
        return result;
    }

    public boolean depositPlayer(Player player, double amount) {
        if (!isEnabled()) {
            plugin.getLogger().warning("Экономика не доступна!");
            return false;
        }

        return economy.depositPlayer(player, amount).transactionSuccess();
    }

    public double getBalance(Player player) {
        if (!isEnabled()) {
            return 0.0;
        }

        return economy.getBalance(player);
    }

    public String getCurrencyName() {
        if (!isEnabled()) {
            return "монет";
        }

        return economy.currencyNamePlural();
    }

    public String getCurrencySymbol() {
        if (!isEnabled()) {
            return "$";
        }

        return economy.currencyNameSingular();
    }

    public String format(double amount) {
        if (!isEnabled()) {
            return String.format("%.2f монет", amount);
        }

        return economy.format(amount);
    }
}
