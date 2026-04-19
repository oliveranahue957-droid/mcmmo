package com.tuplugin.mcmmonahue.command.books;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.model.enums.BookRarity;
import com.tuplugin.mcmmonahue.service.books.BookService;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class GiveAbilityBookCommand implements CommandExecutor {

    private final BookService bookService;

    public GiveAbilityBookCommand(BookService bookService) {
        this.bookService = bookService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (args.length < 3) {
            sender.sendMessage("§cUso: /giveabilitybook <jugador> <habilidad> <rareza>");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);

        if (target == null) {
            sender.sendMessage("§cJugador no encontrado.");
            return true;
        }

        AbilityType ability;

        try {
            ability = AbilityType.valueOf(args[1].toUpperCase());
        } catch (Exception e) {
            sender.sendMessage("§cHabilidad inválida.");
            return true;
        }

        BookRarity rarity;

        try {
            rarity = BookRarity.valueOf(args[2].toUpperCase());
        } catch (Exception e) {
            sender.sendMessage("§cRareza inválida.");
            return true;
        }

        ItemStack book = bookService.createBook(ability, rarity);

        target.getInventory().addItem(book);

        sender.sendMessage("§aLibro entregado a " + target.getName());

        return true;
    }
}