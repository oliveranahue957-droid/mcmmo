package com.tuplugin.mcmmonahue.listener.books;

import com.tuplugin.mcmmonahue.service.books.BookApplyService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.EquipmentSlot;

public class BookApplyListener implements Listener {

    private final BookApplyService bookApplyService;

    public BookApplyListener(BookApplyService bookApplyService) {
        this.bookApplyService = bookApplyService;
    }

    // =========================
    // 📘 USO DE LIBRO
    // =========================
    @EventHandler
    public void onUseBook(PlayerInteractEvent event) {

        // evita doble ejecución (mano principal + offhand)
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();

        ItemStack book = player.getInventory().getItemInMainHand();
        ItemStack item = player.getInventory().getItemInOffHand();

        if (book == null || item == null) return;

        // solo libros encantados
        if (!book.getType().toString().contains("BOOK")) return;

        // =========================
        // ⚡ APLICAR
        // =========================
        bookApplyService.applyBook(player, book, item);

        event.setCancelled(true);
    }
}