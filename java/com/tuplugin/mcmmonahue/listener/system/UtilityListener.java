package com.tuplugin.mcmmonahue.listener.system;

import com.tuplugin.mcmmonahue.model.enums.DailyMissionType;
import com.tuplugin.mcmmonahue.model.enums.SkillType;
import com.tuplugin.mcmmonahue.service.skills.DailyMissionService;
import com.tuplugin.mcmmonahue.service.skills.SkillManager;
import org.bukkit.Material;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;

public final class UtilityListener implements Listener {
    private final SkillManager skillManager;
    private final DailyMissionService dailyMissionService;

    public UtilityListener(SkillManager skillManager, DailyMissionService dailyMissionService) {
        this.skillManager = skillManager;
        this.dailyMissionService = dailyMissionService;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFallDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) {
            return;
        }

        event.setDamage(skillManager.applyAcrobatics(player, event.getDamage()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        Player player = event.getPlayer();
        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH) {
            skillManager.addXp(player, SkillType.PESCA, 12D, true);
            dailyMissionService.increment(player, DailyMissionType.PESCAR, 1);
            if (Math.random() < skillManager.getFishingTreasureChance(player)) {
                ItemStack treasure = new ItemStack(Material.EXPERIENCE_BOTTLE, 2);
                if (event.getCaught() instanceof Item item) {
                    item.getWorld().dropItemNaturally(item.getLocation(), treasure);
                } else if (event.getHook() != null) {
                    FishHook hook = event.getHook();
                    hook.getWorld().dropItemNaturally(hook.getLocation(), treasure);
                }
            }
        }
    }
}
