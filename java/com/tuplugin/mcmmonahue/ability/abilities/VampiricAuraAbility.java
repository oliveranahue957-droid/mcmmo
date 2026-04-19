package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.HashMap;
import java.util.UUID;

public class VampiricAuraAbility implements Ability {

    public static final VampiricAuraAbility INSTANCE = new VampiricAuraAbility();

    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 3000;

    @Override
    public void onHit(Player player, Player target, EntityDamageByEntityEvent event) {

        if (!(event.getDamager() instanceof Player attacker)) return;

        UUID uuid = attacker.getUniqueId();
        long now = System.currentTimeMillis();

        Long lastUse = cooldowns.get(uuid);
        if (lastUse != null && now - lastUse < COOLDOWN_MS) return;

        if (Math.random() > 0.30) return;

        double heal = event.getFinalDamage() * 0.15;

        // 🔥 sinergia bleed
        if (target.hasMetadata("bleeding")) {
            heal *= 1.2;
        }

        // 🔥 fuego reduce sustain
        if (target.getFireTicks() > 0) {
            heal *= 0.9;
        }

        attacker.setHealth(Math.min(
                attacker.getMaxHealth(),
                attacker.getHealth() + heal
        ));

        cooldowns.put(uuid, now);
    }
}