package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.UUID;

public class LightningStormAbility implements Ability {

    // =========================
    // ⚠️ SINGLETON
    // =========================
    public static LightningStormAbility INSTANCE;

    private final JavaPlugin plugin;

    public LightningStormAbility(JavaPlugin plugin) {
        this.plugin = plugin;
        INSTANCE = this;
    }

    // =========================
    // ⏱️ COOLDOWN
    // =========================
    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 8000;

    @Override
    public void onHit(Player player, Player target, EntityDamageByEntityEvent event) {

        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();

        Long lastUse = cooldowns.get(uuid);
        if (lastUse != null && (now - lastUse) < COOLDOWN_MS) return;

        if (Math.random() > 0.25) return;

        Location baseLoc = target.getLocation();

        // =========================
        // ⚡ LIGHTNING STORM
        // =========================
        new BukkitRunnable() {

            int strikes = 0;

            @Override
            public void run() {

                if (strikes >= 5 || target.isDead() || !target.isOnline()) {
                    cancel();
                    return;
                }

                Location randomLoc = baseLoc.clone().add(
                        (Math.random() - 0.5) * 4,
                        0,
                        (Math.random() - 0.5) * 4
                );

                target.getWorld().strikeLightningEffect(randomLoc);

                double damage = 2.0;

                if (target.getFireTicks() > 0) {
                    damage *= 1.15;
                }

                target.damage(damage, player);

                strikes++;
            }

        }.runTaskTimer(plugin, 0L, 10L);

        cooldowns.put(uuid, now);
    }
}