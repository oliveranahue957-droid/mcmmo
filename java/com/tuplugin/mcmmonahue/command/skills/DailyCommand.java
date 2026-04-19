package com.tuplugin.mcmmonahue.command.skills;

import com.tuplugin.mcmmonahue.model.enums.DailyMissionType;
import com.tuplugin.mcmmonahue.service.skills.DailyMissionService;
import com.tuplugin.mcmmonahue.util.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class DailyCommand implements CommandExecutor {
    private final DailyMissionService dailyMissionService;

    public DailyCommand(DailyMissionService dailyMissionService) {
        this.dailyMissionService = dailyMissionService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando solo puede usarlo un jugador.");
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("claim")) {
            if (args.length > 1) {
                try {
                    dailyMissionService.claim(player, DailyMissionType.valueOf(args[1].toUpperCase()));
                } catch (IllegalArgumentException exception) {
                    player.sendMessage(Text.color("&cMision invalida. Usa MINAR, PESCAR o COMBATIR."));
                }
            } else if (!dailyMissionService.claimAllReady(player)) {
                player.sendMessage(Text.color("&cNo tienes misiones listas para reclamar."));
            }
            return true;
        }

        player.sendMessage(Text.color("&6==== &eDaily Quest &6===="));
        for (String line : dailyMissionService.describe(player)) {
            player.sendMessage(line);
        }
        player.sendMessage(Text.color("&7Usa &e/daily claim [MINAR|PESCAR|COMBATIR] &7para reclamar."));
        return true;
    }
}
