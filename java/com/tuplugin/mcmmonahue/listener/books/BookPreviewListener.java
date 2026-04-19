package com.tuplugin.mcmmonahue.listener.books;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.model.enums.BookRarity;
import com.tuplugin.mcmmonahue.service.books.BookService;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class BookPreviewListener implements Listener {

    private final BookService bookService;
    private final JavaPlugin plugin;

    public BookPreviewListener(BookService bookService, JavaPlugin plugin) {
        this.bookService = bookService;
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {

        if (!(event.getWhoClicked() instanceof Player player)) return;

        if (event.getCurrentItem() == null || !event.getCurrentItem().hasItemMeta()) return;

        event.setCancelled(true);

        String title = event.getView().getTitle();
        ItemStack item = event.getCurrentItem();
        ItemMeta meta = item.getItemMeta();

        // =========================
        // 🧠 SOLO GUI DE SKILLS
        // =========================
        if (!title.contains("Habilidades")) return;

        // =========================
        // 🎯 LEER ABILITY DESDE PDC (NO DISPLAYNAME)
        // =========================
        String rawAbility = meta.getPersistentDataContainer().get(
                new NamespacedKey(plugin, "ability"),
                PersistentDataType.STRING
        );

        if (rawAbility == null) {
            player.sendMessage("§cNo se pudo leer la habilidad.");
            return;
        }

        try {
            AbilityType ability = AbilityType.from(rawAbility).orElse(null);

            if (ability == null) {
                player.sendMessage("§cHabilidad inválida.");
                return;
            }

            // default rarity (este listener SOLO es preview)
            BookRarity rarity = BookRarity.COMMON;

            ItemStack book = bookService.createBook(ability, rarity);

            player.getInventory().addItem(book);

            player.sendMessage("§a✔ Libro generado: §e" + ability.getDisplayName());

        } catch (Exception e) {
            player.sendMessage("§cError al generar libro.");
        }
    }
}