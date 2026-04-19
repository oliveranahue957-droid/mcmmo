package com.tuplugin.mcmmonahue.command.skills;

import com.tuplugin.mcmmonahue.model.player.PlayerProfile;
import com.tuplugin.mcmmonahue.model.player.SkillProgress;
import com.tuplugin.mcmmonahue.model.enums.SkillType;
import com.tuplugin.mcmmonahue.service.skills.SkillManager;
import com.tuplugin.mcmmonahue.util.format.NumberFormatter;
import com.tuplugin.mcmmonahue.util.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class SkillCommand implements CommandExecutor, TabCompleter {
    private static final DecimalFormat FORMAT = new DecimalFormat("0.##");
    private final SkillManager skillManager;

    public SkillCommand(SkillManager skillManager) {
        this.skillManager = skillManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando solo puede usarlo un jugador.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(color("&cUso: /" + label + " <habilidad>"));
            return true;
        }

        SkillType skillType = SkillType.fromInput(args[0]).orElse(null);
        if (skillType == null) {
            player.sendMessage(color("&cHabilidad invalida. Usa /skills para ver tu progreso general."));
            return true;
        }

        PlayerProfile profile = skillManager.getProfile(player);
        SkillProgress progress = profile.getProgress(skillType);
        player.sendMessage(color("&6==== &e" + skillType.getDisplayName() + " &6===="));
        player.sendMessage(color("&7Nivel: &f" + NumberFormatter.format(progress.getLevel()) + " &8/ &f" + NumberFormatter.format(skillManager.getMaxLevel())));
        player.sendMessage(color("&7XP actual: &f" + FORMAT.format(progress.getXp())));
        player.sendMessage(color("&7XP al siguiente nivel: &f" + FORMAT.format(skillManager.getRequiredXp(progress.getLevel()))));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String input = args[0].toLowerCase(Locale.ROOT);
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
}
