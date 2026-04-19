package com.tuplugin.mcmmonahue.listener.skills;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.service.skills.AbilityManager;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;

public final class RightClickAbilityListener implements Listener {

    private final AbilityManager abilityManager;
    private final JavaPlugin plugin;

    public RightClickAbilityListener(AbilityManager abilityManager, JavaPlugin plugin) {
        this.abilityManager = abilityManager;
        this.plugin = plugin;
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {

        Action action = event.getAction();

        if (action != Action.RIGHT_CLICK_AIR &&
                action != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return;

        List<String> abilities = getAbilities(item);
        if (abilities.isEmpty()) return;

        for (String raw : abilities) {

            if (raw == null || raw.isBlank()) continue;

            // =========================
            // ✅ SAFE PARSE (MEJORADO)
            // =========================
            AbilityType type = AbilityType.from(raw).orElse(null);
            if (type == null) continue;

            // =========================
            // ⚡ ACTIVAR ABILITY
            // =========================
            boolean activated = abilityManager.activate(player, type);

            if (activated) {
                player.sendMessage("§a⚡ Activaste: §e" + type.getDisplayName());
                return;
            }
        }
    }

    // =====================================================
    // 📦 LEER ABILITIES DEL ITEM
    // =====================================================
    private List<String> getAbilities(ItemStack item) {

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return List.of();

        NamespacedKey key = new NamespacedKey(plugin, "item_abilities");

        String data = meta.getPersistentDataContainer()
                .get(key, PersistentDataType.STRING);

        if (data == null || data.isBlank()) return List.of();

        return Arrays.stream(data.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}