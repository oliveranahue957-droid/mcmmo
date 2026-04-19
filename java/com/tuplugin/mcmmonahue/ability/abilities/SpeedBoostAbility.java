package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.UUID;

public class SpeedBoostAbility implements Ability {

    // =========================
    // ✅ SINGLETON
    // =========================
    public static final SpeedBoostAbility INSTANCE = new SpeedBoostAbility();

    // =========================
    // ⏱️ COOLDOWN
    // =========================
    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 5000;

    @Override
    public void onHit(Player player, Player target, EntityDamageByEntityEvent event) {

        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();

        Long lastUse = cooldowns.get(uuid);
        if (lastUse != null && (now - lastUse) < COOLDOWN_MS) return;

        // =========================
        // 🎲 PROBABILIDAD
        // =========================
        if (Math.random() > 0.30) return;

        // =========================
        // ⚡ SPEED BOOST
        // =========================
        int duration = 100;

        if (player.getHealth() < player.getMaxHealth() * 0.5) {
            duration += 40;
        }

        if (target.hasPotionEffect(PotionEffectType.SLOW)) {
            duration += 20;
        }

        player.addPotionEffect(new PotionEffect(
                PotionEffectType.SPEED,
                duration,
                1,
                false,
                false
        ));

        cooldowns.put(uuid, now);
    }
}