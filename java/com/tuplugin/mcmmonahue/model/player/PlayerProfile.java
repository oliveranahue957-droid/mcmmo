package com.tuplugin.mcmmonahue.model.player;

import com.tuplugin.mcmmonahue.model.enums.DailyMissionType;
import com.tuplugin.mcmmonahue.model.enums.SkillType;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerProfile {
    private final UUID uniqueId;
    private String lastKnownName;
    private int prestige;
    private String dailyMissionDate;
    private final EnumMap<DailyMissionType, DailyMissionProgress> dailyMissions;
    private final EnumMap<SkillType, SkillProgress> progress;

    public PlayerProfile(UUID uniqueId, String lastKnownName) {
        this.uniqueId = uniqueId;
        this.lastKnownName = lastKnownName;
        this.dailyMissions = new EnumMap<>(DailyMissionType.class);
        this.progress = new EnumMap<>(SkillType.class);

        for (SkillType skillType : SkillType.values()) {
            progress.put(skillType, new SkillProgress(1, 0D));
        }
        for (DailyMissionType type : DailyMissionType.values()) {
            dailyMissions.put(type, new DailyMissionProgress());
        }
    }

    public UUID getUniqueId() {
        return uniqueId;
    }

    public String getLastKnownName() {
        return lastKnownName;
    }

    public void setLastKnownName(String lastKnownName) {
        this.lastKnownName = lastKnownName;
    }

    public int getPrestige() {
        return prestige;
    }

    public void setPrestige(int prestige) {
        this.prestige = Math.max(0, prestige);
    }

    public String getDailyMissionDate() {
        return dailyMissionDate;
    }

    public void setDailyMissionDate(String dailyMissionDate) {
        this.dailyMissionDate = dailyMissionDate;
    }

    public DailyMissionProgress getDailyMission(DailyMissionType type) {
        return dailyMissions.get(type);
    }

    public Map<DailyMissionType, DailyMissionProgress> getDailyMissions() {
        return dailyMissions;
    }

    public SkillProgress getProgress(SkillType skillType) {
        return progress.get(skillType);
    }

    public Map<SkillType, SkillProgress> getAllProgress() {
        return progress;
    }

    public int getPowerLevel() {
        return progress.values().stream().mapToInt(SkillProgress::getLevel).sum();
    }
}
