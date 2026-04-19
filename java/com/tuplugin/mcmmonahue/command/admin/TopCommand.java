package com.tuplugin.mcmmonahue.command.admin;

import com.tuplugin.mcmmonahue.model.player.PlayerProfile;
import com.tuplugin.mcmmonahue.model.enums.SkillType;
import com.tuplugin.mcmmonahue.service.social.LeaderboardService;
import com.tuplugin.mcmmonahue.service.skills.SkillManager;
import com.tuplugin.mcmmonahue.util.format.NumberFormatter;
import com.tuplugin.mcmmonahue.util.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.List;

public final class TopCommand implements CommandExecutor {
    private final SkillManager skillManager;
    private final LeaderboardService leaderboardService;

    public TopCommand(SkillManager skillManager, LeaderboardService leaderboardService) {
        this.skillManager = skillManager;
        this.leaderboardService = leaderboardService;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        SkillType skillType = null;
        boolean prestigeTop = args.length > 0 && args[0].equalsIgnoreCase("prestige");
        if (args.length > 0 && !prestigeTop) {
            skillType = SkillType.fromInput(args[0]).orElse(null);
            if (skillType == null) {
                sender.sendMessage(Text.color("&cHabilidad invalida."));
                return true;
            }
        }

        sender.sendMessage(Text.color("&6==== &eTop Jugadores &6===="));
        String category = prestigeTop ? "prestige" : (skillType == null ? "power" : skillType.name().toLowerCase());
        List<LeaderboardService.Entry> top = leaderboardService.getEntries(category);
        if (top.isEmpty()) {
            List<PlayerProfile> fallback = prestigeTop ? skillManager.getTopProfilesByPrestige(10) : skillManager.getTopProfiles(skillType, 10);
            for (int i = 0; i < fallback.size(); i++) {
                PlayerProfile profile = fallback.get(i);
                int value = prestigeTop ? profile.getPrestige() : (skillType == null ? profile.getPowerLevel() : profile.getProgress(skillType).getLevel());
                sender.sendMessage(Text.color("&e#" + (i + 1) + " &b" + profile.getLastKnownName() + " &7- &f" + NumberFormatter.format(value)));
            }
            if (!fallback.isEmpty()) {
                return true;
            }
            sender.sendMessage(Text.color("&7No hay datos todavia."));
            return true;
        }

        int index = 1;
        for (LeaderboardService.Entry entry : top) {
            sender.sendMessage(Text.color("&e#" + index + " &b" + entry.name() + " &7- &f" + NumberFormatter.format(entry.value())));
            index++;
        }
        return true;
    }
}
