package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.UUID;

public class IceArmorAbility implements Ability {

    // =========================
    // ⚠️ SINGLETON
    // =========================
    public static IceArmorAbility INSTANCE;

    private final JavaPlugin plugin;

    public IceArmorAbility(JavaPlugin plugin) {
        this.plugin = plugin;
        INSTANCE = this;
    }

    // =========================
    // ⏱️ COOLDOWN
    // =========================
    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 5000;

    @Override
    public void onHit(Player player, Player target, EntityDamageByEntityEvent event) {

        // =========================
        // 🧠 SOLO MELEE (ATTACKER = player)
        // =========================
        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();

        Long lastUse = cooldowns.get(uuid);
        if (lastUse != null && (now - lastUse) < COOLDOWN_MS) return;

        if (Math.random() > 0.30) return;

        // =========================
        // 🧊 ICE ARMOR EFFECT
        // =========================
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.SLOW,
                40,
                1,
                false,
                false
        ));

        player.setMetadata(
                "frozen",
                new FixedMetadataValue(plugin, true)
        );

        cooldowns.put(uuid, now);
    }
}