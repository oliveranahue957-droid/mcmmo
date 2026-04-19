package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.UUID;

public class IgnitionAbility implements Ability {

    // ⚠️ referencia global plugin (SET desde main class)
    public static JavaPlugin plugin;

    public static final IgnitionAbility INSTANCE = new IgnitionAbility();

    // =========================
    // ⏱️ COOLDOWN SYSTEM
    // =========================
    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 3000;

    @Override
    public void onHit(Player player, Player target, EntityDamageByEntityEvent event) {

        if (target == null) return;

        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();

        Long lastUse = cooldowns.get(uuid);
        if (lastUse != null && now - lastUse < COOLDOWN_MS) return;

        if (Math.random() > 0.35) return;

        // 🔥 IGNITE
        target.setFireTicks(100);

        target.setMetadata(
                "ignited",
                new FixedMetadataValue(plugin, true)
        );

        cooldowns.put(uuid, now);
    }
}