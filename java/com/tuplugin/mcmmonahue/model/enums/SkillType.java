package com.tuplugin.mcmmonahue.model.enums;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

public enum SkillType {

    MINERIA("Mineria"),
    TALA("Tala"),
    EXCAVACION("Excavacion"),
    HERBORISTERIA("Herboristeria"),
    ESPADAS("Espadas"),
    HACHAS("Hachas"),
    ARQUERIA("Arqueria"),
    ACROBACIA("Acrobacia"),
    PESCA("Pesca");

    private final String displayName;

    SkillType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Optional<SkillType> fromInput(String input) {
        String normalized = input.trim().toUpperCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(skill -> skill.name().equals(normalized)
                        || skill.displayName.toUpperCase(Locale.ROOT).equals(normalized))
                .findFirst();
    }
}