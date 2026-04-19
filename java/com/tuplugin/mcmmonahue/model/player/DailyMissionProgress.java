package com.tuplugin.mcmmonahue.model.player;

public final class DailyMissionProgress {
    private int progress;
    private boolean claimed;

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = Math.max(0, progress);
    }

    public boolean isClaimed() {
        return claimed;
    }

    public void setClaimed(boolean claimed) {
        this.claimed = claimed;
    }
}
