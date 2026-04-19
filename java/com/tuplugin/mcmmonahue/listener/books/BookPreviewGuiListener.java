package com.tuplugin.mcmmonahue.listener.books;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.model.enums.BookRarity;
import com.tuplugin.mcmmonahue.service.books.BookApplyService;
import com.tuplugin.mcmmonahue.service.books.BookSessionManager;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class BookPreviewGuiListener implements Listener {

    private final JavaPlugin plugin;
    private final BookApplyService bookApplyService;
    private final BookSessionManager sessionManager;

    public BookPreviewGuiListener(JavaPlugin plugin,
                                  BookApplyService bookApplyService,
                                  BookSessionManager sessionManager) {
        this.plugin = plugin;
        this.bookApplyService = bookApplyService;
        this.sessionManager = sessionManager;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {

        if (!(event.getWhoClicked() instanceof Player player)) return;

        if (event.getView().getTitle() == null) return;
        if (!event.getView().getTitle().contains("Confirmar Libro")) return;

        event.setCancelled(true);

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) return;

        ItemMeta meta = clicked.getItemMeta();

        String action = meta.getPersistentDataContainer().get(
                new NamespacedKey(plugin, "action"),
                PersistentDataType.STRING
        );

        if (action == null) return;

        // =========================
        // ❌ CANCEL
        // =========================
        if (action.equals("cancel")) {
            player.closeInventory();
            player.sendMessage("§cOperación cancelada.");
            return;
        }

        // =========================
        // ✔ CONFIRM
        // =========================
        if (!action.equals("confirm")) return;

        BookSessionManager.Session session =
                sessionManager.get(player.getUniqueId());

        if (session == null) {
            player.sendMessage("§cNo hay sesión activa.");
            return;
        }

        AbilityType ability = session.getAbility();
        BookRarity rarity = session.getRarity();
        ItemStack item = session.getTargetItem();
        ItemStack book = session.getBook();

        if (ability == null || item == null || book == null) {
            player.sendMessage("§cSesión inválida.");
            return;
        }

        // =========================
        // 🎲 CHANCE REAL DEL LIBRO
        // =========================
        ItemMeta bookMeta = book.getItemMeta();

        int chance = 50; // fallback

        if (bookMeta != null) {
            Integer stored = bookMeta.getPersistentDataContainer().get(
                    new NamespacedKey(plugin, "book_chance"),
                    PersistentDataType.INTEGER
            );

            if (stored != null) chance = stored;
        }

        boolean result = bookApplyService.applyBook(
                player,
                book,
                item,
                chance
        );

        player.closeInventory();
        sessionManager.remove(player.getUniqueId());

        if (result) {
            player.sendMessage("§a✔ Habilidad aplicada correctamente.");
        } else {
            player.sendMessage("§c❌ Falló la aplicación del libro.");
        }
    }
}