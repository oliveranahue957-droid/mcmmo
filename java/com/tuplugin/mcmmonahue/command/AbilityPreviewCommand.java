package com.tuplugin.mcmmonahue.command.books;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.service.books.BookGuiService;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class AbilityPreviewCommand implements CommandExecutor {

    private final BookGuiService guiService;

    public AbilityPreviewCommand(BookGuiService guiService) {
        this.guiService = guiService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cSolo jugadores.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage("§cUso: /abilitypreview <habilidad>");
            return true;
        }

        AbilityType ability;

        try {
            ability = AbilityType.valueOf(args[0].toUpperCase());
        } catch (Exception e) {
            player.sendMessage("§cHabilidad inválida.");
            return true;
        }

        guiService.openPreview(player, ability);

        return true;
    }
}