package com.icyclient;

/** One HUD element and its saved settings. */
public class Module {
    public boolean enabled = true;
    public boolean background = true;
    public boolean shadow = true;
    /** Position as a fraction of the free screen space (0..1), so it survives resizing. */
    public double x;
    public double y;
    public float scale = 1.0f;
    public int textColor = 0xFFBFEFFF;
    public int backgroundColor = 0x90102A40;

    public transient String id;

    public Module() {
    }

    public Module(String id, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }
}
