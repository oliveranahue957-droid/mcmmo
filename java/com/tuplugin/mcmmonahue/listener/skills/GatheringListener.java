package com.tuplugin.mcmmonahue.listener.skills;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.model.enums.DailyMissionType;
import com.tuplugin.mcmmonahue.model.enums.SkillType;
import com.tuplugin.mcmmonahue.service.skills.AbilityManager;
import com.tuplugin.mcmmonahue.service.skills.DailyMissionService;
import com.tuplugin.mcmmonahue.service.skills.SkillManager;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class GatheringListener implements Listener {

    private final SkillManager skillManager;
    private final AbilityManager abilityManager;
    private final DailyMissionService dailyMissionService;
    private final JavaPlugin plugin;

    public GatheringListener(SkillManager skillManager,
                             AbilityManager abilityManager,
                             DailyMissionService dailyMissionService,
                             JavaPlugin plugin) {

        this.skillManager = skillManager;
        this.abilityManager = abilityManager;
        this.dailyMissionService = dailyMissionService;
        this.plugin = plugin;
    }

    // =====================================================
    // ⛏ BLOCK BREAK
    // =====================================================
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {

        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE) return;

        Block block = event.getBlock();
        ItemStack tool = player.getInventory().getItemInMainHand();

        SkillType skillType = detectSkill(block.getType(), tool.getType());
        if (skillType == null) return;

        triggerSkillAbilities(player, skillType);

        double xp = getXpForBlock(block.getType(), skillType);

        skillManager.addXp(player, skillType, xp, true);
        dailyMissionService.increment(player, DailyMissionType.MINAR, 1);

        tryDoubleDrop(player, block, skillType);
    }

    // =====================================================
    // ⚡ SKILL ABILITIES (FIXED)
    // =====================================================
    private void triggerSkillAbilities(Player player, SkillType skill) {

        double chance = plugin.getConfig().getDouble("skills.skill-chance", 5.0);

        if (Math.random() * 100 > chance) return;

        switch (skill) {

            case TALA -> {
                // sin habilidad asociada por ahora
            }

            case MINERIA -> {
                abilityManager.activate(player, AbilityType.EXPLOSIVE_STRIKE);
            }

            case EXCAVACION -> {
                abilityManager.activate(player, AbilityType.BOSS_MODE);
            }

            case HERBORISTERIA -> {
                abilityManager.activate(player, AbilityType.REGENERATION);
            }

            default -> {}
        }
    }

    // =====================================================
    // 🧠 DETECT SKILL
    // =====================================================
    private SkillType detectSkill(Material material, Material tool) {

        if (Tag.LOGS.isTagged(material) && tool.name().endsWith("_AXE")) {
            return SkillType.TALA;
        }

        if ((Tag.CROPS.isTagged(material)
                || material == Material.SUGAR_CANE
                || material == Material.CACTUS
                || material == Material.NETHER_WART)
                && tool.name().endsWith("_HOE")) {
            return SkillType.HERBORISTERIA;
        }

        if (material.name().endsWith("_ORE") && tool.name().endsWith("_PICKAXE")) {
            return SkillType.MINERIA;
        }

        if ((material == Material.DIRT || material == Material.SAND)
                && tool.name().endsWith("_SHOVEL")) {
            return SkillType.EXCAVACION;
        }

        return null;
    }

    // =====================================================
    // 📊 XP
    // =====================================================
    private double getXpForBlock(Material material, SkillType skillType) {
        return switch (skillType) {
            case MINERIA -> 10;
            case TALA -> 8;
            case EXCAVACION -> 7;
            case HERBORISTERIA -> 6;
            default -> 0;
        };
    }

    // =====================================================
    // 💰 DOUBLE DROP FIX
    // =====================================================
    private void tryDoubleDrop(Player player, Block block, SkillType skillType) {

        double chance = skillManager.getDoubleDropChance(player, skillType);

        if (Math.random() * 100 > chance) return;

        ItemStack tool = player.getInventory().getItemInMainHand();

        block.getDrops(tool).forEach(drop ->
                block.getWorld().dropItemNaturally(block.getLocation(), drop.clone())
        );

        block.getWorld().spawn(block.getLocation(), ExperienceOrb.class)
                .setExperience(3);
    }
}