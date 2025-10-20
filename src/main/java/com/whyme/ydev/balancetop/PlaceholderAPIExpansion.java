package com.whyme.ydev.balancetop;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

public class PlaceholderAPIExpansion extends PlaceholderExpansion {

    private final Main plugin;
    private final DataManager dataManager;

    public PlaceholderAPIExpansion(Main plugin, DataManager dataManager) {
        this.plugin = plugin;
        this.dataManager = dataManager;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "ybalancetop";
    }

    @Override
    public @NotNull String getAuthor() {
        return "ydev";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) {
            return null;
        }

        switch (params.toLowerCase()) {
            case "place":
                return String.valueOf(dataManager.getPlayerPosition(player.getUniqueId()));
            case "invested":
                return String.valueOf(dataManager.getInvestment(player.getUniqueId()));
            case "invested_total":
                return String.valueOf(dataManager.getTotalInvestments());
            case "invested_players":
                return String.valueOf(dataManager.getInvestorCount());
            default:
                return null;
        }
    }
}