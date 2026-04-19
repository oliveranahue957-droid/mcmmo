package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.UUID;

public class ReflectDamageAbility implements Ability {

    private final JavaPlugin plugin;

    public ReflectDamageAbility(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 3000;

    @Override
    public void onHit(Player attacker, Player target, EntityDamageByEntityEvent event) {

        UUID uuid = attacker.getUniqueId();
        long now = System.currentTimeMillis();

        Long lastUse = cooldowns.get(uuid);
        if (lastUse != null && now - lastUse < COOLDOWN_MS) return;

        if (Math.random() > 0.30) return;

        // =========================
        // 🔁 REFLECT DAMAGE
        // =========================
        double reflected = event.getDamage() * 0.25;

        if (target.hasMetadata("frozen")) {
            reflected *= 1.2;
        }

        if (target.getFireTicks() > 0) {
            reflected *= 0.9;
        }

        // =========================
        // 🧱 ANTI LOOP
        // =========================
        if (attacker.hasMetadata("reflect_lock")) return;

        attacker.setMetadata(
                "reflect_lock",
                new FixedMetadataValue(plugin, true)
        );

        attacker.damage(reflected, target);

        new BukkitRunnable() {
            @Override
            public void run() {
                attacker.removeMetadata("reflect_lock", plugin);
            }
        }.runTaskLater(plugin, 2L);

        cooldowns.put(uuid, now);
    }
}