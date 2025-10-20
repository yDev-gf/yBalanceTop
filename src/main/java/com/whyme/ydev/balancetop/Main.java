package com.whyme.ydev.balancetop;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

    private DataManager dataManager;
    private EconomyManager economyManager;
    private InvestmentManager investmentManager;
    private PlaceholderManager placeholderManager;
    private CommandManager commandManager;

    @Override
    public void onEnable() {
        getLogger().info("                                                                                                                   ");
        getLogger().info("           ░████████              ░██                                             ░██████████                      ");
        getLogger().info("           ░██    ░██             ░██                                                 ░██                          ");
        getLogger().info("░██    ░██ ░██    ░██   ░██████   ░██  ░██████   ░████████   ░███████   ░███████      ░██     ░███████  ░████████  ");
        getLogger().info("░██    ░██ ░████████         ░██  ░██       ░██  ░██    ░██ ░██    ░██ ░██    ░██     ░██    ░██    ░██ ░██    ░██ ");
        getLogger().info("░██    ░██ ░██     ░██  ░███████  ░██  ░███████  ░██    ░██ ░██        ░█████████     ░██    ░██    ░██ ░██    ░██ ");
        getLogger().info("░██   ░███ ░██     ░██ ░██   ░██  ░██ ░██   ░██  ░██    ░██ ░██    ░██ ░██            ░██    ░██    ░██ ░███   ░██ ");
        getLogger().info(" ░█████░██ ░█████████   ░█████░██ ░██  ░█████░██ ░██    ░██  ░███████   ░███████      ░██     ░███████  ░██░█████  ");
        getLogger().info("       ░██                                                                                              ░██        ");
        getLogger().info(" ░███████                                                                                               ░██        ");
        getLogger().info("                                                                                                                   ");

        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }

        saveDefaultConfig();

        dataManager = new DataManager(this);
        economyManager = new EconomyManager(this);
        investmentManager = new InvestmentManager(this, dataManager, economyManager);
        placeholderManager = new PlaceholderManager(this, dataManager);
        commandManager = new CommandManager(this, dataManager, investmentManager, economyManager, placeholderManager);

        getCommand("ybalancetop").setExecutor(commandManager);
        getCommand("ybaltop").setExecutor(commandManager);
        getCommand("ybtop").setExecutor(commandManager);
        getCommand("ybt").setExecutor(commandManager);

        getCommand("ybalancetop").setTabCompleter(commandManager);
        getCommand("ybaltop").setTabCompleter(commandManager);
        getCommand("ybtop").setTabCompleter(commandManager);
        getCommand("ybt").setTabCompleter(commandManager);

        getServer().getScheduler().runTaskLater(this, () -> {
            if (!economyManager.isEnabled()) {
                getLogger().info("Error: Economy");
                economyManager.retryEconomySetup();
            }
        }, 60L);

        if (getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new PlaceholderAPIExpansion(this, dataManager).register();
            getLogger().info("PlaceholderAPI Зарегестрирован");
        } else {
            getLogger().info("PlaceholderAPI не найден");
        }

        getLogger().info("yBalanceTop успешно запущен!");
    }

    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.saveData();
        }

        getLogger().info("yBalanceTop выключен.");
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public EconomyManager getEconomyManager() {
        return economyManager;
    }

    public InvestmentManager getInvestmentManager() {
        return investmentManager;
    }

    public PlaceholderManager getPlaceholderManager() {
        return placeholderManager;
    }
}
