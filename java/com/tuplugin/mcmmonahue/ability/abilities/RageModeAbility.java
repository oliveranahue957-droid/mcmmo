package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.UUID;

public class RageModeAbility implements Ability {

    public static final RageModeAbility INSTANCE = new RageModeAbility();

    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 8000;

    @Override
    public void onHit(Player attacker, Player target, EntityDamageByEntityEvent event) {

        UUID uuid = attacker.getUniqueId();
        long now = System.currentTimeMillis();

        Long lastUse = cooldowns.get(uuid);
        if (lastUse != null && now - lastUse < COOLDOWN_MS) return;

        if (Math.random() > 0.25) return;

        // =========================
        // 🔥 RAGE SCALE DAMAGE
        // =========================
        double base = event.getDamage();

        double hpPercent = attacker.getHealth() / attacker.getMaxHealth();

        double multiplier = 1.2;

        if (hpPercent < 0.3) {
            multiplier += 1.0;
        } else if (hpPercent < 0.5) {
            multiplier += 0.6;
        }

        event.setDamage(base * multiplier);

        // =========================
        // ⚡ BUFFS
        // =========================
        int speedAmp = hpPercent < 0.5 ? 2 : 1;

        attacker.addPotionEffect(new PotionEffect(
                PotionEffectType.SPEED,
                60,
                speedAmp,
                false,
                false
        ));

        attacker.addPotionEffect(new PotionEffect(
                PotionEffectType.INCREASE_DAMAGE,
                40,
                1,
                false,
                false
        ));

        cooldowns.put(uuid, now);
    }
}