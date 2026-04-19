package com.tuplugin.mcmmonahue.model.enums;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

public enum AbilityType {

    // =========================
    // ⚔️ MELEE
    // =========================
    LIFESTEAL("Lifesteal", SkillCategory.MELEE, AbilityRarity.RARE),
    THOR("Thor", SkillCategory.MELEE, AbilityRarity.EPIC),
    CRITICAL_STRIKE("Critical Strike", SkillCategory.MELEE, AbilityRarity.UNCOMMON),
    BLEEDING("Bleeding", SkillCategory.MELEE, AbilityRarity.COMMON),
    ARMOR_BREAK("Armor Break", SkillCategory.MELEE, AbilityRarity.UNCOMMON),
    IGNITION("Ignition", SkillCategory.MELEE, AbilityRarity.RARE),
    WIND_SLASH("Wind Slash", SkillCategory.MELEE, AbilityRarity.UNCOMMON),
    EXECUTION("Execution", SkillCategory.MELEE, AbilityRarity.LEGENDARY),

    // =========================
    // 🏹 RANGED
    // =========================
    PIERCING_ARROW("Piercing Arrow", SkillCategory.RANGED, AbilityRarity.UNCOMMON),
    EXPLOSIVE_ARROW("Explosive Arrow", SkillCategory.RANGED, AbilityRarity.RARE),
    SLOW_ARROW("Slow Arrow", SkillCategory.RANGED, AbilityRarity.COMMON),
    POISON_ARROW("Poison Arrow", SkillCategory.RANGED, AbilityRarity.UNCOMMON),
    KNOCKBACK_SHOT("Knockback Shot", SkillCategory.RANGED, AbilityRarity.COMMON),
    FIRE_ARROW("Fire Arrow", SkillCategory.RANGED, AbilityRarity.UNCOMMON),
    HEADSHOT_MULTIPLIER("Headshot Multiplier", SkillCategory.RANGED, AbilityRarity.RARE),

    // =========================
    // 🛡 DEFENSIVE
    // =========================
    DAMAGE_REDUCTION("Damage Reduction", SkillCategory.DEFENSIVE, AbilityRarity.COMMON),
    REGENERATION("Regeneration", SkillCategory.DEFENSIVE, AbilityRarity.UNCOMMON),
    BLOCK_SHIELD("Block Shield", SkillCategory.DEFENSIVE, AbilityRarity.UNCOMMON),
    REFLECT_DAMAGE("Reflect Damage", SkillCategory.DEFENSIVE, AbilityRarity.RARE),
    ICE_ARMOR("Ice Armor", SkillCategory.DEFENSIVE, AbilityRarity.RARE),
    DODGE("Dodge", SkillCategory.DEFENSIVE, AbilityRarity.EPIC),
    SECOND_CHANCE("Second Chance", SkillCategory.DEFENSIVE, AbilityRarity.LEGENDARY),

    // =========================
    // 🔮 UTILITY
    // =========================
    SPEED_BOOST("Speed Boost", SkillCategory.UTILITY, AbilityRarity.UNCOMMON),
    ADRENALINE("Adrenaline", SkillCategory.UTILITY, AbilityRarity.RARE),
    XP_MULTIPLIER("XP Multiplier", SkillCategory.UTILITY, AbilityRarity.RARE),

    // =========================
    // 💀 LEGENDARY
    // =========================
    BLACK_HOLE("Black Hole", SkillCategory.LEGENDARY, AbilityRarity.LEGENDARY),
    LIGHTNING_STORM("Lightning Storm", SkillCategory.LEGENDARY, AbilityRarity.LEGENDARY),
    SOUL_DRAIN("Soul Drain", SkillCategory.LEGENDARY, AbilityRarity.LEGENDARY),
    EXPLOSIVE_STRIKE("Explosive Strike", SkillCategory.LEGENDARY, AbilityRarity.LEGENDARY),
    BOSS_MODE("Boss Mode", SkillCategory.LEGENDARY, AbilityRarity.LEGENDARY),
    VAMPIRIC_AURA("Vampiric Aura", SkillCategory.LEGENDARY, AbilityRarity.LEGENDARY),
    RAGE_MODE("Rage Mode", SkillCategory.LEGENDARY, AbilityRarity.LEGENDARY);

    private final String displayName;
    private final SkillCategory category;
    private final AbilityRarity rarity;

    AbilityType(String displayName, SkillCategory category, AbilityRarity rarity) {
        this.displayName = displayName;
        this.category = category;
        this.rarity = rarity;
    }

    // =========================
    // 🎯 GETTERS
    // =========================
    public String getDisplayName() {
        return displayName;
    }

    public SkillCategory getCategory() {
        return category;
    }

    public AbilityRarity getRarity() {
        return rarity;
    }

    public String getId() {
        return name();
    }

    // =========================
    // ⚡ PARSER SEGURO
    // =========================
    public static Optional<AbilityType> from(String input) {
        if (input == null || input.isBlank()) return Optional.empty();

        String normalized = input.trim().toUpperCase(Locale.ROOT);

        return Arrays.stream(values())
                .filter(type -> type.name().equals(normalized))
                .findFirst();
    }

    // =========================
    // ⚡ PARSER DIRECTO
    // =========================
    public static AbilityType fromRaw(String input) {
        return from(input).orElse(null);
    }

    // =========================
    // 🧠 UTILIDAD
    // =========================
    public static boolean exists(String input) {
        return from(input).isPresent();
    }
}