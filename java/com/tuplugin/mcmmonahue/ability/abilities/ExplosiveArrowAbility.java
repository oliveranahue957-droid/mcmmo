package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ExplosiveArrowAbility implements Ability {

    public static final ExplosiveArrowAbility INSTANCE = new ExplosiveArrowAbility();

    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private static final long COOLDOWN_MS = 6000;

    private ExplosiveArrowAbility() {}

    @Override
    public void onHit(Player attacker, Player target, EntityDamageByEntityEvent event) {

        // =========================
        // 🎯 VALIDAR FLECHA
        // =========================
        if (!(event.getDamager() instanceof Arrow arrow)) return;
        if (!(arrow.getShooter() instanceof Player shooter)) return;

        if (!shooter.equals(attacker)) return;
        if (!(target instanceof LivingEntity)) return;

        LivingEntity entity = (LivingEntity) target;

        // =========================
        // ⏳ COOLDOWN
        // =========================
        UUID uuid = shooter.getUniqueId();
        long now = System.currentTimeMillis();

        Long last = cooldowns.get(uuid);
        if (last != null && now - last < COOLDOWN_MS) return;

        // =========================
        // 🎲 PROBABILIDAD
        // =========================
        if (Math.random() > 0.30) return;

        // =========================
        // 💥 POTENCIA BASE
        // =========================
        float power = 2.0f;

        if (entity.getFireTicks() > 0) {
            power += 0.5f;
        }

        if (!entity.getMetadata("bleeding").isEmpty()) {
            power += 0.3f;
        }

        // =========================
        // 💣 EXPLOSIÓN
        // =========================
        entity.getWorld().createExplosion(
                entity.getLocation(),
                power,
                false,
                false
        );

        cooldowns.put(uuid, now);
    }
}