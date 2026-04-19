package com.tuplugin.mcmmonahue.service.skills;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class AbilityManager {

    private static final int MAX_ABILITIES = 8;

    private final Map<String, Long> cooldowns = new ConcurrentHashMap<>();
    private final Map<UUID, ActiveAbility> activeAbilities = new ConcurrentHashMap<>();

    // =========================
    // ⚔️ APPLY CORE (SIN CHANCE AQUÍ)
    // =========================
    public boolean activate(Player player, AbilityType ability) {

        long now = System.currentTimeMillis();
        String key = player.getUniqueId() + ":" + ability.name();

        if (cooldowns.getOrDefault(key, 0L) > now) return false;

        int duration = 10;
        int cooldown = 60;

        activeAbilities.put(
                player.getUniqueId(),
                new ActiveAbility(ability, now + duration * 1000L)
        );

        cooldowns.put(key, now + cooldown * 1000L);

        applyEffect(player, ability, duration);

        return true;
    }

    // =========================
    // 🎲 CHANCE POR HABILIDAD
    // =========================
    private int getChance(AbilityType ability) {
        return switch (ability) {
            case CRITICAL_STRIKE -> 40;
            case REGENERATION -> 35;
            case SPEED_BOOST -> 30;
            case DAMAGE_REDUCTION -> 25;
            case ICE_ARMOR -> 20;
            case RAGE_MODE -> 15;
            case BOSS_MODE -> 10;
            case LIGHTNING_STORM -> 8;
            case EXPLOSIVE_STRIKE -> 12;
            default -> 25;
        };
    }

    // =========================
    // ⚔️ HIT HOOK (AQUÍ SE MANEJA TODO)
    // =========================
    public void handleHit(Player player, EntityDamageByEntityEvent event) {

        List<AbilityType> abilities =
                getAbilitiesFromItem(player.getInventory().getItemInMainHand());

        if (abilities == null || abilities.isEmpty()) return;

        int used = 0;

        for (AbilityType ability : abilities) {

            if (used >= MAX_ABILITIES) break;

            int chance = getChance(ability);
            int roll = ThreadLocalRandom.current().nextInt(100);

            if (roll >= chance) continue;

            if (activate(player, ability)) {
                used++;
            }
        }
    }

    // =========================
    // 🧠 EFFECTS
    // =========================
    private void applyEffect(Player player, AbilityType ability, int duration) {

        switch (ability) {

            case CRITICAL_STRIKE -> player.addPotionEffect(
                    new PotionEffect(PotionEffectType.INCREASE_DAMAGE, duration * 20, 1));

            case REGENERATION -> player.addPotionEffect(
                    new PotionEffect(PotionEffectType.REGENERATION, duration * 20, 1));

            case SPEED_BOOST -> player.addPotionEffect(
                    new PotionEffect(PotionEffectType.SPEED, duration * 20, 2));

            case DAMAGE_REDUCTION -> player.addPotionEffect(
                    new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, duration * 20, 1));

            case ICE_ARMOR -> player.addPotionEffect(
                    new PotionEffect(PotionEffectType.SLOW, duration * 20, 0));

            case RAGE_MODE -> player.addPotionEffect(
                    new PotionEffect(PotionEffectType.INCREASE_DAMAGE, duration * 20, 2));

            case BOSS_MODE -> {
                player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, duration * 20, 3));
                player.addPotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, duration * 20, 2));
            }

            case LIGHTNING_STORM ->
                    player.getWorld().strikeLightning(player.getLocation());

            case EXPLOSIVE_STRIKE ->
                    player.getWorld().createExplosion(player.getLocation(), 2F);

            default -> {}
        }
    }

    // =========================
    // 📦 PLACEHOLDER (YA LO TENÉS EN OTRO LADO)
    // =========================
    private List<AbilityType> getAbilitiesFromItem(org.bukkit.inventory.ItemStack item) {
        return new ArrayList<>(); // reemplazado por tu sistema real
    }

    // =========================
    // ⚡ DATA
    // =========================
    public record ActiveAbility(AbilityType ability, long expiresAt) {}
}