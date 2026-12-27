package com.example.hw6;

/** Immutable progress snapshot shared by the three fragments. */
public final class WorkState {
    public enum Phase { IDLE, PREPARING, WORKING, FINISHED, CANCELED }
    public final Phase phase;
    public final int progress;
    WorkState(Phase phase, int progress) {
        this.phase = phase;
        this.progress = Math.max(0, Math.min(100, progress));
    }
    public boolean active() { return phase == Phase.PREPARING || phase == Phase.WORKING; }
    public String status() {
        switch (phase) {
            case PREPARING: return "準備中…";
            case WORKING: return "工作中";
            case FINISHED: return "背景工作結束";
            case CANCELED: return "背景工作中斷";
            default: return "Idle";
        }
    }
}
