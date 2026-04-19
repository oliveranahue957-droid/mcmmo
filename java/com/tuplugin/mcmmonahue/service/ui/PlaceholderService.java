package com.tuplugin.mcmmonahue.service.ui;

import com.tuplugin.mcmmonahue.model.enums.AbilityType;
import com.tuplugin.mcmmonahue.service.core.RankService;
import com.tuplugin.mcmmonahue.service.skills.AbilityManager;
import com.tuplugin.mcmmonahue.service.skills.SkillManager;
import com.tuplugin.mcmmonahue.service.social.PartyService;
import com.tuplugin.mcmmonahue.util.format.NumberFormatter;
import org.bukkit.entity.Player;

import java.util.LinkedHashMap;
import java.util.Map;

public final class PlaceholderService {

    private final SkillManager skillManager;
    private final AbilityManager abilityManager;
    private final RankService rankService;
    private final PartyService partyService;

    public PlaceholderService(
            SkillManager skillManager,
            AbilityManager abilityManager,
            RankService rankService,
            PartyService partyService
    ) {
        this.skillManager = skillManager;
        this.abilityManager = abilityManager;
        this.rankService = rankService;
        this.partyService = partyService;
    }

    public Map<String, String> resolve(Player player) {

        Map<String, String> placeholders = new LinkedHashMap<>();

        // =========================
        // 📊 SKILLS
        // =========================
        placeholders.put("%mcmmonahue_power%",
                NumberFormatter.format(skillManager.getPowerLevel(player)));

        placeholders.put("%mcmmonahue_prestige%",
                NumberFormatter.format(skillManager.getPrestige(player)));

        placeholders.put("%mcmmonahue_rank%",
                rankService.resolveRank(player));

        placeholders.put("%mcmmonahue_party_bonus%",
                NumberFormatter.format((partyService.getXpBonus(player) - 1D) * 100D));

        // =========================
        // ⚔️ ACTIVE ABILITY
        // =========================
        AbilityType active = abilityManager.getActiveAbility(player);

        String activeName = "Ninguna";

        if (active != null) {
            activeName = active.getDisplayName();
        }

        placeholders.put("%mcmmonahue_active_ability%", activeName);

        return placeholders;
    }
}