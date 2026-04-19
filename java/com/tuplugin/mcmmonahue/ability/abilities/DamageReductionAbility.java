package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.HashMap;
import java.util.UUID;

public class DamageReductionAbility implements Ability {

    public static final DamageReductionAbility INSTANCE = new DamageReductionAbility();

    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 5000;

    @Override
    public void onHit(Player attacker, Player target, EntityDamageByEntityEvent event) {

        UUID uuid = target.getUniqueId(); // defensa = target
        long now = System.currentTimeMillis();

        Long lastUse = cooldowns.get(uuid);
        if (lastUse != null && now - lastUse < COOLDOWN_MS) return;

        if (Math.random() > 0.35) return;

        // =========================
        // 🛡 DAMAGE REDUCTION
        // =========================
        double reduced = event.getDamage() * 0.75;

        event.setDamage(Math.max(0.5, reduced));

        cooldowns.put(uuid, now);
    }
}