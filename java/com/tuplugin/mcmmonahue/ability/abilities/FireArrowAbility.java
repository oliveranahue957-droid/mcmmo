package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.UUID;

public class FireArrowAbility implements Ability {

    public static FireArrowAbility INSTANCE;

    private final JavaPlugin plugin;

    public FireArrowAbility(JavaPlugin plugin) {
        this.plugin = plugin;
        INSTANCE = this;
    }

    // =========================
    // ⏱️ COOLDOWN
    // =========================
    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 4000;

    @Override
    public void onHit(Player player, Player target, EntityDamageByEntityEvent event) {

        // =========================
        // 🎯 SOLO FLECHAS
        // =========================
        if (!(event.getDamager() instanceof Arrow arrow)) return;

        if (!(arrow.getShooter() instanceof Player shooter)) return;

        UUID uuid = shooter.getUniqueId();
        long now = System.currentTimeMillis();

        Long lastUse = cooldowns.get(uuid);
        if (lastUse != null && (now - lastUse) < COOLDOWN_MS) return;

        if (Math.random() > 0.40) return;

        // =========================
        // 🔥 FIRE EFFECT
        // =========================
        target.setFireTicks(60);

        target.setMetadata(
                "burning",
                new FixedMetadataValue(plugin, true)
        );

        cooldowns.put(uuid, now);
    }
}