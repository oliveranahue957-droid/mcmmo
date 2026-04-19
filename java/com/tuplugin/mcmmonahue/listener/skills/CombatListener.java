package com.tuplugin.mcmmonahue.listener.skills;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.model.enums.DailyMissionType;
import com.tuplugin.mcmmonahue.model.enums.SkillType;
import com.tuplugin.mcmmonahue.service.core.AbilityService;
import com.tuplugin.mcmmonahue.service.skills.AbilityManager;
import com.tuplugin.mcmmonahue.service.skills.DailyMissionService;
import com.tuplugin.mcmmonahue.service.skills.SkillManager;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

public final class CombatListener implements Listener {

    private final SkillManager skillManager;
    private final AbilityManager abilityManager;
    private final DailyMissionService dailyMissionService;
    private final AbilityService abilityService;
    private final JavaPlugin plugin;

    public CombatListener(SkillManager skillManager,
                          AbilityManager abilityManager,
                          DailyMissionService dailyMissionService,
                          AbilityService abilityService,
                          JavaPlugin plugin) {

        this.skillManager = skillManager;
        this.abilityManager = abilityManager;
        this.dailyMissionService = dailyMissionService;
        this.abilityService = abilityService;
        this.plugin = plugin;
    }

    // =====================================================
    // ⚔ COMBAT CORE
    // =====================================================
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {

        if (!(event.getEntity() instanceof LivingEntity victim)) return;

        Player attacker;
        Entity damager = event.getDamager();
        boolean isArrow = false;
        SkillType skillType;
        ItemStack item;

        // =========================
        // 🏹 ARROWS
        // =========================
        if (damager instanceof AbstractArrow arrow && arrow.getShooter() instanceof Player p) {

            attacker = p;
            skillType = SkillType.ARQUERIA;
            isArrow = true;

            item = attacker.getInventory().getItemInMainHand();

        } else if (damager instanceof Player p) {

            attacker = p;
            item = p.getInventory().getItemInMainHand();

            if (item == null || item.getType().isAir()) return;

            Material mat = item.getType();

            if (mat.name().endsWith("_SWORD")) skillType = SkillType.ESPADAS;
            else if (mat.name().endsWith("_AXE")) skillType = SkillType.HACHAS;
            else return;

        } else {
            return;
        }

        // =========================
        // ⚔️ ABILITIES (PDC 8 SLOTS SYSTEM)
        // =========================
        List<AbilityType> abilities = abilityService.getItemAbilities(item);

        for (AbilityType ability : abilities) {
            abilityManager.handleHit(attacker, abilities, event);
        }

        // =========================
        // 🧠 SKILLS SYSTEM
        // =========================
        double damage = event.getDamage();

        double skillChance = Math.min(30,
                skillManager.getLevel(attacker, skillType) * 0.1
        );

        if (Math.random() * 100 <= skillChance) {

            switch (skillType) {

                case ESPADAS -> {
                    startBleed(victim, 4);
                    damage *= 1.2;
                    attacker.sendMessage("§c⚔ Critical Strike!");
                }

                case HACHAS -> {
                    damage *= 1.35;
                    attacker.sendMessage("§6🪓 Armor Break!");
                }

                case ARQUERIA -> {
                    if (isArrow) {
                        damage *= 1.5;
                        attacker.sendMessage("§a🏹 Piercing Arrow!");
                    }
                }
            }
        }

        // =========================
        // 💥 EXTRA EFFECTS
        // =========================
        handleExtraEffects(attacker, victim, event, damage, isArrow);

        event.setDamage(damage);

        // =========================
        // 📈 XP + MISSIONS
        // =========================
        double baseXp = switch (skillType) {
            case ARQUERIA -> 12D;
            case HACHAS -> 11D;
            default -> 10D;
        };

        skillManager.addXp(attacker, skillType, baseXp, true);
        dailyMissionService.increment(attacker, DailyMissionType.COMBATIR, 1);
    }

    // =========================
    // 💥 EXTRA EFFECTS
    // =========================
    private void handleExtraEffects(Player attacker,
                                    LivingEntity victim,
                                    EntityDamageByEntityEvent event,
                                    double damage,
                                    boolean isArrow) {

        if (victim instanceof Player) {

            double lifesteal = damage * 0.2;

            double maxHealth = attacker.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();

            attacker.setHealth(Math.min(maxHealth, attacker.getHealth() + lifesteal));
        }

        if (isArrow && victim instanceof Player) {

            if (victim.getLocation().getY() + 1.5 < attacker.getLocation().getY()) {
                event.setDamage(damage * 2);
                attacker.sendMessage("§6💀 HEADSHOT!");
            }
        }
    }

    // =========================
    // 🩸 BLEED EFFECT
    // =========================
    private void startBleed(LivingEntity entity, int seconds) {

        new BukkitRunnable() {

            int time = seconds;

            @Override
            public void run() {

                if (time <= 0 || entity.isDead()) {
                    cancel();
                    return;
                }

                entity.damage(1.0);

                entity.getWorld().spawnParticle(
                        org.bukkit.Particle.DAMAGE_INDICATOR,
                        entity.getLocation(),
                        3
                );

                time--;
            }

        }.runTaskTimer(plugin, 0L, 20L);
    }
}