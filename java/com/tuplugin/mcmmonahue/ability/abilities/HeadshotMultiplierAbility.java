package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.HashMap;
import java.util.UUID;

public class HeadshotMultiplierAbility implements Ability {

    // ✅ INSTANCIA ÚNICA
    public static final HeadshotMultiplierAbility INSTANCE = new HeadshotMultiplierAbility();

    // =========================
    // ⏱️ COOLDOWN SYSTEM
    // =========================
    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 3000; // 3s

    @Override
    public void onHit(Player player, Player target, EntityDamageByEntityEvent event) {

        if (target == null) return;

        if (!(event.getDamager() instanceof Arrow arrow)) return;
        if (!(arrow.getShooter() instanceof Player shooter)) return;

        UUID uuid = shooter.getUniqueId();
        long now = System.currentTimeMillis();

        // =========================
        // ⏱️ COOLDOWN CHECK
        // =========================
        Long lastUse = cooldowns.get(uuid);
        if (lastUse != null && now - lastUse < COOLDOWN_MS) return;

        // =========================
        // 🎯 HEADSHOT DETECTION
        // =========================
        double eyeY = target.getEyeLocation().getY();
        double arrowY = arrow.getLocation().getY();

        boolean isHeadshot = arrowY >= eyeY - 0.2;

        if (!isHeadshot) return;

        // =========================
        // 🎲 PROBABILIDAD (50%)
        // =========================
        if (Math.random() > 0.50) return;

        // =========================
        // 💥 MULTIPLICADOR HEADSHOT
        // =========================
        double damage = event.getDamage();

        double multiplier = 2.0;

        if (damage > 8) {
            multiplier += 0.3;
        }

        event.setDamage(damage * multiplier);

        cooldowns.put(uuid, now);
    }
}