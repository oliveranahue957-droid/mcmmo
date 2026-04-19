package com.tuplugin.mcmmonahue.service.skills;

import com.tuplugin.mcmmonahue.model.player.PlayerProfile;
import com.tuplugin.mcmmonahue.model.player.SkillProgress;
import com.tuplugin.mcmmonahue.model.enums.SkillType;
import com.tuplugin.mcmmonahue.service.social.PartyService;
import com.tuplugin.mcmmonahue.service.core.PlayerDataStore;
import com.tuplugin.mcmmonahue.util.format.NumberFormatter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public final class SkillManager {
    private static final DecimalFormat XP_FORMAT = new DecimalFormat("0.##");

    private final JavaPlugin plugin;
    private final PlayerDataStore dataStore;
    private final FileConfiguration config;
    private final Map<UUID, PlayerProfile> profiles = new ConcurrentHashMap<>();
    private final Map<UUID, PlayerProfile> cachedProfiles = new ConcurrentHashMap<>();
    private PartyService partyService;

    public SkillManager(JavaPlugin plugin, PlayerDataStore dataStore) {
        this.plugin = plugin;
        this.dataStore = dataStore;
        this.config = plugin.getConfig();
    }

    public void loadOnlinePlayers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            getProfile(player);
        }
    }

    public PlayerProfile getProfile(Player player) {
        return profiles.computeIfAbsent(player.getUniqueId(), uuid -> {
            PlayerProfile profile = cachedProfiles.computeIfAbsent(uuid, ignored -> dataStore.load(uuid, player.getName()));
            profile.setLastKnownName(player.getName());
            return profile;
        });
    }

    public void saveAll() {
        for (PlayerProfile profile : cachedProfiles.values()) {
            dataStore.save(profile);
        }
    }

    public double addXp(Player player, SkillType skillType, double amount, boolean notify) {
        if (amount <= 0D) {
            return 0D;
        }

        return applyXp(getProfile(player), skillType, amount, player, notify);
    }

    public void setLevel(Player player, SkillType skillType, int level) {
        PlayerProfile profile = getProfile(player);
        setLevel(profile, skillType, level);
        saveProfile(profile);
    }

    public PlayerProfile getProfileByName(String playerName) {
        ensureCacheInitialized();
        Player onlinePlayer = Bukkit.getPlayerExact(playerName);
        if (onlinePlayer != null) {
            return getProfile(onlinePlayer);
        }

        for (PlayerProfile profile : cachedProfiles.values()) {
            if (profile.getLastKnownName() != null && profile.getLastKnownName().equalsIgnoreCase(playerName)) {
                return profile;
            }
        }

        return dataStore.loadByLastKnownName(playerName)
                .map(profile -> {
                    cachedProfiles.put(profile.getUniqueId(), profile);
                    return profile;
                })
                .orElse(null);
    }

    public Map<SkillType, Integer> getLevels(Player player) {
        PlayerProfile profile = getProfile(player);
        Map<SkillType, Integer> levels = new EnumMap<>(SkillType.class);
        for (SkillType skillType : SkillType.values()) {
            levels.put(skillType, profile.getProgress(skillType).getLevel());
        }
        return levels;
    }

    public int getLevel(Player player, SkillType skillType) {
        return getProfile(player).getProgress(skillType).getLevel();
    }

    public int getPowerLevel(Player player) {
        return getProfile(player).getPowerLevel();
    }

    public int getPrestige(Player player) {
        return getProfile(player).getPrestige();
    }

    public double getRequiredXp(int level) {
        int normalizedLevel = Math.max(1, level);
        double base = config.getDouble("progression.base-xp", 150D);
        double linear = config.getDouble("progression.linear-per-level", 55D) * normalizedLevel;
        double curve = config.getDouble("progression.curve-factor", 6.5D) * Math.pow(normalizedLevel, 1.28D);
        double milestone = config.getDouble("progression.milestone-factor", 180D) * Math.pow(normalizedLevel / 100D, 2D);
        return base + linear + curve + milestone;
    }

    public int getMaxLevel() {
        return config.getInt("progression.max-level", 15000);
    }

    public double getDamageBonus(Player player, SkillType skillType) {

        // 🔥 Solo combate (espadas + hachas)
        if (skillType != SkillType.ESPADAS && skillType != SkillType.HACHAS) {
            return 0D;
        }

        int level = getProfile(player).getProgress(skillType).getLevel();

        return Math.min(
                config.getDouble("combat.max-damage-bonus", 4D),
                level * config.getDouble("combat.damage-bonus-per-level", 0.02D)
        );
    }

    public double getDoubleDropChance(Player player, SkillType skillType) {
        int level = getProfile(player).getProgress(skillType).getLevel();
        return Math.min(config.getDouble("gathering.max-double-drop-chance", 0.25D), level * config.getDouble("gathering.double-drop-chance-per-level", 0.0015D));
    }

    public List<String> getSkillLines(Player player) {
        PlayerProfile profile = getProfile(player);
        List<String> lines = new ArrayList<>();
        lines.add(color("&6Poder total: &e" + NumberFormatter.format(profile.getPowerLevel())));
        lines.add(color("&dPrestigio: &f" + NumberFormatter.format(profile.getPrestige()) + " &8| &fMultiplicador XP: &a" + XP_FORMAT.format(getPrestigeMultiplier(profile)) + "x"));
        profile.getAllProgress().entrySet().stream()
                .sorted(Comparator.comparing(entry -> entry.getKey().name()))
                .forEach(entry -> {
                    SkillType skillType = entry.getKey();
                    SkillProgress progress = entry.getValue();
                    lines.add(color("&b" + skillType.getDisplayName() + "&7: &fNivel " + NumberFormatter.format(progress.getLevel()) + " &8| &fXP " + XP_FORMAT.format(progress.getXp()) + "/" + XP_FORMAT.format(getRequiredXp(progress.getLevel()))));
                });
        return lines;
    }

    public void saveProfile(Player player) {
        PlayerProfile profile = profiles.get(player.getUniqueId());
        if (profile != null) {
            saveProfile(profile);
        }
    }

    public void saveProfile(PlayerProfile profile) {
        cachedProfiles.put(profile.getUniqueId(), profile);
        dataStore.save(profile);
    }

    public void unloadProfile(Player player) {
        PlayerProfile profile = profiles.remove(player.getUniqueId());
        if (profile != null) {
            saveProfile(profile);
        }
    }

    public boolean shouldRewardCombat(EntityType entityType) {
        return entityType != EntityType.ARMOR_STAND && entityType != EntityType.PLAYER;
    }

    public double applyAcrobatics(Player player, double damage) {
        int level = getLevel(player, SkillType.ACROBACIA);
        double reduction = Math.min(config.getDouble("acrobatics.max-reduction", 4D), level * config.getDouble("acrobatics.damage-reduction-per-level", 0.015D));
        if (damage <= reduction) {
            addXp(player, SkillType.ACROBACIA, config.getDouble("acrobatics.xp-per-safe-fall", 4D), true);
            return 0D;
        }
        addXp(player, SkillType.ACROBACIA, config.getDouble("acrobatics.xp-per-fall", 8D), true);
        return Math.max(0D, damage - reduction);
    }

    public double getFishingTreasureChance(Player player) {
        int level = getLevel(player, SkillType.PESCA);
        return Math.min(config.getDouble("fishing.max-treasure-chance", 0.20D), level * config.getDouble("fishing.treasure-chance-per-level", 0.001D));
    }

    public List<PlayerProfile> getTopProfiles(SkillType skillType, int limit) {
        ensureCacheInitialized();
        return cachedProfiles.values().stream()
                .sorted((left, right) -> Integer.compare(
                        skillType == null ? compareDefault(right) : right.getProgress(skillType).getLevel(),
                        skillType == null ? compareDefault(left) : left.getProgress(skillType).getLevel()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<PlayerProfile> getTopProfilesByPrestige(int limit) {
        ensureCacheInitialized();
        return cachedProfiles.values().stream()
                .sorted((left, right) -> Integer.compare(right.getPrestige(), left.getPrestige()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    public void setPartyService(PartyService partyService) {
        this.partyService = partyService;
    }

    public boolean tryPrestige(Player player) {
        PlayerProfile profile = getProfile(player);
        boolean allMaxed = profile.getAllProgress().values().stream().allMatch(progress -> progress.getLevel() >= getMaxLevel());
        if (!allMaxed) {
            player.sendMessage(color("&cNecesitas todas las skills al nivel maximo para prestigiar."));
            return false;
        }

        profile.setPrestige(profile.getPrestige() + 1);
        profile.getAllProgress().values().forEach(progress -> {
            progress.setLevel(1);
            progress.setXp(0D);
        });
        rewardPrestigeTier(player, profile.getPrestige());
        saveProfile(player);
        player.sendMessage(color("&6[MCMMONahue] &dPrestigiaste. Nuevo prestigio: &f" + profile.getPrestige() + "&d."));
        return true;
    }

    public boolean addXpOffline(String playerName, SkillType skillType, double amount) {
        PlayerProfile profile = getProfileByName(playerName);
        if (profile == null || amount <= 0D) {
            return false;
        }

        applyXp(profile, skillType, amount, null, false);
        saveProfile(profile);
        return true;
    }

    public boolean setLevelOffline(String playerName, SkillType skillType, int level) {
        PlayerProfile profile = getProfileByName(playerName);
        if (profile == null) {
            return false;
        }

        setLevel(profile, skillType, level);
        saveProfile(profile);
        return true;
    }

    private double getPrestigeMultiplier(PlayerProfile profile) {
        double perPrestige = config.getDouble("prestige.xp-multiplier-per-prestige", 0.03D);
        double maxBonus = config.getDouble("prestige.max-bonus", 3D);
        return 1D + Math.min(maxBonus, profile.getPrestige() * perPrestige);
    }

    private void ensureCacheInitialized() {
        if (!cachedProfiles.isEmpty()) {
            return;
        }

        for (PlayerProfile loaded : dataStore.loadAllProfiles()) {
            cachedProfiles.put(loaded.getUniqueId(), loaded);
        }
    }

    private void setLevel(PlayerProfile profile, SkillType skillType, int level) {
        SkillProgress progress = profile.getProgress(skillType);
        progress.setLevel(Math.min(getMaxLevel(), Math.max(1, level)));
        progress.setXp(0D);
    }

    private double applyXp(PlayerProfile profile, SkillType skillType, double amount, Player player, boolean notify) {
        profile.setLastKnownName(resolveProfileName(profile, player));
        amount *= getPrestigeMultiplier(profile);
        if (player != null && partyService != null) {
            amount *= partyService.getXpBonus(player);
        }

        SkillProgress progress = profile.getProgress(skillType);
        int maxLevel = getMaxLevel();
        if (progress.getLevel() >= maxLevel) {
            progress.setLevel(maxLevel);
            progress.setXp(0D);
            if (notify && player != null) {
                player.sendMessage(color("&6[MCMMONahue] &e" + skillType.getDisplayName() + " &aya alcanzo el nivel maximo."));
            }
            return 0D;
        }
        progress.setXp(progress.getXp() + amount);

        int levelsGained = 0;
        while (progress.getLevel() < maxLevel && progress.getXp() >= getRequiredXp(progress.getLevel())) {
            progress.setXp(progress.getXp() - getRequiredXp(progress.getLevel()));
            progress.setLevel(progress.getLevel() + 1);
            levelsGained++;
            if (player != null) {
                rewardMilestone(player, skillType, progress.getLevel());
            }
        }

        if (progress.getLevel() >= maxLevel) {
            progress.setLevel(maxLevel);
            progress.setXp(0D);
        }

        if (notify && player != null) {
            sendXpMessage(player, skillType, amount, progress);
            if (levelsGained > 0) {
                player.sendMessage(color("&6[MCMMONahue] &aSubiste &e" + levelsGained + " &anivel(es) en &b" + skillType.getDisplayName() + "&a. Nivel actual: &e" + progress.getLevel()));
            }
        }

        return amount;
    }

    private String resolveProfileName(PlayerProfile profile, Player player) {
        if (player != null) {
            return player.getName();
        }
        String name = profile.getLastKnownName();
        if (name != null && !name.isBlank()) {
            return name;
        }
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(profile.getUniqueId());
        return offlinePlayer.getName() != null ? offlinePlayer.getName() : profile.getUniqueId().toString();
    }

    private void rewardMilestone(Player player, SkillType skillType, int level) {
        int interval = Math.max(1, config.getInt("milestones.interval", 100));
        if (level % interval != 0) {
            return;
        }

        int orbExp = config.getInt("milestones.reward-orb-exp", 10);

        player.sendMessage(color("&b[Hito] &aAlcanzaste nivel &e" + NumberFormatter.format(level) + " &aen &b" + skillType.getDisplayName() + "&a."));
        ConfigurationSection rewards = config.getConfigurationSection("milestones.items");
        if (rewards != null) {
            for (String materialName : rewards.getKeys(false)) {
                Material material = Material.matchMaterial(materialName);
                int amount = rewards.getInt(materialName, 0);
                if (material != null && amount > 0) {
                    player.getInventory().addItem(new ItemStack(material, amount));
                }
            }
        }
        if (orbExp > 0) {
            player.getWorld().spawn(player.getLocation(), ExperienceOrb.class).setExperience(orbExp);
        }
    }

    private void rewardPrestigeTier(Player player, int prestige) {
        ConfigurationSection section = config.getConfigurationSection("prestige.tier-rewards." + prestige);
        if (section == null) {
            return;
        }

        ConfigurationSection items = section.getConfigurationSection("items");
        if (items != null) {
            for (String materialName : items.getKeys(false)) {
                Material material = Material.matchMaterial(materialName);
                int amount = items.getInt(materialName, 0);
                if (material != null && amount > 0) {
                    player.getInventory().addItem(new ItemStack(material, amount));
                }
            }
        }

        double xp = section.getDouble("bonus-skill-xp", 0D);
        if (xp > 0D) {
            addXp(player, SkillType.MINERIA, xp, true);
        }
    }

    private void sendXpMessage(Player player, SkillType skillType, double amount, SkillProgress progress) {
        String message = "&8[&a+" + XP_FORMAT.format(amount) + " XP&8] &7" + skillType.getDisplayName()
                + " &8- &fNivel " + NumberFormatter.format(progress.getLevel())
                + " &8(&f" + XP_FORMAT.format(progress.getXp()) + "/" + XP_FORMAT.format(getRequiredXp(progress.getLevel())) + "&8)";
        player.sendMessage(color(message));
    }

    private String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input);
    }

    private int compareDefault(PlayerProfile profile) {
        return profile.getPrestige() * 1_000_000 + profile.getPowerLevel();
    }
}
