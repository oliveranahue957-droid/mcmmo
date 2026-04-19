package com.tuplugin.mcmmonahue.command.social;

import com.tuplugin.mcmmonahue.service.ui.GuiService;
import com.tuplugin.mcmmonahue.service.social.PartyService;
import com.tuplugin.mcmmonahue.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class PartyCommand implements CommandExecutor, TabCompleter {
    private final PartyService partyService;
    private final GuiService guiService;

    public PartyCommand(PartyService partyService, GuiService guiService) {
        this.partyService = partyService;
        this.guiService = guiService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando solo puede usarlo un jugador.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(Text.color("&cUso: /party <create|invite|join|leave|info>"));
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "create" -> partyService.createParty(player);
            case "invite" -> {
                if (args.length < 2) {
                    player.sendMessage(Text.color("&cUso: /party invite <jugador>"));
                    return true;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    player.sendMessage(Text.color("&cEse jugador no esta conectado."));
                    return true;
                }
                partyService.invite(player, target);
            }
            case "join" -> {
                if (args.length < 2) {
                    player.sendMessage(Text.color("&cUso: /party join <lider>"));
                    return true;
                }
                Player owner = Bukkit.getPlayerExact(args[1]);
                if (owner == null) {
                    player.sendMessage(Text.color("&cEse lider no esta conectado."));
                    return true;
                }
                partyService.join(player, owner);
            }
            case "leave" -> partyService.leave(player);
            case "info" -> player.sendMessage(partyService.describe(player));
            case "gui" -> guiService.openParty(player);
            default -> player.sendMessage(Text.color("&cSubcomando invalido."));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("create", "invite", "join", "leave", "info", "gui").stream()
                    .filter(entry -> entry.startsWith(args[0].toLowerCase(Locale.ROOT)))
                    .collect(Collectors.toList());
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("invite") || args[0].equalsIgnoreCase("join"))) {
            String input = args[1].toLowerCase(Locale.ROOT);
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(input))
                    .collect(Collectors.toList());
        }
        return List.of();
    }
}
