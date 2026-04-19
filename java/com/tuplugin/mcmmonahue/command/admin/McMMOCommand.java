package com.tuplugin.mcmmonahue.command.admin;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.service.skills.AbilityManager;
import com.tuplugin.mcmmonahue.service.ui.GuiService;
import com.tuplugin.mcmmonahue.service.skills.SkillManager;
import com.tuplugin.mcmmonahue.util.format.NumberFormatter;
import com.tuplugin.mcmmonahue.util.Text;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class McMMOCommand implements CommandExecutor {

    private final SkillManager skillManager;
    private final AbilityManager abilityManager;
    private final GuiService guiService;

    public McMMOCommand(SkillManager skillManager,
                        AbilityManager abilityManager,
                        GuiService guiService) {

        this.skillManager = skillManager;
        this.abilityManager = abilityManager;
        this.guiService = guiService;
    }

    @Override
    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando solo puede usarlo un jugador.");
            return true;
        }

        // =========================
        // GUI
        // =========================
        if (args.length > 0 && args[0].equalsIgnoreCase("gui")) {
            guiService.openSkills(player);
            return true;
        }

        player.sendMessage(Text.color("&6==== &eMCMMONahue &6===="));

        player.sendMessage(Text.color("&7Nivel maximo global por skill: &c"
                + NumberFormatter.format(skillManager.getMaxLevel())));

        player.sendMessage(Text.color("&7Prestigio actual: &d"
                + NumberFormatter.format(skillManager.getPrestige(player))));

        for (String line : skillManager.getSkillLines(player)) {
            player.sendMessage(line);
        }

        // =========================
        // 🔥 HABILIDAD ACTIVA (FIX)
        // =========================
        AbilityType active = abilityManager.getActiveAbility(player);

        String activeName = (active == null)
                ? "Ninguna"
                : active.name();

        player.sendMessage(Text.color("&7Habilidad activa: &f" + activeName));

        return true;
    }
}