package com.tuplugin.mcmmonahue.model.player;

public final class SkillProgress {
    private int level;
    private double xp;

    public SkillProgress(int level, double xp) {
        this.level = Math.max(1, level);
        this.xp = Math.max(0D, xp);
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = Math.max(1, level);
    }

    public double getXp() {
        return xp;
    }

    public void setXp(double xp) {
        this.xp = Math.max(0D, xp);
    }
}
