package me.namioll.dailyBonus.GUI;

import me.namioll.dailyBonus.Managers.CooldownManager;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class GuiUtils {

    private static MiniMessage mm = MiniMessage.miniMessage();

    public static Inventory createGuiInventory(Player p, CooldownManager cooldownManager) {
        Inventory inv = Bukkit.createInventory(new DailyGuiHolder(), InventoryType.DISPENSER, mm.deserialize(
                "<bold><gradient:#F09819:#EDDE5D>Забрать бонус</gradient></bold>"
        ));

        if (!cooldownManager.isCooldown(p.getUniqueId())) {
            updateDiamondItem(inv);
        } else {
            updateCountdownItem(inv, p, cooldownManager);
        }


        return inv;
    }

    public static void updateCountdownItem(Inventory inv, Player p, CooldownManager cooldownManager) {
        long remainingMillis = cooldownManager.getCooldown(p.getUniqueId());
        String timeLeft = cooldownManager.formatTime(remainingMillis);

        ItemStack stack = new ItemStack(Material.BARRIER);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(mm.deserialize("<!italic><red><bold>Доступ запрещён</bold></red>"));
        meta.lore(List.of(
                mm.deserialize(""),
                mm.deserialize("<!italic><gray>Вы сможете получить бонус через <red>" + timeLeft + "</red></gray>")
        ));
        stack.setItemMeta(meta);

        inv.setItem(4, stack);
    }

    public static void updateDiamondItem(Inventory inv) {
        ItemStack stack = new ItemStack(Material.DIAMOND);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(mm.deserialize("<!italic><gradient:#9823F0:#ED3162><bold>Получить</bold></gradient>"));
        meta.lore(List.of(
                mm.deserialize(""),
                mm.deserialize("<!italic><gray>Нажми, чтобы забрать случайный бонус</gray>")
        ));
        stack.setItemMeta(meta);
        inv.setItem(4, stack);
    }
}
