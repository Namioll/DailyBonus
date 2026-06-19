package me.namioll.dailyBonus.Managers;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownManager {
    private final JavaPlugin plugin;
    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private File dataFile;
    private FileConfiguration dataConfig;

    public CooldownManager(JavaPlugin plugin) {
        this.plugin = plugin;
        setupFile();
        load();
    }

    private void setupFile() {
        dataFile = new File(plugin.getDataFolder(), "data.yml");
        if (!dataFile.exists()) {
            try {
                dataFile.getParentFile().mkdirs();
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Не удалось создать data.yml: " + e.getMessage());
            }
        }

        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    private void load() {
        long now = System.currentTimeMillis();

        if (dataConfig.contains("players")) {
            for (String uuidString : dataConfig.getConfigurationSection("players").getKeys(false)) {
                long cooldownEnd = dataConfig.getLong("players." + uuidString);

                if (cooldownEnd > now) {
                    cooldowns.put(UUID.fromString(uuidString), cooldownEnd);
                }
            }
        }
    }

    public void save() {
        long now = System.currentTimeMillis();
        dataConfig.set("players", null);

        for (Map.Entry<UUID, Long> entry : cooldowns.entrySet()) {
            UUID uuid = entry.getKey();
            long cooldownEnd = entry.getValue();

            if (cooldownEnd > now) {
                dataConfig.set("players." + uuid.toString(), cooldownEnd);
            }
        }

        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Не удалось сохранить data.yml: " + e.getMessage());
        }
    }

    public boolean isCooldown(UUID uuid) {
        return (cooldowns.containsKey(uuid) && cooldowns.get(uuid) > System.currentTimeMillis());
    }

    public long getCooldown(UUID uuid) {
        if (!cooldowns.containsKey(uuid)) return -1;
        return cooldowns.get(uuid)-System.currentTimeMillis();
    }

    public void setCooldown(UUID uuid) {
        cooldowns.put(uuid, System.currentTimeMillis() + 24 * 60 * 60 * 1000);
    }

    public void resetCooldown(UUID uuid) {
        cooldowns.remove(uuid);
    }

    public static String formatTime(long millis) {
        long totalSeconds = millis / 1000;                // переводим в секунды
        long hours = totalSeconds / 3600;                 // сколько целых часов
        long minutes = (totalSeconds % 3600) / 60;        // остаток после часов, переведённый в минуты
        long seconds = totalSeconds % 60;                 // что осталось после минут
        String timeLeft = String.format("%02d:%02d:%02d", hours, minutes, seconds);

        return timeLeft;
    }
}
