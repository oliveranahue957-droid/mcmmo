package com.tuplugin.mcmmonahue.command.admin;

import com.tuplugin.mcmmonahue.model.enums.SkillType;
import com.tuplugin.mcmmonahue.service.skills.SkillManager;
import com.tuplugin.mcmmonahue.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class McMMOAdminCommand implements CommandExecutor, TabCompleter {
    private final SkillManager skillManager;

    public McMMOAdminCommand(SkillManager skillManager) {
        this.skillManager = skillManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mcmmonahue.admin")) {
            sender.sendMessage(color("&cNo tienes permiso."));
            return true;
        }

        if (args.length < 4) {
            sender.sendMessage(color("&cUso: /mcmmoadmin <addxp|setlevel> <jugador> <habilidad> <cantidad>"));
            return true;
        }

        SkillType skillType = SkillType.fromInput(args[2]).orElse(null);
        if (skillType == null) {
            sender.sendMessage(color("&cHabilidad invalida."));
            return true;
        }

        double amount;
        try {
            amount = Double.parseDouble(args[3]);
        } catch (NumberFormatException exception) {
            sender.sendMessage(color("&cCantidad invalida."));
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (args[0].equalsIgnoreCase("addxp")) {
            boolean updated = target != null
                    ? skillManager.addXp(target, skillType, amount, true) > 0D
                    : skillManager.addXpOffline(args[1], skillType, amount);
            if (!updated) {
                sender.sendMessage(color("&cNo se encontro el perfil de ese jugador."));
                return true;
            }
            if (target != null) {
                skillManager.saveProfile(target);
            }
            sender.sendMessage(color("&aSe agregaron &e" + amount + " XP &aa &b" + args[1] + "&a en &b" + skillType.getDisplayName() + "&a."));
            return true;
        }

        if (args[0].equalsIgnoreCase("setlevel")) {
            boolean updated = target != null
                    ? applyOnlineLevel(target, skillType, amount)
                    : skillManager.setLevelOffline(args[1], skillType, (int) amount);
            if (!updated) {
                sender.sendMessage(color("&cNo se encontro el perfil de ese jugador."));
                return true;
            }
            sender.sendMessage(color("&aSe establecio el nivel de &b" + args[1] + "&a en &b" + skillType.getDisplayName() + "&a a &e" + (int) amount + "&a."));
            return true;
        }

        sender.sendMessage(color("&cSubcomando invalido."));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("addxp", "setlevel");
        }
        if (args.length == 2) {
            String input = args[1].toLowerCase(Locale.ROOT);
            return Bukkit.getOnlinePlayers().stream()
                    .map(HumanEntity::getName)
                    .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(input))
                    .collect(Collectors.toList());
        }
        if (args.length == 3) {
            String input = args[2].toLowerCase(Locale.ROOT);
            return Arrays.stream(SkillType.values())
                    .map(SkillType::name)
                    .map(name -> name.toLowerCase(Locale.ROOT))
                    .filter(name -> name.startsWith(input))
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    private String color(String input) {
        return Text.color(input);
    }

    private boolean applyOnlineLevel(Player target, SkillType skillType, double amount) {
        skillManager.setLevel(target, skillType, (int) amount);
        return true;
    }
}
