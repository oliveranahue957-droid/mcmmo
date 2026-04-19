package com.tuplugin.mcmmonahue.listener.books;

import com.tuplugin.mcmmonahue.service.books.BookApplyService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class BookUseListener implements Listener {

    private final BookApplyService bookApplyService;

    public BookUseListener(BookApplyService bookApplyService) {
        this.bookApplyService = bookApplyService;
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {

        Player player = event.getPlayer();

        ItemStack book = player.getInventory().getItemInMainHand();
        ItemStack item = player.getInventory().getItemInOffHand();

        if (book == null || book.getType() != Material.ENCHANTED_BOOK) return;
        if (item == null || item.getType().isAir()) return;

        event.setCancelled(true);

        boolean success = bookApplyService.applyBook(player, book, item);

        if (!success) {
            player.sendMessage("§cFalló la aplicación.");
        }
    }
}