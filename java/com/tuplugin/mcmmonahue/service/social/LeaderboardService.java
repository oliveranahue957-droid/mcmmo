package com.tuplugin.mcmmonahue.service.social;

import com.tuplugin.mcmmonahue.model.player.PlayerProfile;
import com.tuplugin.mcmmonahue.model.enums.SkillType;
import com.tuplugin.mcmmonahue.service.skills.SkillManager;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class LeaderboardService {
    private final JavaPlugin plugin;
    private final SkillManager skillManager;
    private final File storageFile;

    public LeaderboardService(JavaPlugin plugin, SkillManager skillManager) {
        this.plugin = plugin;
        this.skillManager = skillManager;
        this.storageFile = new File(plugin.getDataFolder(), "leaderboards.yml");
    }

    public void refreshAndSave() {
        YamlConfiguration yaml = new YamlConfiguration();
        saveCategory(yaml, "power", skillManager.getTopProfiles(null, 10), null, false);
        saveCategory(yaml, "prestige", skillManager.getTopProfilesByPrestige(10), null, true);
        for (SkillType skillType : SkillType.values()) {
            saveCategory(yaml, skillType.name().toLowerCase(), skillManager.getTopProfiles(skillType, 10), skillType, false);
        }

        try {
            yaml.save(storageFile);
        } catch (IOException exception) {
            plugin.getLogger().warning("No se pudo guardar leaderboards.yml: " + exception.getMessage());
        }
    }

    public List<Entry> getEntries(String category) {
        List<Entry> entries = new ArrayList<>();
        if (!storageFile.exists()) {
            return entries;
        }

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(storageFile);
        ConfigurationSection section = yaml.getConfigurationSection("leaderboards." + category);
        if (section == null) {
            return entries;
        }
        for (String key : section.getKeys(false)) {
            entries.add(new Entry(
                    yaml.getString("leaderboards." + category + "." + key + ".name", "Desconocido"),
                    yaml.getInt("leaderboards." + category + "." + key + ".value", 0)
            ));
        }
        entries.sort(Comparator.comparingInt(Entry::value).reversed());
        return entries;
    }

    private void saveCategory(YamlConfiguration yaml, String category, List<PlayerProfile> profiles, SkillType skillType, boolean prestige) {
        for (int i = 0; i < profiles.size(); i++) {
            PlayerProfile profile = profiles.get(i);
            String path = "leaderboards." + category + "." + i;
            int value = prestige ? profile.getPrestige() : (skillType == null ? profile.getPowerLevel() : profile.getProgress(skillType).getLevel());
            yaml.set(path + ".name", profile.getLastKnownName());
            yaml.set(path + ".value", value);
        }
    }

    public record Entry(String name, int value) {
    }
}
