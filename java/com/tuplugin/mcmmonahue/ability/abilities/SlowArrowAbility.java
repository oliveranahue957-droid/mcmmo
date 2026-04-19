package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.UUID;

public class SlowArrowAbility implements Ability {

    public static final SlowArrowAbility INSTANCE = new SlowArrowAbility();

    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 4000;

    @Override
    public void onHit(Player attacker, Player target, EntityDamageByEntityEvent event) {

        if (!(event.getDamager() instanceof Arrow arrow)) return;
        if (!(arrow.getShooter() instanceof Player shooter)) return;

        if (!shooter.equals(attacker)) return; // seguridad

        if (!(event.getEntity() instanceof LivingEntity living)) return;

        UUID uuid = shooter.getUniqueId();
        long now = System.currentTimeMillis();

        Long lastUse = cooldowns.get(uuid);
        if (lastUse != null && now - lastUse < COOLDOWN_MS) return;

        if (Math.random() > 0.35) return;

        int duration = 60;

        if (living.hasMetadata("frozen")) {
            duration += 30;
        }

        if (living.getFireTicks() > 0) {
            duration = Math.max(20, duration - 20);
        }

        living.addPotionEffect(new PotionEffect(
                PotionEffectType.SLOW,
                duration,
                1,
                false,
                false
        ));

        cooldowns.put(uuid, now);
    }
}