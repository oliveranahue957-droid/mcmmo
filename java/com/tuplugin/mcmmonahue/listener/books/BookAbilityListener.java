package com.tuplugin.mcmmonahue.listener.books;

import com.tuplugin.mcmmonahue.service.books.BookGuiService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class BookAbilityListener implements Listener {

    private final BookGuiService guiService;

    public BookAbilityListener(BookGuiService guiService) {
        this.guiService = guiService;
    }

    @EventHandler
    public void onUseBook(PlayerInteractEvent event) {

        ItemStack item = event.getItem();
        if (item == null || item.getType() == Material.AIR) return;

        // SOLO libros encantados (tu sistema real de habilidades)
        if (item.getType() != Material.ENCHANTED_BOOK) return;

        Player player = event.getPlayer();

        event.setCancelled(true);

        guiService.openCategories(player);

        player.sendMessage("§eSelecciona una habilidad desde el menú.");
    }
}