package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.HashMap;
import java.util.UUID;

public class ExecutionAbility implements Ability {

    public static final ExecutionAbility INSTANCE = new ExecutionAbility();

    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 12000;

    @Override
    public void onHit(Player player, Player target, EntityDamageByEntityEvent event) {

        if (target == null) return;

        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();

        Long lastUse = cooldowns.get(uuid);
        if (lastUse != null && now - lastUse < COOLDOWN_MS) return;

        if (Math.random() > 0.20) return;

        // =========================
        // 💀 EXECUTION THRESHOLD
        // =========================
        double threshold = target.getMaxHealth() * 0.30;

        if (target.hasMetadata("burning")) {
            threshold += target.getMaxHealth() * 0.05;
        }

        if (target.hasMetadata("bleeding")) {
            threshold += target.getMaxHealth() * 0.05;
        }

        if (target.hasMetadata("frozen")) {
            threshold += target.getMaxHealth() * 0.07;
        }

        // =========================
        // ❌ NO EXECUTE
        // =========================
        if (target.getHealth() > threshold) return;

        // =========================
        // 💀 EXECUTION DAMAGE
        // =========================
        double overkill = threshold - target.getHealth();

        double finalDamage = target.getHealth();

        if (player.getHealth() < player.getMaxHealth() * 0.5) {
            finalDamage *= 1.1;
        }

        event.setDamage(finalDamage + overkill);

        player.sendMessage("§a✔ Ejecución activada");
        target.sendMessage("§c☠ Ejecutado por §e" + player.getName());

        cooldowns.put(uuid, now);
    }
}