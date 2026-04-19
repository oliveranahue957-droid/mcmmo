package com.tuplugin.mcmmonahue.command.skills;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.model.enums.BookRarity;
import com.tuplugin.mcmmonahue.model.enums.SkillCategory;
import com.tuplugin.mcmmonahue.service.skills.AbilityManager;
import com.tuplugin.mcmmonahue.service.books.BookGuiService;
import com.tuplugin.mcmmonahue.util.item.BookUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class AbilityCommand implements CommandExecutor {

    private final AbilityManager abilityManager;
    private final BookGuiService guiService;
    private final JavaPlugin plugin;

    public AbilityCommand(AbilityManager abilityManager, BookGuiService guiService, JavaPlugin plugin) {
        this.abilityManager = abilityManager;
        this.guiService = guiService;
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cSolo jugadores.");
            return true;
        }

        // =========================
        // 📦 BOOK GUI
        // =========================
        if (args.length == 1 && args[0].equalsIgnoreCase("book")) {

            guiService.openCategories(player);

            player.sendMessage("§eSelecciona una categoría.");
            return true;
        }

        // =========================
        // 🎁 DAR LIBRO
        // =========================
        if (args.length == 2 && args[0].equalsIgnoreCase("givebook")) {

            try {
                AbilityType ability = AbilityType.valueOf(args[1].toUpperCase());

                ItemStack book = BookUtil.create(plugin, ability, BookRarity.COMMON);

                player.getInventory().addItem(book);

                player.sendMessage("§aLibro entregado: §e" + ability.name());

            } catch (IllegalArgumentException e) {
                player.sendMessage("§cEsa habilidad no existe.");
            }

            return true;
        }

        // =========================
        // ⚔ USAR HABILIDAD
        // =========================
        if (args.length >= 1) {

            try {
                AbilityType ability = AbilityType.valueOf(args[0].toUpperCase());

                boolean ok = abilityManager.activate(player, ability);

                if (!ok) {
                    player.sendMessage("§cNo puedes usar esa habilidad ahora.");
                }

            } catch (IllegalArgumentException e) {
                player.sendMessage("§cHabilidad inválida.");
            }

            return true;
        }

        // =========================
        // ❓ HELP
        // =========================
        player.sendMessage("§eComandos:");
        player.sendMessage("§7/ability <habilidad>");
        player.sendMessage("§7/ability book");
        player.sendMessage("§7/ability givebook <habilidad>");

        return true;
    }
}