package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.HashMap;
import java.util.UUID;

public class CriticalStrikeAbility implements Ability {

    public static final CriticalStrikeAbility INSTANCE = new CriticalStrikeAbility();

    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 6000;

    @Override
    public void onHit(Player attacker, Player target, EntityDamageByEntityEvent event) {

        UUID uuid = attacker.getUniqueId();
        long now = System.currentTimeMillis();

        Long lastUse = cooldowns.get(uuid);
        if (lastUse != null && now - lastUse < COOLDOWN_MS) return;

        // =========================
        // 🎲 BASE CRIT CHANCE
        // =========================
        double chance = 0.25;

        if (target.hasMetadata("bleeding")) {
            chance += 0.10;
        }

        if (target.getFireTicks() > 0) {
            chance += 0.05;
        }

        if (target.hasMetadata("frozen")) {
            chance += 0.07;
        }

        if (Math.random() > chance) return;

        // =========================
        // 💥 CRIT DAMAGE
        // =========================
        double base = event.getDamage();

        double multiplier = 1.6;

        if (attacker.getHealth() < attacker.getMaxHealth() * 0.5) {
            multiplier += 0.2;
        }

        double finalDamage = Math.min(base * multiplier, base * 2.0);

        event.setDamage(finalDamage);

        cooldowns.put(uuid, now);
    }
}