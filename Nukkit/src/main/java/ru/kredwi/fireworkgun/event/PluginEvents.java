package ru.kredwi.fireworkgun.event;

import cn.nukkit.Player;
import cn.nukkit.entity.Entity;
import cn.nukkit.entity.item.EntityFirework;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerInteractEvent;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemFirework;
import cn.nukkit.level.Location;
import cn.nukkit.math.Vector3;
import ru.kredwi.fireworkgun.FirewallGun;
import ru.kredwi.fireworkgun.GunCooldown;
import ru.kredwi.fireworkgun.api.Plugin;

public record PluginEvents(Plugin plugin) implements Listener {

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() != PlayerInteractEvent.Action.RIGHT_CLICK_AIR)
            return;

        Item item = e.getItem();
        if (item == null)
            return;

        if (!item.hasCompoundTag() || !item.getNamedTag().getBoolean(FirewallGun.gunTag))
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
        if (item instanceof ItemFirework fireworkItem) {

            Location eyeLoc = player.getLocation().add(0, player.getEyeHeight(), 0);
            Vector3 direction = eyeLoc.getDirectionVector().normalize();

            Entity entity = EntityFirework.createEntity(EntityFirework.NETWORK_ID, eyeLoc);
            if (entity instanceof EntityFirework entityFirework) {
                entityFirework.setFirework(e.getItem());

                double speed = Math.max(
                        plugin.getPluginConfig().getMinLaunchSpeed(),
                        plugin.getPluginConfig().getSpeedPerLightLevel() * fireworkItem.getFlight());
                entityFirework.setMotion(direction.multiply(speed));

                player.getLevel().addEntity(entity);

                int amount = item.getCount();
                if (amount == 1)
                    player.getInventory().setItemInHand(Item.get(Item.AIR));
                else {
                    item.setCount(amount - 1);
                    player.getInventory().setItemInHand(item);
                }
            }
        }

    }

}
