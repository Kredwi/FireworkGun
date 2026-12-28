package ru.kredwi.fireworkgun.commands;

import cn.nukkit.Player;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandExecutor;
import cn.nukkit.command.CommandSender;
import cn.nukkit.inventory.PlayerInventory;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemTypes;
import cn.nukkit.nbt.tag.CompoundTag;
import org.jspecify.annotations.NonNull;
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
    public boolean onCommand(@NonNull CommandSender commandSender, @NonNull Command command, @NonNull String s, @NonNull String[] strings) {
        if (isReloadCommand(strings, commandSender::sendMessage, commandSender::hasPermission))
            return true;

        if (!commandSender.hasPermission(Permissions.CREATE_PERMISSION)) {
            commandSender.sendMessage(plugin.getMessageManager().getTranslateMessage("permission-not"));
            return true;
        }

        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(plugin.getMessageManager().getTranslateMessage("command-only-for-player"));
            return true;
        }

        PlayerInventory inventory = player.getInventory();
        Item itemStack = inventory.getItemInHand();
        if (itemStack.getId() != ItemTypes.FIREWORKS.getLegacyId()) {
            commandSender.sendMessage(plugin.getMessageManager().getTranslateMessage("is-not-firewall"));
            return true;
        }

        Optional.ofNullable(plugin.getPluginConfig().getItemName())
                .ifPresent(itemStack::setCustomName);

        CompoundTag tag = itemStack.hasCompoundTag() ? itemStack.getNamedTag() : new CompoundTag();
        tag.putBoolean(FirewallGun.gunTag, true);

        itemStack.setNamedTag(tag);
        inventory.setItemInHand(itemStack);

        commandSender.sendMessage(plugin.getMessageManager().getTranslateMessage("firework-success-created"));
        return true;
    }
}
