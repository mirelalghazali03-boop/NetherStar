package com.example.netherstar;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NetherStarListener implements Listener {

    private final NetherStarPlugin plugin;
    private final Map<UUID, Long> lastUse = new HashMap<>();

    public NetherStarListener(NetherStarPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return; // cegah trigger ganda dari off-hand

        Action action = e.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = e.getItem();
        if (item == null || item.getType() != Material.NETHER_STAR) return;

        Player user = e.getPlayer();
        if (!user.hasPermission("nethervanish.use")) return;

        // cooldown
        long now = System.currentTimeMillis();
        long cooldownMs = plugin.getConfig().getLong("cooldown-seconds", 30) * 1000L;
        Long last = lastUse.get(user.getUniqueId());
        if (last != null && now - last < cooldownMs) {
            long left = (cooldownMs - (now - last) + 999) / 1000;
            user.sendMessage(Msg.of("&cTunggu &e" + left + " detik &csebelum pakai Nether Star lagi."));
            return;
        }
        lastUse.put(user.getUniqueId(), now);

        // vanish toggle
        boolean vanished = plugin.getVanishManager().toggle(user);
        user.sendMessage(Msg.of(vanished
                ? "&7Kamu sekarang &avanish&7."
                : "&7Kamu sekarang &cterlihat &7lagi."));

        blackout();
    }

    /** Beri darkness + bunyi heartbeat ke semua pemain selama beberapa detik. */
    private void blackout() {
        int seconds = plugin.getConfig().getInt("duration-seconds", 15);
        int totalTicks = seconds * 20;

        PotionEffect darkness = new PotionEffect(PotionEffectType.DARKNESS, totalTicks, 0, false, false, true);
        for (Player p : plugin.getServer().getOnlinePlayers()) {
            p.addPotionEffect(darkness);
        }

        new BukkitRunnable() {
            int ticksLeft = totalTicks;

            @Override
            public void run() {
                if (ticksLeft <= 0) {
                    cancel();
                    return;
                }
                if (ticksLeft % 20 == 0) {
                    for (Player p : plugin.getServer().getOnlinePlayers()) {
                        p.playSound(p.getLocation(), Sound.ENTITY_WARDEN_HEARTBEAT, 1.0f, 1.0f);
                    }
                }
                ticksLeft--;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
}
