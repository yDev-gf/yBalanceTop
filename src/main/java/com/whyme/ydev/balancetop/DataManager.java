package com.whyme.ydev.balancetop;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class DataManager {

    private final Main plugin;
    private final File dataFile;
    private final YamlConfiguration dataConfig;
    private final Map<UUID, Long> investments = new HashMap<>();

    public DataManager(Main plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data.yml");
        this.dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        loadData();
    }

    public void loadData() {
        if (dataFile.exists()) {
            for (String key : dataConfig.getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(key);
                    long amount = dataConfig.getLong(key);
                    investments.put(uuid, amount);
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Неверный UUID в файле данных: " + key);
                }
            }
        }
        plugin.getLogger().info("Загружено " + investments.size() + " записей инвестиций");
    }

    public void saveData() {
        dataConfig.getKeys(false).forEach(key -> dataConfig.set(key, null));

        for (Map.Entry<UUID, Long> entry : investments.entrySet()) {
            dataConfig.set(entry.getKey().toString(), entry.getValue());
        }

        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Не удалось сохранить данные инвестиций: " + e.getMessage());
        }
    }

    public void addInvestment(UUID playerUUID, long amount) {
        investments.put(playerUUID, investments.getOrDefault(playerUUID, 0L) + amount);
        saveData();
    }

    public long getInvestment(UUID playerUUID) {
        return investments.getOrDefault(playerUUID, 0L);
    }

    public List<Map.Entry<UUID, Long>> getTopInvestors(int limit) {
        List<Map.Entry<UUID, Long>> sorted = new ArrayList<>(investments.entrySet());

        sorted.sort(Map.Entry.<UUID, Long>comparingByValue(Comparator.reverseOrder()));

        if (limit > 0 && sorted.size() > limit) {
            sorted = sorted.subList(0, limit);
        }

        return sorted;
    }

    public int getPlayerPosition(UUID playerUUID) {
        long playerAmount = getInvestment(playerUUID);

        int position = 1;
        for (Map.Entry<UUID, Long> entry : investments.entrySet()) {
            if (entry.getValue() > playerAmount) {
                position++;
            }
        }

        return position;
    }

    public long getTotalInvestments() {
        return investments.values().stream().mapToLong(Long::longValue).sum();
    }

    public int getInvestorCount() {
        return investments.size();
    }

    public void resetData() {
        investments.clear();
        saveData();
    }

    public boolean hasInvested(UUID playerUUID) {
        return investments.containsKey(playerUUID) && investments.get(playerUUID) > 0;
    }
}
