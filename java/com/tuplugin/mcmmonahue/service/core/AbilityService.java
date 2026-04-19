package com.tuplugin.mcmmonahue.service.core;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public final class AbilityService {

    private final JavaPlugin plugin;

    private final NamespacedKey abilitiesKey;
    private final NamespacedKey bookAbilityKey;

    private static final int MAX_ABILITIES = 8;

    public AbilityService(JavaPlugin plugin) {
        this.plugin = plugin;

        this.abilitiesKey = new NamespacedKey(plugin, "abilities");
        this.bookAbilityKey = new NamespacedKey(plugin, "ability");
    }

    // =========================
    // 🎲 CHANCE
    // =========================
    public boolean roll(double chance) {
        return ThreadLocalRandom.current().nextDouble(100) < chance;
    }

    // =========================
    // 📘 LEER HABILIDAD DEL LIBRO
    // =========================
    public AbilityType getAbility(ItemStack item) {

        if (item == null || !item.hasItemMeta()) return null;

        ItemMeta meta = item.getItemMeta();

        String value = meta.getPersistentDataContainer()
                .get(bookAbilityKey, PersistentDataType.STRING);

        if (value == null || value.isEmpty()) return null;

        return AbilityType.from(value).orElse(null);
    }

    // =========================
    // 📦 LEER HABILIDADES DEL ITEM
    // =========================
    public List<AbilityType> getItemAbilities(ItemStack item) {

        if (item == null || !item.hasItemMeta()) return List.of();

        ItemMeta meta = item.getItemMeta();

        String data = meta.getPersistentDataContainer()
                .get(abilitiesKey, PersistentDataType.STRING);

        if (data == null || data.isEmpty()) return List.of();

        List<AbilityType> result = new ArrayList<>();

        for (String raw : data.split(",")) {
            AbilityType.from(raw).ifPresent(result::add);
        }

        return result;
    }

    // =========================
    // ➕ AGREGAR HABILIDAD (SAFE + 8 LIMIT)
    // =========================
    public boolean addAbilityToItem(ItemStack item, AbilityType ability) {

        if (item == null || item.getType().isAir()) return false;
        if (!item.hasItemMeta()) return false;

        ItemMeta meta = item.getItemMeta();

        List<AbilityType> current = getItemAbilities(item);

        // ❌ DUPLICADO
        if (current.contains(ability)) return false;

        // ❌ LIMITE 8
        if (current.size() >= MAX_ABILITIES) return false;

        current.add(ability);

        String data = String.join(",",
                current.stream().map(Enum::name).toList()
        );

        meta.getPersistentDataContainer().set(
                abilitiesKey,
                PersistentDataType.STRING,
                data
        );

        item.setItemMeta(meta);
        return true;
    }

    // =========================
    // ⚔️ COMBAT EFFECTS
    // =========================
    public void executeCombatAbility(Player player,
                                     Player target,
                                     AbilityType type,
                                     EntityDamageByEntityEvent event) {

        switch (type) {

            case LIFESTEAL -> {
                double heal = event.getDamage() * 0.3;
                player.setHealth(Math.min(player.getMaxHealth(),
                        player.getHealth() + heal));
            }

            case THOR -> target.getWorld()
                    .strikeLightning(target.getLocation());

            case CRITICAL_STRIKE ->
                    event.setDamage(event.getDamage() * 1.5);

            default -> {}
        }
    }

    // =========================
    // 📦 UTIL SIMPLE
    // =========================
    public Optional<AbilityType> read(ItemStack item) {
        return Optional.ofNullable(getAbility(item));
    }
}