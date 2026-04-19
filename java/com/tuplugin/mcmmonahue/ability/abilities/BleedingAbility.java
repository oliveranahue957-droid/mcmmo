package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.UUID;

public class BleedingAbility implements Ability {

    // ✅ INSTANCIA ÚNICA
    public static final BleedingAbility INSTANCE = new BleedingAbility();

    // ⚠️ plugin inyectado desde main
    public static JavaPlugin plugin;

    // =========================
    // ⏱️ COOLDOWN SYSTEM
    // =========================
    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 8000;

    @Override
    public void onHit(Player player, Player target, EntityDamageByEntityEvent event) {

        if (target == null) return;

        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();

        Long lastUse = cooldowns.get(uuid);
        if (lastUse != null && now - lastUse < COOLDOWN_MS) return;

        // =========================
        // 🎲 PROBABILIDAD (25%)
        // =========================
        if (Math.random() > 0.25) return;

        // =========================
        // 🩸 BLEED EFFECT
        // =========================
        new BukkitRunnable() {

            int ticks = 5;

            @Override
            public void run() {

                if (target.isDead() || !target.isOnline()) {
                    cancel();
                    return;
                }

                target.damage(1.0);
                ticks--;

                if (ticks <= 0) {
                    cancel();
                }
            }

        }.runTaskTimer(plugin, 20L, 20L);

        cooldowns.put(uuid, now);
    }
}