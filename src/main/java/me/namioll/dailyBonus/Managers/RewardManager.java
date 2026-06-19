package me.namioll.dailyBonus.Managers;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RewardManager {
    public record RewardEntry(Material material, int amount, int chance) {}

    private final JavaPlugin plugin;
    private List<RewardEntry> rewards;

    public RewardManager(JavaPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        rewards = new ArrayList<>();

        ConfigurationSection itemsSection = plugin.getConfig().getConfigurationSection("items");
        if (itemsSection == null) return;

        for (String materialName : itemsSection.getKeys(false)) {
            int amount = itemsSection.getInt(materialName + ".amount");
            int chance = itemsSection.getInt(materialName + ".chanse");
            Material material = Material.valueOf(materialName);

            rewards.add(new RewardEntry(material, amount, chance));
        }
    }

    public List<RewardEntry> getRewards() {
        return rewards;
    }

    public RewardEntry getReward() {
        int count = 0;
        Random random = new Random();

        for (RewardEntry entry : rewards) {
            count += entry.chance;
        }

        RewardEntry entry1 = new RewardEntry(Material.ENDER_PEARL, 4, 100);

        int rand = random.nextInt(count);
        for (RewardEntry entry : rewards) {
            rand -= entry.chance;
            if (rand < 0) {
                entry1 = entry;
                break;
            }
        }

        return entry1;
    }
}
