package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.HashMap;
import java.util.UUID;

public class PiercingArrowAbility implements Ability {

    public static final PiercingArrowAbility INSTANCE = new PiercingArrowAbility();

    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 3000;

    @Override
    public void onHit(Player player, Player target, EntityDamageByEntityEvent event) {

        if (!(event.getDamager() instanceof Arrow arrow)) return;
        if (!(arrow.getShooter() instanceof Player shooter)) return;

        UUID uuid = shooter.getUniqueId();
        long now = System.currentTimeMillis();

        Long lastUse = cooldowns.get(uuid);
        if (lastUse != null && now - lastUse < COOLDOWN_MS) return;

        if (Math.random() > 0.40) return;

        double base = event.getDamage();
        double damage = base * 1.2;

        if (player.getFireTicks() > 0) {
            damage *= 1.1;
        }

        if (player.hasMetadata("frozen")) {
            damage *= 1.15;
        }

        damage += 1.0;

        event.setDamage(damage);

        cooldowns.put(uuid, now);
    }
}