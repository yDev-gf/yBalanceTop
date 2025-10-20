package com.whyme.ydev.balancetop;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlaceholderManager {

    private final Main plugin;
    private final DataManager dataManager;

    public PlaceholderManager(Main plugin, DataManager dataManager) {
        this.plugin = plugin;
        this.dataManager = dataManager;
    }

    public String replacePlaceholders(String text, Player player) {
        if (text == null || player == null) {
            return text;
        }

        UUID playerUUID = player.getUniqueId();

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("{player}", player.getName());
        placeholders.put("{place}", String.valueOf(dataManager.getPlayerPosition(playerUUID)));
        placeholders.put("{invested}", String.valueOf(dataManager.getInvestment(playerUUID)));
        placeholders.put("{invested_total}", String.valueOf(dataManager.getTotalInvestments()));
        placeholders.put("{invested_players}", String.valueOf(dataManager.getInvestorCount()));

        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            text = text.replace(entry.getKey(), entry.getValue());
        }

        return text;
    }

    public String replacePlaceholders(String text, UUID playerUUID) {
        if (text == null || playerUUID == null) {
            return text;
        }

        String playerName = plugin.getServer().getOfflinePlayer(playerUUID).getName();
        if (playerName == null) playerName = "Неизвестный";

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("{player}", playerName);
        placeholders.put("{place}", String.valueOf(dataManager.getPlayerPosition(playerUUID)));
        placeholders.put("{invested}", String.valueOf(dataManager.getInvestment(playerUUID)));
        placeholders.put("{invested_total}", String.valueOf(dataManager.getTotalInvestments()));
        placeholders.put("{invested_players}", String.valueOf(dataManager.getInvestorCount()));

        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            text = text.replace(entry.getKey(), entry.getValue());
        }

        return text;
    }

    public String replaceBasicPlaceholders(String text) {
        if (text == null) {
            return text;
        }

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("{invested_total}", String.valueOf(dataManager.getTotalInvestments()));
        placeholders.put("{invested_players}", String.valueOf(dataManager.getInvestorCount()));

        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            text = text.replace(entry.getKey(), entry.getValue());
        }

        return text;
    }
}
