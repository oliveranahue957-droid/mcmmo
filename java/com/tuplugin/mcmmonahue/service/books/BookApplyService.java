package com.tuplugin.mcmmonahue.service.books;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.service.core.AbilityService;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Random;

public final class BookApplyService {

    private static final int MAX_ABILITIES = 8;

    private final JavaPlugin plugin;
    private final AbilityService abilityService;
    private final Random random = new Random();

    public BookApplyService(JavaPlugin plugin, AbilityService abilityService) {
        this.plugin = plugin;
        this.abilityService = abilityService;
    }

    // =========================
    // 📘 APPLY BOOK CORE
    // =========================
    public boolean applyBook(Player player, ItemStack book, ItemStack item, int chance) {

        if (book == null || item == null) return false;

        AbilityType ability = abilityService.getAbility(book);

        if (ability == null) {
            player.sendMessage("§cEl libro no tiene una habilidad válida.");
            return false;
        }

        // =========================
        // 📦 CHECK ITEM ABILITIES
        // =========================
        List<AbilityType> current = abilityService.getItemAbilities(item);

        if (current.size() >= MAX_ABILITIES) {
            player.sendMessage("§cEste item ya tiene el máximo de §e8 habilidades§c.");
            return false;
        }

        if (current.contains(ability)) {
            player.sendMessage("§cEste item ya tiene esa habilidad.");
            return false;
        }

        // =========================
        // 🎲 CHANCE SYSTEM
        // =========================
        int finalChance = Math.max(1, Math.min(95, chance));
        boolean success = random.nextInt(100) < finalChance;

        // =========================
        // ❌ FAIL
        // =========================
        if (!success) {

            player.sendMessage("§c❌ Fallaste el libro!");

            if (random.nextDouble() < 0.40) {
                consume(book);
                player.sendMessage("§7El libro se destruyó.");
            }

            if (random.nextDouble() < 0.10) {
                destroy(item);
                player.sendMessage("§4💥 El item se rompió!");
            }

            return false;
        }

        // =========================
        // ✔ SUCCESS APPLY
        // =========================
        ItemStack copy = item.clone();

        boolean added = abilityService.addAbilityToItem(copy, ability);

        if (!added) {
            player.sendMessage("§cNo se pudo aplicar la habilidad.");
            return false;
        }

        item.setItemMeta(copy.getItemMeta());

        player.sendMessage("§a✔ Habilidad aplicada: §e" + ability.getDisplayName());

        consume(book);

        return true;
    }

    // =========================
    // 🧨 CONSUME BOOK
    // =========================
    private void consume(ItemStack item) {

        if (item == null || item.getType().isAir()) return;

        int amount = item.getAmount();

        if (amount <= 1) item.setAmount(0);
        else item.setAmount(amount - 1);
    }

    // =========================
    // 💥 DESTROY ITEM
    // =========================
    private void destroy(ItemStack item) {

        if (item == null || item.getType().isAir()) return;

        item.setAmount(0);
    }
}