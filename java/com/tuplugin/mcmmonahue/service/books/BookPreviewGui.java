package com.tuplugin.mcmmonahue.service.books;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.model.enums.BookRarity;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class BookPreviewGui {

    private final JavaPlugin plugin;

    public BookPreviewGui(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    // =========================
    // 📘 CREATE PREVIEW GUI
    // =========================
    public Inventory create(Player player,
                            AbilityType ability,
                            BookRarity rarity,
                            int chance,
                            ItemStack book,
                            ItemStack targetItem) {

        Inventory inv = Bukkit.createInventory(null, 27, "§8Confirmar Libro");

        NamespacedKey actionKey = new NamespacedKey(plugin, "action");
        NamespacedKey guiKey = new NamespacedKey(plugin, "gui_item");

        // =========================
        // 📖 INFO ITEM (CENTRO)
        // =========================
        ItemStack info = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = info.getItemMeta();

        meta.setDisplayName("§6📘 Preview");

        meta.setLore(List.of(
                "§7Habilidad: §e" + ability.getDisplayName(),
                "§7Rareza: §f" + rarity.name(),
                "§7Probabilidad: §a" + chance + "%",
                "",
                "§a✔ Confirmar (click)",
                "§c✖ Cancelar (click)"
        ));

        meta.getPersistentDataContainer().set(
                guiKey,
                PersistentDataType.STRING,
                "preview_info"
        );

        info.setItemMeta(meta);

        // =========================
        // ✔ CONFIRM BUTTON
        // =========================
        ItemStack confirm = new ItemStack(Material.GREEN_WOOL);
        ItemMeta cMeta = confirm.getItemMeta();

        cMeta.setDisplayName("§aConfirmar");

        cMeta.getPersistentDataContainer().set(
                actionKey,
                PersistentDataType.STRING,
                "confirm"
        );

        confirm.setItemMeta(cMeta);

        // =========================
        // ❌ CANCEL BUTTON
        // =========================
        ItemStack cancel = new ItemStack(Material.RED_WOOL);
        ItemMeta xMeta = cancel.getItemMeta();

        xMeta.setDisplayName("§cCancelar");

        xMeta.getPersistentDataContainer().set(
                actionKey,
                PersistentDataType.STRING,
                "cancel"
        );

        cancel.setItemMeta(xMeta);

        // =========================
        // SLOT SET
        // =========================
        inv.setItem(13, info);
        inv.setItem(11, confirm);
        inv.setItem(15, cancel);

        player.openInventory(inv);
        return inv;
    }
}