package com.tuplugin.mcmmonahue.util.item;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.model.enums.BookRarity;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class BookUtil {

    private BookUtil() {}

    // =========================
    // 📘 CREAR LIBRO
    // =========================
    public static ItemStack create(JavaPlugin plugin,
                                   AbilityType ability,
                                   BookRarity rarity) {

        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = book.getItemMeta();

        if (meta == null) return book;

        int chance = ThreadLocalRandom.current().nextInt(
                rarity.getMinChance(),
                rarity.getMaxChance()
        );

        NamespacedKey abilityKey = new NamespacedKey(plugin, "ability");
        NamespacedKey chanceKey = new NamespacedKey(plugin, "book_chance");
        NamespacedKey rarityKey = new NamespacedKey(plugin, "book_rarity");

        // =========================
        // 💾 PDC
        // =========================
        meta.getPersistentDataContainer().set(
                abilityKey,
                PersistentDataType.STRING,
                ability.name()
        );

        meta.getPersistentDataContainer().set(
                chanceKey,
                PersistentDataType.INTEGER,
                chance
        );

        meta.getPersistentDataContainer().set(
                rarityKey,
                PersistentDataType.STRING,
                rarity.name()
        );

        // =========================
        // ✨ VISUAL
        // =========================
        meta.setDisplayName(
                rarity.getColor() + rarity.name() +
                        " Libro de " + ability.getDisplayName() +
                        " §7(" + chance + "%)"
        );

        meta.setLore(List.of(
                "§7Habilidad: §e" + ability.getDisplayName(),
                "§7Rareza: " + rarity.getColor() + rarity.name(),
                "§7Éxito: §a" + chance + "%",
                "",
                "§eUsa en el item"
        ));

        meta.addEnchant(Enchantment.LUCK, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        book.setItemMeta(meta);
        return book;
    }

    // =========================
    // 📖 LEER HABILIDAD
    // =========================
    public static AbilityType getAbility(JavaPlugin plugin, ItemStack book) {

        if (book == null || book.getItemMeta() == null) return null;

        ItemMeta meta = book.getItemMeta();

        NamespacedKey key = new NamespacedKey(plugin, "ability");

        String raw = meta.getPersistentDataContainer()
                .get(key, PersistentDataType.STRING);

        if (raw == null) return null;

        try {
            return AbilityType.valueOf(raw);
        } catch (Exception e) {
            return null;
        }
    }

    // =========================
    // 📊 LEER CHANCE
    // =========================
    public static int getChance(JavaPlugin plugin, ItemStack book) {

        if (book == null || book.getItemMeta() == null) return 0;

        ItemMeta meta = book.getItemMeta();

        NamespacedKey key = new NamespacedKey(plugin, "book_chance");

        Integer value = meta.getPersistentDataContainer()
                .get(key, PersistentDataType.INTEGER);

        return value != null ? value : 0;
    }

    // =========================
    // 📊 LEER RAREZA
    // =========================
    public static BookRarity getRarity(JavaPlugin plugin, ItemStack book) {

        if (book == null || book.getItemMeta() == null) return null;

        ItemMeta meta = book.getItemMeta();

        NamespacedKey key = new NamespacedKey(plugin, "book_rarity");

        String raw = meta.getPersistentDataContainer()
                .get(key, PersistentDataType.STRING);

        if (raw == null) return null;

        try {
            return BookRarity.valueOf(raw);
        } catch (Exception e) {
            return null;
        }
    }
}