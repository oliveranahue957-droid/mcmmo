package com.tuplugin.mcmmonahue.listener.books;

import com.tuplugin.mcmmonahue.model.enums.SkillCategory;
import com.tuplugin.mcmmonahue.service.books.BookGuiService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public final class BookCategoryListener implements Listener {

    private final BookGuiService bookGuiService;
    private final JavaPlugin plugin;

    public BookCategoryListener(BookGuiService bookGuiService, JavaPlugin plugin) {
        this.bookGuiService = bookGuiService;
        this.plugin = plugin;
    }

    @EventHandler
    public void onCategoryClick(InventoryClickEvent event) {

        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getCurrentItem() == null) return;

        if (!bookGuiService.isCategoryGui(event.getView())) return;

        event.setCancelled(true);

        ItemStack item = event.getCurrentItem();

        var container = item.getItemMeta().getPersistentDataContainer();

        String raw = container.get(
                new org.bukkit.NamespacedKey(plugin, "category"),
                PersistentDataType.STRING
        );

        if (raw == null) {
            player.sendMessage("§cCategoría inválida.");
            return;
        }

        SkillCategory category;

        try {
            category = SkillCategory.valueOf(raw.toUpperCase());
        } catch (Exception e) {
            player.sendMessage("§cCategoría inválida.");
            return;
        }

        bookGuiService.openSkillsByCategory(player, category);
    }
}