package com.tuplugin.mcmmonahue.service.core;

import com.tuplugin.mcmmonahue.model.player.DailyMissionProgress;
import com.tuplugin.mcmmonahue.model.enums.DailyMissionType;
import com.tuplugin.mcmmonahue.model.player.PlayerProfile;
import com.tuplugin.mcmmonahue.model.player.SkillProgress;
import com.tuplugin.mcmmonahue.model.enums.SkillType;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

public final class PlayerDataStore {
    private final JavaPlugin plugin;
    private final File playerDirectory;

    public PlayerDataStore(JavaPlugin plugin) {
        this.plugin = plugin;
        this.playerDirectory = new File(plugin.getDataFolder(), "players");
        if (!playerDirectory.exists() && !playerDirectory.mkdirs()) {
            plugin.getLogger().warning("No se pudo crear la carpeta de datos de jugadores.");
        }
    }

    public PlayerProfile load(UUID uniqueId, String playerName) {
        File file = new File(playerDirectory, uniqueId + ".yml");
        PlayerProfile profile = new PlayerProfile(uniqueId, playerName);
        if (!file.exists()) {
            return profile;
        }

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        profile.setPrestige(Math.max(0, yaml.getInt("prestige", 0)));
        profile.setDailyMissionDate(yaml.getString("daily.date"));
        for (DailyMissionType type : DailyMissionType.values()) {
            DailyMissionProgress missionProgress = profile.getDailyMission(type);
            missionProgress.setProgress(Math.max(0, yaml.getInt("daily.missions." + type.name() + ".progress", 0)));
            missionProgress.setClaimed(yaml.getBoolean("daily.missions." + type.name() + ".claimed", false));
        }
        for (SkillType skillType : SkillType.values()) {
            String path = "skills." + skillType.name();
            int level = Math.max(1, yaml.getInt(path + ".level", 1));
            double xp = Math.max(0D, yaml.getDouble(path + ".xp", 0D));
            SkillProgress progress = profile.getProgress(skillType);
            progress.setLevel(level);
            progress.setXp(xp);
        }
        return profile;
    }

    public List<PlayerProfile> loadAllProfiles() {
        List<PlayerProfile> profiles = new ArrayList<>();
        File[] files = playerDirectory.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) {
            return profiles;
        }

        for (File file : files) {
            String fileName = file.getName();
            String uuidText = fileName.substring(0, fileName.length() - 4);
            try {
                UUID uniqueId = UUID.fromString(uuidText);
                YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
                String playerName = yaml.getString("player-name", uniqueId.toString());
                profiles.add(load(uniqueId, playerName));
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Archivo de jugador invalido ignorado: " + fileName);
            }
        }
        return profiles;
    }

    public Optional<PlayerProfile> loadByLastKnownName(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            return Optional.empty();
        }

        String normalizedName = playerName.toLowerCase(Locale.ROOT);
        File[] files = playerDirectory.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) {
            return Optional.empty();
        }

        for (File file : files) {
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
            String storedName = yaml.getString("player-name");
            if (storedName == null || !storedName.toLowerCase(Locale.ROOT).equals(normalizedName)) {
                continue;
            }

            String fileName = file.getName();
            String uuidText = fileName.substring(0, fileName.length() - 4);
            try {
                UUID uniqueId = UUID.fromString(uuidText);
                return Optional.of(load(uniqueId, storedName));
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Archivo de jugador invalido ignorado: " + fileName);
                return Optional.empty();
            }
        }

        return Optional.empty();
    }

    public void save(PlayerProfile profile) {
        File file = new File(playerDirectory, profile.getUniqueId() + ".yml");
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("player-name", profile.getLastKnownName());
        yaml.set("power-level", profile.getPowerLevel());
        yaml.set("prestige", profile.getPrestige());
        yaml.set("daily.date", profile.getDailyMissionDate());
        for (DailyMissionType type : DailyMissionType.values()) {
            DailyMissionProgress missionProgress = profile.getDailyMission(type);
            yaml.set("daily.missions." + type.name() + ".progress", missionProgress.getProgress());
            yaml.set("daily.missions." + type.name() + ".claimed", missionProgress.isClaimed());
        }

        for (SkillType skillType : SkillType.values()) {
            SkillProgress progress = profile.getProgress(skillType);
            String path = "skills." + skillType.name();
            yaml.set(path + ".level", progress.getLevel());
            yaml.set(path + ".xp", progress.getXp());
        }

        try {
            yaml.save(file);
        } catch (IOException exception) {
            plugin.getLogger().severe("No se pudo guardar el perfil de " + profile.getLastKnownName() + ": " + exception.getMessage());
        }
    }
}
