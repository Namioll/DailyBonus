package me.namioll.dailyBonus;

import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import me.namioll.dailyBonus.Commands.DailyCMD;
import me.namioll.dailyBonus.Listeners.MenuListener;
import me.namioll.dailyBonus.Managers.CooldownManager;
import me.namioll.dailyBonus.Managers.RewardManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class DailyBonus extends JavaPlugin {

    private CooldownManager cooldownManager;
    private RewardManager rewardManager;
    private static DailyBonus instance;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        reloadConfig();

        instance = this;
        cooldownManager = new CooldownManager(this);
        rewardManager = new RewardManager(this);

        DailyCMD dailyCmd = new DailyCMD(cooldownManager, rewardManager, this);

        getServer().getPluginManager().registerEvents(new MenuListener(rewardManager, cooldownManager), this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            Commands commands = event.registrar();
            commands.register(
                    dailyCmd.build().build(),
                    "Ежедневный бонус"
            );
        });
    }

    @Override
    public void onDisable() {
        cooldownManager.save();
    }

    public static DailyBonus getInstance() {
        return instance;
    }
}
