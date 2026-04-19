package com.tuplugin.mcmmonahue.listener.system;

import com.tuplugin.mcmmonahue.service.ui.ScoreboardService;
import com.tuplugin.mcmmonahue.service.skills.SkillManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerConnectionListener implements Listener {
    private final SkillManager skillManager;
    private final ScoreboardService scoreboardService;

    public PlayerConnectionListener(SkillManager skillManager, ScoreboardService scoreboardService) {
        this.skillManager = skillManager;
        this.scoreboardService = scoreboardService;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        skillManager.getProfile(event.getPlayer());
        scoreboardService.update(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        skillManager.unloadProfile(event.getPlayer());
    }
}
