package com.tuplugin.mcmmonahue.command.books;

import com.tuplugin.mcmmonahue.service.books.BookGuiService;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class AbilityGuiCommand implements CommandExecutor {

    private final BookGuiService guiService;

    public AbilityGuiCommand(BookGuiService guiService) {
        this.guiService = guiService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cSolo jugadores.");
            return true;
        }

        guiService.openMainMenu(player);

        return true;
    }
}