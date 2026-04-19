package com.tuplugin.mcmmonahue.service.books;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.model.enums.BookRarity;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class BookService {

    private final JavaPlugin plugin;

    public BookService(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    // =========================
    // 📘 CREAR LIBRO
    // =========================
    public ItemStack createBook(AbilityType ability, BookRarity rarity) {

        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = book.getItemMeta();

        if (meta == null) return book;

        NamespacedKey abilityKey = new NamespacedKey(plugin, "ability");
        NamespacedKey rarityKey = new NamespacedKey(plugin, "book_rarity");
        NamespacedKey chanceKey = new NamespacedKey(plugin, "book_chance");

        int chance = calculateChance(rarity);

        // =========================
        // ✨ NAME
        // =========================
        meta.setDisplayName(
                rarity.getColor() + "Libro de " + ability.getDisplayName()
        );

        // =========================
        // 📜 LORE
        // =========================
        meta.setLore(List.of(
                "§7Habilidad: §e" + ability.getDisplayName(),
                "§7Rareza: §f" + rarity.name(),
                "§7Probabilidad: §a" + chance + "%",
                "",
                "§8Click derecho para usar"
        ));

        // =========================
        // 💾 DATA
        // =========================
        meta.getPersistentDataContainer().set(
                abilityKey,
                PersistentDataType.STRING,
                ability.name()
        );

        meta.getPersistentDataContainer().set(
                rarityKey,
                PersistentDataType.STRING,
                rarity.name()
        );

        meta.getPersistentDataContainer().set(
                chanceKey,
                PersistentDataType.INTEGER,
                chance
        );

        book.setItemMeta(meta);
        return book;
    }
    public int getChance(ItemStack book) {

        if (book == null || !book.hasItemMeta()) return 0;

        ItemMeta meta = book.getItemMeta();

        NamespacedKey chanceKey = new NamespacedKey(plugin, "book_chance");

        Integer chance = meta.getPersistentDataContainer()
                .get(chanceKey, PersistentDataType.INTEGER);

        return chance != null ? chance : 0;
    }
    // =========================
    // 🎲 CHANCE SYSTEM
    // =========================
    private int calculateChance(BookRarity rarity) {

        return switch (rarity) {

            case COMMON ->
                    ThreadLocalRandom.current().nextInt(40, 61);

            case RARE ->
                    ThreadLocalRandom.current().nextInt(25, 46);

            case EPIC ->
                    ThreadLocalRandom.current().nextInt(15, 31);

            case LEGENDARY ->
                    ThreadLocalRandom.current().nextInt(5, 16);
        };
    }
}