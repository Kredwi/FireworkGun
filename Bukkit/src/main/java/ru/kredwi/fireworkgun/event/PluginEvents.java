package ru.kredwi.fireworkgun.event;

import org.bukkit.Location;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;
import ru.kredwi.fireworkgun.FirewallGun;
import ru.kredwi.fireworkgun.GunCooldown;
import ru.kredwi.fireworkgun.api.Plugin;

public record PluginEvents(Plugin plugin) implements Listener {

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND)
            return;
        if (e.getAction() != Action.RIGHT_CLICK_AIR)
            return;

        ItemStack item = e.getItem();
        if (item == null)
            return;
        ItemMeta itemMeta = item.getItemMeta();
        if (itemMeta == null)
            return;

        PersistentDataContainer container = itemMeta.getPersistentDataContainer();
        if (!container.has(FirewallGun.namespacedKey, PersistentDataType.STRING))
            return;
        if (!"gun".equals(container.get(FirewallGun.namespacedKey, PersistentDataType.STRING)))
            return;

        e.setCancelled(true);
        Player player = e.getPlayer();

        GunCooldown gunCooldown = plugin.getGunCooldown();
        if (!gunCooldown.isExpired(player.getUniqueId())) {
            player.sendMessage(
                    String.format(plugin.getMessageManager().getTranslateMessage("cooldown-message"),
                            plugin.getGunCooldown().getRemainingTime(player.getUniqueId()))
            );
            return;
        }
        gunCooldown.updateCooldown(player.getUniqueId());

        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();

        if (itemMeta instanceof FireworkMeta fireworkMeta) {
            Firework firework = player.getWorld().spawn(eyeLoc, Firework.class);

            FireworkMeta entityFireworkMeta = firework.getFireworkMeta();
            entityFireworkMeta.addEffects(fireworkMeta.getEffects());
            entityFireworkMeta.setPower(fireworkMeta.getPower());
            firework.setFireworkMeta(entityFireworkMeta);

            double speed = Math.max(
                    plugin.getPluginConfig().getMinLaunchSpeed(),
                    plugin.getPluginConfig().getSpeedPerLightLevel() * fireworkMeta.getPower());
            firework.setVelocity(direction.multiply(speed));
            firework.setShotAtAngle(true);

            ItemStack itemStack = e.getItem();
            int amount = itemStack.getAmount();
            if (amount == 1)
                // empty item
                player.getInventory().setItemInMainHand(null);
            else itemStack.setAmount(amount - 1);
        }
    }

}
