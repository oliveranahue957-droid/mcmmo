package com.tuplugin.mcmmonahue.listener.skills;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.service.core.AbilityService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

public class CombatAbilityListener implements Listener {

    private final AbilityService service;

    public CombatAbilityListener(AbilityService service) {
        this.service = service;
    }

    @EventHandler
    public void onHit(EntityDamageByEntityEvent event) {

        // =========================
        // 🎯 VALIDAR ATACANTE
        // =========================
        if (!(event.getDamager() instanceof Player player)) return;

        // =========================
        // 🎯 VALIDAR TARGET
        // =========================
        if (!(event.getEntity() instanceof Player target)) return;

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null || item.getType().isAir()) return;

        // =========================
        // 📦 OBTENER HABILIDAD
        // =========================
        AbilityType type = service.getAbility(item);
        if (type == null) return;

        // =========================
        // ⚙ EJECUCIÓN SEGURA
        // =========================
        try {
            service.executeCombatAbility(player, target, type, event);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}