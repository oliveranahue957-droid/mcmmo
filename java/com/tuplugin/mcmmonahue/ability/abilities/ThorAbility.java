package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.HashMap;
import java.util.UUID;

public class ThorAbility implements Ability {

    // ✅ INSTANCIA ÚNICA
    public static final ThorAbility INSTANCE = new ThorAbility();

    // =========================
    // ⏱️ COOLDOWN SYSTEM
    // =========================
    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 7000; // 7s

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

        Location loc = target.getLocation();

        // =========================
        // 🔨 THUNDER STRIKE
        // =========================
        target.getWorld().strikeLightningEffect(loc);

        // =========================
        // ⚡ EXTRA DAMAGE CALC
        // =========================
        double extraDamage = 0;

        if (target.getFireTicks() > 0) {
            extraDamage += 2.0;
        }

        if (target.hasMetadata("frozen")) {
            extraDamage += 1.5;
        }

        if (target.hasMetadata("bleeding")) {
            extraDamage += 1.0;
        }

        // =========================
        // ⚡ DAMAGE CONTROLLED
        // =========================
        target.damage(4.0 + extraDamage, player);

        // =========================
        // ⏱️ SET COOLDOWN
        // =========================
        cooldowns.put(uuid, now);
    }
}