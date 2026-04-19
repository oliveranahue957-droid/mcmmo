package com.tuplugin.mcmmonahue.listener.books;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.model.enums.BookRarity;
import com.tuplugin.mcmmonahue.service.books.BookGuiService;
import com.tuplugin.mcmmonahue.service.books.BookSessionManager;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public final class BookGuiListener implements Listener {

    private final BookGuiService bookGuiService;
    private final JavaPlugin plugin;
    private final BookSessionManager sessionManager;

    public BookGuiListener(
            BookGuiService bookGuiService,
            JavaPlugin plugin,
            BookSessionManager sessionManager
    ) {
        this.bookGuiService = bookGuiService;
        this.plugin = plugin;
        this.sessionManager = sessionManager;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {

        if (!(event.getWhoClicked() instanceof Player player)) return;

        // ❌ solo tu GUI de rarity
        if (!bookGuiService.isRarityGui(event.getView())) return;

        // 🔴 bloquear movimiento SIEMPRE dentro del GUI
        event.setCancelled(true);

        // ❌ evitar clicks fuera del inventario superior
        if (event.getClickedInventory() == null) return;
        if (!event.getClickedInventory().equals(event.getView().getTopInventory())) return;

        int slot = event.getSlot();

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        var meta = clicked.getItemMeta();

        // =========================
        // 🎯 LEER HABILIDAD
        // =========================
        String rawAbility = meta.getPersistentDataContainer().get(
                new NamespacedKey(plugin, "ability"),
                PersistentDataType.STRING
        );

        if (rawAbility == null) {
            player.sendMessage("§cNo se encontró habilidad.");
            return;
        }

        AbilityType type = AbilityType.from(rawAbility).orElse(null);

        if (type == null) {
            player.sendMessage("§cHabilidad inválida.");
            return;
        }

        // =========================
        // 🎯 SESIÓN
        // =========================
        BookSessionManager.Session session =
                sessionManager.get(player.getUniqueId());

        if (session == null) {
            player.sendMessage("§cNo hay sesión activa.");
            return;
        }

        // =========================
        // 🎲 RARITY (TEMPORAL - recomendado cambiar a PDC luego)
        // =========================
        String cleanName = meta.displayName() == null
                ? ""
                : PlainTextComponentSerializer.plainText()
                  .serialize(meta.displayName());

        cleanName = cleanName.replace("§", "");

        BookRarity rarity;

        try {
            rarity = BookRarity.valueOf(cleanName.toUpperCase());
        } catch (Exception e) {
            player.sendMessage("§cRareza inválida.");
            return;
        }

        sessionManager.setRarity(player.getUniqueId(), rarity);

        // =========================
        // 🎲 CHANCE
        // =========================
        int chance = switch (rarity) {
            case COMMON -> 60;
            case RARE -> 40;
            case EPIC -> 25;
            case LEGENDARY -> 10;
        };

        player.sendMessage("§aPreview: §e" + type.getDisplayName());
        player.sendMessage("§7Rareza: §f" + rarity);
        player.sendMessage("§7Chance: §a" + chance + "%");

        player.closeInventory();
    }
}