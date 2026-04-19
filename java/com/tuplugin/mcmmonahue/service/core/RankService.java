package com.tuplugin.mcmmonahue.service.core;

import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

public final class RankService {
    private final JavaPlugin plugin;

    public RankService(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public String resolveRank(Player player) {
        String externalRank = tryVault(player);
        if (externalRank != null && !externalRank.isBlank()) {
            return externalRank;
        }

        externalRank = tryLuckPerms(player);
        if (externalRank != null && !externalRank.isBlank()) {
            return externalRank;
        }

        ConfigurationSection section = plugin.getConfig().getConfigurationSection("ranks");
        if (section == null) {
            return player.isOp() ? "Admin" : "Jugador";
        }

        Map<String, String> ordered = new LinkedHashMap<>();
        for (String key : section.getKeys(false)) {
            ordered.put(key, section.getString(key, key));
        }

        for (Map.Entry<String, String> entry : ordered.entrySet()) {
            if (player.hasPermission("group." + entry.getKey().toLowerCase())) {
                return entry.getValue();
            }
        }

        return player.isOp() ? section.getString("admin", "Admin") : section.getString("default", "Jugador");
    }

    private String tryVault(Player player) {
        try {
            Class<?> chatClass = Class.forName("net.milkbowl.vault.chat.Chat");
            Object registration = Bukkit.getServicesManager().getRegistration(chatClass);
            if (registration == null) {
                return null;
            }
            Method getProvider = registration.getClass().getMethod("getProvider");
            Object provider = getProvider.invoke(registration);
            if (provider == null) {
                return null;
            }
            Method getPrimaryGroup = chatClass.getMethod("getPrimaryGroup", Player.class);
            Object result = getPrimaryGroup.invoke(provider, player);
            return result == null ? null : String.valueOf(result);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private String tryLuckPerms(Player player) {
        try {
            Class<?> providerClass = Class.forName("net.luckperms.api.LuckPermsProvider");
            Method get = providerClass.getMethod("get");
            Object api = get.invoke(null);
            if (api == null) {
                return null;
            }
            Method getUserManager = api.getClass().getMethod("getUserManager");
            Object userManager = getUserManager.invoke(api);
            Method getUser = userManager.getClass().getMethod("getUser", java.util.UUID.class);
            Object user = getUser.invoke(userManager, player.getUniqueId());
            if (user == null) {
                return null;
            }
            Method getPrimaryGroup = user.getClass().getMethod("getPrimaryGroup");
            Object result = getPrimaryGroup.invoke(user);
            return result == null ? null : String.valueOf(result);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }
}
