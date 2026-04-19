package com.tuplugin.mcmmonahue.service.skills;

import com.tuplugin.mcmmonahue.model.player.DailyMissionProgress;
import com.tuplugin.mcmmonahue.model.enums.DailyMissionType;
import com.tuplugin.mcmmonahue.model.player.PlayerProfile;
import com.tuplugin.mcmmonahue.model.enums.SkillType;
import com.tuplugin.mcmmonahue.util.format.NumberFormatter;
import com.tuplugin.mcmmonahue.util.Text;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

public final class DailyMissionService {
    private final JavaPlugin plugin;
    private final SkillManager skillManager;

    public DailyMissionService(JavaPlugin plugin, SkillManager skillManager) {
        this.plugin = plugin;
        this.skillManager = skillManager;
    }

    public void ensureMission(Player player) {
        PlayerProfile profile = skillManager.getProfile(player);
        String today = LocalDate.now().toString();

        if (today.equals(profile.getDailyMissionDate())) {
            return;
        }

        profile.setDailyMissionDate(today);

        for (DailyMissionType type : DailyMissionType.values()) {
            DailyMissionProgress mission = profile.getDailyMission(type);
            mission.setProgress(0);
            mission.setClaimed(false);
        }

        skillManager.saveProfile(player);
    }

    public void increment(Player player, DailyMissionType type, int amount) {
        ensureMission(player);

        PlayerProfile profile = skillManager.getProfile(player);
        DailyMissionProgress mission = profile.getDailyMission(type);

        if (mission.isClaimed()) return;

        mission.setProgress(mission.getProgress() + Math.max(0, amount));
        skillManager.saveProfile(player);
    }

    public List<String> describe(Player player) {
        ensureMission(player);

        PlayerProfile profile = skillManager.getProfile(player);
        List<String> lines = new ArrayList<>();

        for (DailyMissionType type : DailyMissionType.values()) {

            DailyMissionProgress mission = profile.getDailyMission(type);
            int target = getTarget(type);

            String status = mission.isClaimed()
                    ? "&aCompletada"
                    : (mission.getProgress() >= target ? "&eLista para reclamar" : "&cEn progreso");

            lines.add(Text.color("&e" + display(type) + " &8| &f"
                    + NumberFormatter.format(mission.getProgress()) + "/"
                    + NumberFormatter.format(target) + " &8| " + status));
        }

        return lines;
    }

    public boolean claim(Player player, DailyMissionType type) {
        ensureMission(player);

        PlayerProfile profile = skillManager.getProfile(player);
        DailyMissionProgress mission = profile.getDailyMission(type);
        int target = getTarget(type);

        if (mission.isClaimed()) {
            player.sendMessage(Text.color("&cYa reclamaste la recompensa diaria."));
            return false;
        }

        if (mission.getProgress() < target) {
            player.sendMessage(Text.color("&cTodavia no completas la mision diaria."));
            return false;
        }

        Material rewardMaterial = Material.matchMaterial(
                plugin.getConfig().getString("daily.rewards." + type.name() + ".material",
                        plugin.getConfig().getString("daily.reward-material", "EMERALD"))
        );

        int rewardAmount = plugin.getConfig().getInt(
                "daily.rewards." + type.name() + ".amount",
                plugin.getConfig().getInt("daily.reward-amount", 4)
        );

        double bonusXp = plugin.getConfig().getDouble(
                "daily.rewards." + type.name() + ".skill-xp",
                plugin.getConfig().getDouble("daily.reward-skill-xp", 250D)
        );

        if (rewardMaterial != null && rewardAmount > 0) {
            player.getInventory().addItem(new ItemStack(rewardMaterial, rewardAmount));
        }

        // 🎯 MAPEO FINAL DE SKILLS
        SkillType skill = switch (type) {
            case MINAR -> SkillType.MINERIA;
            case PESCAR -> SkillType.PESCA;
            case COMBATIR -> SkillType.ESPADAS;
            case HACHAS -> SkillType.HACHAS;
        };

        skillManager.addXp(player, skill, bonusXp, true);

        mission.setClaimed(true);
        skillManager.saveProfile(player);

        player.sendMessage(Text.color("&aReclamaste la recompensa diaria."));
        return true;
    }

    public boolean claimAllReady(Player player) {
        boolean claimedAny = false;

        for (DailyMissionType type : DailyMissionType.values()) {
            DailyMissionProgress mission = skillManager.getProfile(player).getDailyMission(type);

            if (!mission.isClaimed() && mission.getProgress() >= getTarget(type)) {
                claim(player, type);
                claimedAny = true;
            }
        }

        return claimedAny;
    }

    private int getTarget(DailyMissionType type) {
        return Math.max(1, plugin.getConfig().getInt(
                "daily.targets." + type.name(),
                plugin.getConfig().getInt("daily.target", 25)
        ));
    }

    private String display(DailyMissionType type) {
        return switch (type) {
            case MINAR -> "Minar bloques";
            case PESCAR -> "Pescar";
            case COMBATIR -> "Golpear mobs";
            case HACHAS -> "Golpear con hacha";
        };
    }
}