package com.tuplugin.mcmmonahue.placeholder;

import com.tuplugin.mcmmonahue.MCMMONahuePlugin;
import com.tuplugin.mcmmonahue.service.ui.PlaceholderService;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public final class MCMMONahueExpansion extends PlaceholderExpansion {
    private final MCMMONahuePlugin plugin;
    private final PlaceholderService placeholderService;

    public MCMMONahueExpansion(MCMMONahuePlugin plugin, PlaceholderService placeholderService) {
        this.plugin = plugin;
        this.placeholderService = placeholderService;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "mcmmonahue";
    }

    @Override
    public @NotNull String getAuthor() {
        return String.join(", ", plugin.getDescription().getAuthors());
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null || player.getPlayer() == null) {
            return "";
        }

        Map<String, String> values = placeholderService.resolve(player.getPlayer());
        return values.getOrDefault("%mcmmonahue_" + params.toLowerCase() + "%", "");
    }
}
