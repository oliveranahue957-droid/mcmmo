package com.tuplugin.mcmmonahue.listener.skills;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.service.skills.AbilityManager;
import org.bukkit.Material;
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

public final class AbilityUseListener implements Listener {

    private final AbilityManager abilityManager;
    private final NamespacedKey key;

    public AbilityUseListener(AbilityManager abilityManager, JavaPlugin plugin) {
        this.abilityManager = abilityManager;
        this.key = new NamespacedKey(plugin, "abilities");
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {

        if (event.getAction() != Action.RIGHT_CLICK_AIR &&
                event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        if (item == null || item.getType().isAir()) return;

        List<String> abilities = getAbilities(item);

        if (!abilities.isEmpty()) {
            for (String abilityName : abilities) {

                try {
                    AbilityType ability = AbilityType.valueOf(abilityName.toUpperCase());
                    abilityManager.activate(player, ability);
                } catch (IllegalArgumentException ignored) {
                    // habilidad inválida, la ignoramos
                }
            }
            return;
        }

        // fallback por tipo de arma
        Material mat = item.getType();

        if (mat.name().endsWith("_SWORD")) {
            abilityManager.activate(player, AbilityType.CRITICAL_STRIKE);
        }
        else if (mat.name().endsWith("_AXE")) {
            abilityManager.activate(player, AbilityType.ARMOR_BREAK);
        }
        else if (mat == Material.BOW) {
            abilityManager.activate(player, AbilityType.PIERCING_ARROW);
        }
    }

    private List<String> getAbilities(ItemStack item) {

        if (!item.hasItemMeta()) return List.of();

        ItemMeta meta = item.getItemMeta();

        String data = meta.getPersistentDataContainer()
                .get(key, PersistentDataType.STRING);

        if (data == null || data.isEmpty()) return List.of();

        return Arrays.asList(data.split(","));
    }
}