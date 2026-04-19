package com.tuplugin.mcmmonahue.listener.ui;

import com.tuplugin.mcmmonahue.service.ui.GuiService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public final class GuiListener implements Listener {

    private final GuiService guiService;

    public GuiListener(GuiService guiService) {
        this.guiService = guiService;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {

        if (!(event.getWhoClicked() instanceof Player player)) return;

        String title = event.getView().getTitle();
        if (title == null) return;

        // ❌ no es GUI gestionado
        if (!guiService.isManagedTitle(title)) return;

        // 🔴 prevenir bugs de null
        if (event.getClickedInventory() == null) return;

        // 🔥 SOLO cancelar si es el inventario superior (GUI)
        if (event.getClickedInventory().equals(event.getView().getTopInventory())) {
            event.setCancelled(true);
        }
    }
}