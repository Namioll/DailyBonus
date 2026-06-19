package me.namioll.dailyBonus.Listeners;

import me.namioll.dailyBonus.GUI.DailyGuiHolder;
import me.namioll.dailyBonus.Managers.CooldownManager;
import me.namioll.dailyBonus.Managers.RewardManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public class MenuListener implements Listener {

    private final RewardManager rewardManager;
    private final CooldownManager cooldownManager;

    public MenuListener(RewardManager rewardManager, CooldownManager cooldownManager) {
        this.rewardManager = rewardManager;
        this.cooldownManager = cooldownManager;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getClickedInventory().getHolder() instanceof DailyGuiHolder)) return;
        e.setCancelled(true);

        if (e.getCurrentItem() == null || e.getCurrentItem().getType() != Material.DIAMOND) return;

        Player p = (Player) e.getWhoClicked();

        if (cooldownManager.isCooldown(p.getUniqueId())) return;

        RewardManager.RewardEntry reward = rewardManager.getReward();
        ItemStack rewardStack = new ItemStack(reward.material(), reward.amount());

        p.getInventory().addItem(rewardStack);
        p.sendRichMessage("<green>Вы получили награду: <white>" + reward.amount() + "x " + reward.material());

        cooldownManager.setCooldown(p.getUniqueId());
        p.closeInventory();
    }
}
