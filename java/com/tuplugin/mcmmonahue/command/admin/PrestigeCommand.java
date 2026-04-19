package com.tuplugin.mcmmonahue.command.admin;

import com.tuplugin.mcmmonahue.service.skills.SkillManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class PrestigeCommand implements CommandExecutor {
    private final SkillManager skillManager;

    public PrestigeCommand(SkillManager skillManager) {
        this.skillManager = skillManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Este comando solo puede usarlo un jugador.");
            return true;
        }

        skillManager.tryPrestige(player);
        return true;
    }
}
