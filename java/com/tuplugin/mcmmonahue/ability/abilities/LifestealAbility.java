package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.HashMap;
import java.util.UUID;

public class LifestealAbility implements Ability {

    public static final LifestealAbility INSTANCE = new LifestealAbility();

    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 4000;

    @Override
    public void onHit(Player attacker, Player target, EntityDamageByEntityEvent event) {

        UUID uuid = attacker.getUniqueId();
        long now = System.currentTimeMillis();

        Long lastUse = cooldowns.get(uuid);
        if (lastUse != null && now - lastUse < COOLDOWN_MS) return;

        if (Math.random() > 0.30) return;

        // ❤️ base heal
        double heal = event.getFinalDamage() * 0.25;

        // 🔥 sinergia fuego (menos heal si está quemando)
        if (target.getFireTicks() > 0) {
            heal *= 0.8;
        }

        // 🩸 bleeding (más heal)
        if (target.hasMetadata("bleeding")) {
            heal *= 1.2;
        }

        // ❤️ aplicar heal
        double newHealth = Math.min(
                attacker.getMaxHealth(),
                attacker.getHealth() + heal
        );

        attacker.setHealth(newHealth);

        cooldowns.put(uuid, now);
    }
}