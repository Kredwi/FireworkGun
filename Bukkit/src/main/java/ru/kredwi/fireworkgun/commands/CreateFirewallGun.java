package ru.kredwi.fireworkgun.commands;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import ru.kredwi.fireworkgun.FirewallGun;
import ru.kredwi.fireworkgun.api.Permissions;
import ru.kredwi.fireworkgun.api.Plugin;
import ru.kredwi.fireworkgun.command.CommonCommand;

import java.util.Optional;

public class CreateFirewallGun extends CommonCommand
        implements CommandExecutor {

    public CreateFirewallGun(Plugin plugin) {
        super(plugin);
    }


    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (isReloadCommand(strings, commandSender::sendMessage, commandSender::hasPermission))
            return true;

        if (!commandSender.hasPermission(Permissions.CREATE_PERMISSION)) {
            commandSender.sendMessage(plugin.getMessageManager().getTranslateMessage("permission-not"));
            return true;
        }

        if (!(commandSender instanceof Player)) {
            commandSender.sendMessage(plugin.getMessageManager().getTranslateMessage("command-only-for-player"));
            return true;
        }

        Player player = (Player) commandSender;
        PlayerInventory inventory = player.getInventory();
        ItemStack itemStack = inventory.getItemInMainHand();
        if (!itemStack.getType().equals(Material.FIREWORK_ROCKET)) {
            commandSender.sendMessage(plugin.getMessageManager().getTranslateMessage("is-not-firewall"));
            return true;
        }

        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null)
            return true;

        Optional.ofNullable(plugin.getPluginConfig().getItemName())
                .ifPresent((itemName) -> itemMeta.displayName(Component.text(itemName)));

        PersistentDataContainer container = itemMeta.getPersistentDataContainer();
        container.set(FirewallGun.namespacedKey, PersistentDataType.STRING, "gun");
        itemStack.setItemMeta(itemMeta);

        commandSender.sendMessage(plugin.getMessageManager().getTranslateMessage("firework-success-created"));

        return true;
    }
}
