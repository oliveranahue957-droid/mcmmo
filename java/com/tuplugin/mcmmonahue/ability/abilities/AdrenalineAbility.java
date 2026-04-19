package com.tuplugin.mcmmonahue.ability.abilities;

import com.tuplugin.mcmmonahue.ability.Ability;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.UUID;

public class AdrenalineAbility implements Ability {

    // ✅ INSTANCIA ÚNICA
    public static final AdrenalineAbility INSTANCE = new AdrenalineAbility();

    // =========================
    // ⏱️ COOLDOWN SYSTEM
    // =========================
    private final HashMap<UUID, Long> cooldowns = new HashMap<>();
    private final long COOLDOWN_MS = 10000; // 10s

    @Override
    public void onHit(Player player, Player target, EntityDamageByEntityEvent event) {

        if (player == null) return;

        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();

        // =========================
        // ⏱️ COOLDOWN CHECK
        // =========================
        Long lastUse = cooldowns.get(uuid);
        if (lastUse != null && now - lastUse < COOLDOWN_MS) return;

        // =========================
        // 🎲 PROBABILIDAD (30%)
        // =========================
        if (Math.random() > 0.30) return;

        // =========================
        // 🔥 ADRENALINE EFFECTS
        // =========================
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.INCREASE_DAMAGE,
                80,
                1,
                false,
                false
        ));

        player.addPotionEffect(new PotionEffect(
                PotionEffectType.SPEED,
                60,
                1,
                false,
                false
        ));

        // =========================
        // ⏱️ SET COOLDOWN
        // =========================
        cooldowns.put(uuid, now);
    }
}