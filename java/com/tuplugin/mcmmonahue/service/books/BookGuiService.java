package com.tuplugin.mcmmonahue.service.books;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.model.enums.BookRarity;
import com.tuplugin.mcmmonahue.model.enums.SkillCategory;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import net.kyori.adventure.text.Component;

import java.util.List;

public class BookGuiService {

    private final JavaPlugin plugin;
    private final BookService bookService;

    public BookGuiService(JavaPlugin plugin, BookService bookService) {
        this.plugin = plugin;
        this.bookService = bookService;
    }

    // =========================
    // 🧠 GUARDAR ID DE GUI
    // =========================
    private void markGui(Inventory inv, String id) {

        ItemStack marker = new ItemStack(Material.BARRIER);
        ItemMeta meta = marker.getItemMeta();

        meta.getPersistentDataContainer().set(
                new NamespacedKey(plugin, "gui_id"),
                PersistentDataType.STRING,
                id
        );

        marker.setItemMeta(meta);
        inv.setItem(0, marker);
    }

    private String getGuiId(InventoryView view) {

        if (view == null) return "";

        ItemStack item = view.getTopInventory().getItem(0);
        if (item == null || !item.hasItemMeta()) return "";

        return item.getItemMeta()
                .getPersistentDataContainer()
                .getOrDefault(
                        new NamespacedKey(plugin, "gui_id"),
                        PersistentDataType.STRING,
                        ""
                );
    }

    // =========================
    // 🧠 CATEGORÍAS
    // =========================
    public Inventory openCategories(Player player) {

        Inventory inv = Bukkit.createInventory(null, 27, Component.text("Categorías"));

        markGui(inv, "categories");

        inv.setItem(11, itemCategory(Material.IRON_SWORD, "MELEE", SkillCategory.MELEE));
        inv.setItem(12, itemCategory(Material.BOW, "RANGED", SkillCategory.RANGED));
        inv.setItem(13, itemCategory(Material.SHIELD, "DEFENSIVE", SkillCategory.DEFENSIVE));
        inv.setItem(14, itemCategory(Material.ENDER_PEARL, "UTILITY", SkillCategory.UTILITY));
        inv.setItem(15, itemCategory(Material.NETHER_STAR, "LEGENDARY", SkillCategory.LEGENDARY));

        player.openInventory(inv);
        return inv;
    }

    private ItemStack itemCategory(Material mat, String name, SkillCategory category) {

        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text("§c" + name));

        meta.lore(List.of(
                Component.text("§7Click para ver habilidades"),
                Component.text("§8Categoría: " + category.name())
        ));

        item.setItemMeta(meta);
        return item;
    }

    // =========================
    // 🧠 SKILLS POR CATEGORÍA
    // =========================
    public Inventory openSkillsByCategory(Player player, SkillCategory category) {

        Inventory inv = Bukkit.createInventory(null, 54,
                Component.text("Habilidades " + category.name()));

        markGui(inv, "skills");

        int slot = 0;

        for (AbilityType type : AbilityType.values()) {

            if (type.getCategory() != category) continue;

            ItemStack item = new ItemStack(Material.PAPER);
            ItemMeta meta = item.getItemMeta();

            meta.displayName(Component.text(type.getDisplayName()));

            meta.lore(List.of(
                    Component.text("§7Categoría: §f" + category.name()),
                    Component.text("§7Habilidad: §e" + type.name()),
                    Component.text("§aClick para seleccionar")
            ));

            item.setItemMeta(meta);
            inv.setItem(slot++, item);
        }

        player.openInventory(inv);
        return inv;
    }

    // =========================
    // 🎲 RAREZA GUI
    // =========================
    public Inventory openRarezaGUI(Player player, AbilityType ability) {

        Inventory inv = Bukkit.createInventory(null, 27,
                Component.text("Elige Rareza"));

        markGui(inv, "rarity");

        inv.setItem(11, itemRarity(Material.WHITE_WOOL, BookRarity.COMMON, ability));
        inv.setItem(12, itemRarity(Material.GREEN_WOOL, BookRarity.RARE, ability));
        inv.setItem(13, itemRarity(Material.PURPLE_WOOL, BookRarity.EPIC, ability));
        inv.setItem(14, itemRarity(Material.GOLD_BLOCK, BookRarity.LEGENDARY, ability));

        player.openInventory(inv);
        return inv;
    }

    private ItemStack itemRarity(Material mat, BookRarity rarity, AbilityType ability) {

        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text(rarity.getDisplay()));

        meta.lore(List.of(
                Component.text("§7Habilidad: §e" + ability.getDisplayName()),
                Component.text("§7Rareza: " + rarity.getDisplay()),
                Component.text("§aClick para crear libro")
        ));

        item.setItemMeta(meta);
        return item;
    }

    // =========================
    // 📘 CREAR LIBRO
    // =========================
    public ItemStack createBook(AbilityType ability, BookRarity rarity) {
        return bookService.createBook(ability, rarity);
    }

    // =========================
    // 🧠 GUI CHECKS (FIXED)
    // =========================
    public boolean isCategoryGui(InventoryView view) {
        return "categories".equals(getGuiId(view));
    }

    public boolean isRarityGui(InventoryView view) {
        return "rarity".equals(getGuiId(view));
    }

    public boolean isSkillsGui(InventoryView view) {
        return "skills".equals(getGuiId(view));
    }
}