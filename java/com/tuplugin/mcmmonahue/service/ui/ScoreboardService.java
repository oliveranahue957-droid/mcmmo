package com.tuplugin.mcmmonahue.service.ui;

import com.tuplugin.mcmmonahue.model.enums.SkillType;
import com.tuplugin.mcmmonahue.service.core.RankService;
import com.tuplugin.mcmmonahue.service.skills.AbilityManager;
import com.tuplugin.mcmmonahue.service.skills.SkillManager;
import com.tuplugin.mcmmonahue.service.social.PartyService;
import com.tuplugin.mcmmonahue.util.format.NumberFormatter;
import com.tuplugin.mcmmonahue.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;

import java.util.List;

// ✅ Import necesario


public final class ScoreboardService {

    private final JavaPlugin plugin;
    private final SkillManager skillManager;
    private final AbilityManager abilityManager;
    private final RankService rankService;
    private final PartyService partyService;

    private BukkitTask task;

    public ScoreboardService(
            JavaPlugin plugin,
            SkillManager skillManager,
            AbilityManager abilityManager,
            RankService rankService,
            PartyService partyService
    ) {
        this.plugin = plugin;
        this.skillManager = skillManager;
        this.abilityManager = abilityManager;
        this.rankService = rankService;
        this.partyService = partyService;
    }

    public void start() {
        stop();

        long period = Math.max(
                20L,
                plugin.getConfig().getLong("scoreboard.update-ticks", 40L)
        );

        task = Bukkit.getScheduler().runTaskTimer(plugin, this::updateAll, 20L, period);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            clear(player);
        }
    }

    public void update(Player player) {

        if (!plugin.getConfig().getBoolean("scoreboard.enabled", true)) {
            clear(player);
            return;
        }

        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager == null) return;

        Scoreboard scoreboard = manager.getNewScoreboard();
        Objective objective = scoreboard.registerNewObjective(
                "mcmmonahue",
                "dummy",
                Text.color("&b&lSkyBlock")
        );

        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        List<SkillType> trackedSkills = List.of(
                SkillType.MINERIA,
                SkillType.TALA,
                SkillType.EXCAVACION,
                SkillType.HERBORISTERIA,
                SkillType.ESPADAS,
                SkillType.HACHAS,
                SkillType.ARQUERIA
        );

        int score = 15;

        String serverName = plugin.getConfig().getString("scoreboard.server-name", "TuServidor");

        objective.getScore(Text.color("&fServidor: &b" + trim(serverName, 10))).setScore(score--);
        objective.getScore(Text.color("&fUsuario: &a" + trim(player.getName(), 10))).setScore(score--);
        objective.getScore(Text.color("&fRango: &6" + trim(rankService.resolveRank(player), 11))).setScore(score--);
        objective.getScore(Text.color("&fPrestigio: &d" + NumberFormatter.format(skillManager.getPrestige(player)))).setScore(score--);
        objective.getScore(Text.color("&fPoder: &e" + NumberFormatter.format(skillManager.getPowerLevel(player)))).setScore(score--);

        // =========================
        // ⚡ HABILIDAD ACTIVA (NUEVO SISTEMA)
        // =========================
        // Obtener nombre de la habilidad activa como String
        var activeAbilityType = abilityManager.getActiveAbility(player);
        String active = activeAbilityType == null ? null : activeAbilityType.getDisplayName();

        objective.getScore(
                Text.color("&fActiva: " + (active == null ? "&cNinguna" : "&a" + trim(active, 12)))
        ).setScore(score--);

        objective.getScore(Text.color("&8&m---------------")).setScore(score--);

        for (SkillType skillType : trackedSkills) {
            objective.getScore(Text.color("&b" + abbreviate(skillType) + "&7: &f" +
                    NumberFormatter.format(skillManager.getLevel(player, skillType)))).setScore(score--);
        }

        objective.getScore(Text.color("&7Party XP: &a" + trim(formatPartyBonus(player), 12))).setScore(score--);
        objective.getScore(Text.color("&8&m-----------")).setScore(score--);
        objective.getScore(Text.color("&7Max: &f" + NumberFormatter.format(skillManager.getMaxLevel()))).setScore(score);

        player.setScoreboard(scoreboard);
    }

    public void updateAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            update(player);
        }
    }

    public void clear(Player player) {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager != null) {
            player.setScoreboard(manager.getMainScoreboard());
        }
    }

    private String abbreviate(SkillType skillType) {
        return switch (skillType) {
            case MINERIA -> "Mineria";
            case TALA -> "Tala";
            case EXCAVACION -> "Excavacion";
            case HERBORISTERIA -> "Herboristeria";
            case ESPADAS -> "Espada";
            case HACHAS -> "Hacha";
            case ARQUERIA -> "Arqueria";
            case ACROBACIA -> "Acrobacia";
            case PESCA -> "Pesca";
        };
    }

    private String trim(String value, int maxLength) {
        if (value == null) return "";
        if (value.length() <= maxLength) return value;
        return value.substring(0, maxLength);
    }

    private String formatPartyBonus(Player player) {
        return plugin.getConfig().getBoolean("party.enabled", true)
                ? NumberFormatter.format((partyService.getXpBonus(player) - 1D) * 100D) + "%+"
                : "Off";
    }
}