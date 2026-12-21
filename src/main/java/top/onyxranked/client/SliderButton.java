package top.onyxranked.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;

public class SliderButton {
    public final int x;
    public final int y;
    public final int w;
    public final int h;
    public final String label;
    public final float min;
    public final float max;
    public float value;

    public SliderButton(int x, int y, int w, int h, String label, float value, float min, float max) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.label = label;
        this.min = min;
        this.max = max;
        this.value = value;
    }

    public float get() {
        return min + (max - min) * value;
    }

    public void set(float v) {
        float t = (v - min) / (max - min);
        value = t < 0.0F ? 0.0F : (t > 1.0F ? 1.0F : t);
    }

    public boolean inside(int mx, int my) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    public void fromMouse(int mx) {
        float t = (float) (mx - x) / (float) w;
        value = t < 0.0F ? 0.0F : (t > 1.0F ? 1.0F : t);
    }

    public void draw(Minecraft mc, String valueText) {
        int kx = (int) (x + value * w);
        Gui.func_73734_a(x, y + h / 2 - 1, x + w, y + h / 2 + 1, 0xFF3A3A3A);
        Gui.func_73734_a(kx - 3, y, kx + 3, y + h, 0xFFE0475B);
        mc.field_146289_q.func_175245_a(label, x, y - 12, 0xFFFFFFFF);
        mc.field_146289_q.func_175245_a(valueText, x + w - 36, y - 12, 0xFFCCCCCC);
    }
}
