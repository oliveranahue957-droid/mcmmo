package com.tuplugin.mcmmonahue.registry;

import com.tuplugin.mcmmonahue.ability.Ability;
import com.tuplugin.mcmmonahue.ability.abilities.*;
import com.tuplugin.mcmmonahue.model.enums.AbilityType;

import java.util.EnumMap;
import java.util.Map;

public class AbilityRegistry {

    private static final Map<AbilityType, Ability> map = new EnumMap<>(AbilityType.class);

    public static void register() {

        // =========================
        // ⚔️ MELEE / DAMAGE
        // =========================
        map.put(AbilityType.THOR, ThorAbility.INSTANCE);
        map.put(AbilityType.LIFESTEAL, LifestealAbility.INSTANCE);
        map.put(AbilityType.EXECUTION, ExecutionAbility.INSTANCE);
        map.put(AbilityType.RAGE_MODE, RageModeAbility.INSTANCE);
        map.put(AbilityType.ADRENALINE, AdrenalineAbility.INSTANCE);

        // =========================
        // 🧠 UTILITY / CONTROL
        // =========================
        map.put(AbilityType.IGNITION, IgnitionAbility.INSTANCE);
        map.put(AbilityType.SLOW_ARROW, SlowArrowAbility.INSTANCE);

        // =========================
        // 🛡️ DEFENSIVE
        // =========================
        map.put(AbilityType.DAMAGE_REDUCTION, DamageReductionAbility.INSTANCE);
        map.put(AbilityType.ICE_ARMOR, IceArmorAbility.INSTANCE);

        // =========================
        // 🩸 SUSTAIN
        // =========================
        map.put(AbilityType.VAMPIRIC_AURA, VampiricAuraAbility.INSTANCE);

        // =========================
        // 🩸 DOT / BLEED
        // =========================
        map.put(AbilityType.BLEEDING, BleedingAbility.INSTANCE);

        // =========================
        // ⚡ ELEMENTAL
        // =========================
        map.put(AbilityType.LIGHTNING_STORM, LightningStormAbility.INSTANCE);

        // =========================
        // 🔥 ARCHERY
        // =========================
        map.put(AbilityType.FIRE_ARROW, FireArrowAbility.INSTANCE);
        map.put(AbilityType.EXPLOSIVE_ARROW, ExplosiveArrowAbility.INSTANCE);

        // ❌ NO REGISTRAR SI NO EXISTEN CLASES + ENUM:
        // map.put(AbilityType.HEADSHOT, HeadshotMultiplierAbility.INSTANCE);
        // map.put(AbilityType.PIERCE_ARROW, PiercingArrowAbility.INSTANCE);
        // map.put(AbilityType.REFLECT, ReflectDamageAbility.INSTANCE);
    }

    public static Ability get(AbilityType type) {
        return map.get(type);
    }
}