package com.nexora.gameauto.automatch;

public class AutoMatchPosition {
    private final int slotNumber;
    private String name;
    private float x;
    private float y;
    private boolean saved;

    public AutoMatchPosition(int slotNumber) {
        this.slotNumber = slotNumber;
        this.name = "";
        this.x = 0.5f;
        this.y = 0.5f;
        this.saved = false;
    }

    public int getSlotNumber() { return slotNumber; }
    public String getName() { return name; }
    public float getX() { return x; }
    public float getY() { return y; }
    public boolean isSaved() { return saved; }

    public void setName(String name) {
        this.name = name == null ? "" : name.trim();
    }

    public void setX(float x) {
        this.x = Math.max(0f, Math.min(1f, x));
    }

    public void setY(float y) {
        this.y = Math.max(0f, Math.min(1f, y));
    }

    public void setSaved(boolean saved) {
        this.saved = saved;
    }
}
