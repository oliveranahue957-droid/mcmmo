package com.tuplugin.mcmmonahue.model.enums;

import org.bukkit.ChatColor;

import java.util.concurrent.ThreadLocalRandom;

public enum BookRarity {

    COMMON(60, ChatColor.WHITE, 60, 90),
    RARE(25, ChatColor.GREEN, 40, 70),
    EPIC(12, ChatColor.LIGHT_PURPLE, 20, 50),
    LEGENDARY(3, ChatColor.GOLD, 5, 25);

    private final int weight;
    private final ChatColor color;

    // 🎯 NUEVO: rangos de chance para tu sistema de libros
    private final int minChance;
    private final int maxChance;

    BookRarity(int weight, ChatColor color, int minChance, int maxChance) {
        this.weight = weight;
        this.color = color;
        this.minChance = minChance;
        this.maxChance = maxChance;
    }

    // =========================
    // 🎯 GETTERS
    // =========================
    public int getWeight() {
        return weight;
    }

    public ChatColor getColor() {
        return color;
    }

    public int getMinChance() {
        return minChance;
    }

    public int getMaxChance() {
        return maxChance;
    }

    public String getDisplay() {
        return color + name();
    }

    // =========================
    // 🎲 WEIGHTED RANDOM (PRO)
    // =========================
    public static BookRarity roll() {

        int total = 0;

        for (BookRarity rarity : values()) {
            total += rarity.weight;
        }

        int random = ThreadLocalRandom.current().nextInt(total);

        int current = 0;

        for (BookRarity rarity : values()) {
            current += rarity.weight;

            if (random < current) {
                return rarity;
            }
        }

        return COMMON;
    }

    // =========================
    // 🔄 SAFE PARSER
    // =========================
    public static BookRarity fromString(String value) {

        if (value == null) return COMMON;

        try {
            return BookRarity.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return COMMON;
        }
    }
}