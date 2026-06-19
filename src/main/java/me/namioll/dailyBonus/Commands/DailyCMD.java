package me.namioll.dailyBonus.Commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import me.namioll.dailyBonus.Managers.CooldownManager;
import me.namioll.dailyBonus.GUI.DailyGuiHolder;
import me.namioll.dailyBonus.GUI.GuiUtils;
import me.namioll.dailyBonus.Managers.RewardManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.UUID;

public class DailyCMD {

    private final CooldownManager cooldownManager;
    private final RewardManager rewardManager;
    private final JavaPlugin plugin;

    public DailyCMD(CooldownManager cooldownManager, RewardManager rewardManager, JavaPlugin plugin) {
        this.plugin = plugin;
        this.rewardManager = rewardManager;
        this.cooldownManager = cooldownManager;
    }

    public LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("daily")
                .executes(ctx -> {
                    CommandSender sender = ctx.getSource().getSender();
                    if (!(sender instanceof Player p)) return 0;

                    UUID uuid = p.getUniqueId();

                    Inventory inv = GuiUtils.createGuiInventory(p, cooldownManager);
                    p.openInventory(inv);

                    if (cooldownManager.isCooldown(uuid)) {
                        startCountdownTask(p, inv);
                    }

                    return Command.SINGLE_SUCCESS;
                })

                .then(Commands.literal("reload")
                        .requires(src -> src.getSender().hasPermission("daily.admin"))
                        .executes(ctx -> {
                            plugin.reloadConfig();
                            rewardManager.load();
                            ctx.getSource().getSender().sendRichMessage("<yellow>Конфиг перезагружен!");
                            return Command.SINGLE_SUCCESS;
                        })
                )

                .then(Commands.literal("reset")
                        .requires(src -> src.getSender().hasPermission("daily.admin"))
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .executes(ctx -> {
                                    var resolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);

                                    Player target = resolver.resolve(ctx.getSource()).getFirst();
                                    cooldownManager.resetCooldown(target.getUniqueId());

                                    ctx.getSource().getSender().sendRichMessage("<green>Кулдаун сброшен для " + target.getName());
                                    return Command.SINGLE_SUCCESS;
                                })
                        )
                );
    }

    private void startCountdownTask(Player p, Inventory inv) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!(p.getOpenInventory().getTopInventory().getHolder() instanceof DailyGuiHolder)) {
                    this.cancel();
                    return;
                }

                if (!cooldownManager.isCooldown(p.getUniqueId())) {
                    GuiUtils.updateDiamondItem(inv);
                    this.cancel();
                    return;
                }

                GuiUtils.updateCountdownItem(inv, p, cooldownManager);
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }
}
