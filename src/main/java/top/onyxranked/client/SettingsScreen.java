package top.onyxranked.client;

import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class SettingsScreen extends GuiScreen {
    private final GuiTextField[] texts = new GuiTextField[Settings.SLOTS];
    private final GuiButton[] keys = new GuiButton[Settings.SLOTS];
    private GuiTextField skin;
    private GuiButton slim;
    private GuiButton culling;
    private GuiButton borderless;
    private GuiButton fullbright;
    private GuiButton motionBlur;
    private GuiButton mbMode;
    private GuiButton mbPreset;
    private SliderButton strengthSlider;
    private SliderButton framesSlider;
    private int waiting = -1;
    private int drag = -1;
    private int lastMX;

    @Override
    public void func_73866_w_() {
        Keyboard.enableRepeatEvents(true);
        field_146292_n.clear();
        int left = field_146294_l / 2 - 150;
        for (int i = 0; i < Settings.SLOTS; i++) {
            int y = 24 + i * 22;
            keys[i] = new GuiButton(i, left, y, 70, 20, "");
            field_146292_n.add(keys[i]);
            texts[i] = new GuiTextField(i, field_146289_q, left + 76, y + 2, 224, 16);
            texts[i].func_146203_f(100);
            texts[i].func_146180_a(Settings.TEXTS[i]);
        }
        skin = new GuiTextField(Settings.SLOTS, field_146289_q, left + 36, 166, 264, 16);
        skin.func_146203_f(256);
        skin.func_146180_a(Settings.skinPath);
        slim = new GuiButton(10, left, 190, 96, 20, "");
        culling = new GuiButton(11, left + 100, 190, 96, 20, "");
        borderless = new GuiButton(14, left, 214, 198, 20, "");
        fullbright = new GuiButton(15, left, 238, 198, 20, "");
        motionBlur = new GuiButton(16, left, 280, 96, 20, "");
        mbMode = new GuiButton(17, left + 100, 280, 96, 20, "");
        mbPreset = new GuiButton(22, left + 200, 280, 96, 20, "");
        field_146292_n.add(slim);
        field_146292_n.add(culling);
        field_146292_n.add(borderless);
        field_146292_n.add(fullbright);
        field_146292_n.add(motionBlur);
        field_146292_n.add(mbMode);
        field_146292_n.add(mbPreset);
        field_146292_n.add(new GuiButton(12, left, 360, 96, 20, "THEME"));
        field_146292_n.add(new GuiButton(13, left + 100, 360, 96, 20, "DONE"));
        strengthSlider = new SliderButton(left, 312, 300, 10, "Strength", norm(Settings.motionBlurStrength, 0.05F, 0.95F), 0.05F, 0.95F);
        framesSlider = new SliderButton(left, 340, 300, 10, "Frames", norm(Settings.motionBlurFrames, 1, MotionBlur.MAX_FRAMES), 1, MotionBlur.MAX_FRAMES);
        refresh();
    }

    private static float norm(float v, float min, float max) {
        float t = (v - min) / (max - min);
        return t < 0.0F ? 0.0F : (t > 1.0F ? 1.0F : t);
    }

    private void syncSliders() {
        strengthSlider.set(Settings.motionBlurStrength);
        framesSlider.set(Settings.motionBlurFrames);
    }

    private void refresh() {
        for (int i = 0; i < Settings.SLOTS; i++) {
            int key = Settings.KEYS[i];
            keys[i].field_146126_j = waiting == i ? "PRESS..." : key == 0 ? "NONE" : Keyboard.getKeyName(key);
        }
        slim.field_146126_j = "SLIM: " + (Settings.slim ? "ON" : "OFF");
        culling.field_146126_j = "CULLING: " + (Settings.culling ? "ON" : "OFF");
        borderless.field_146126_j = "BORDERLESS: " + (Settings.borderless ? "ON" : "OFF");
        fullbright.field_146126_j = "FULLBRIGHT: " + (Settings.fullbright ? "ON" : "OFF");
        motionBlur.field_146126_j = "MB: " + (Settings.motionBlur ? "ON" : "OFF");
        mbMode.field_146126_j = "MODE: " + MotionBlur.MODE_NAMES[Settings.motionBlurMode % MotionBlur.MODE_NAMES.length];
        mbPreset.field_146126_j = "PRESET: " + MotionBlur.PRESET_NAMES[Settings.preset % MotionBlur.PRESET_NAMES.length];
    }

    private void sync() {
        for (int i = 0; i < Settings.SLOTS; i++) {
            Settings.TEXTS[i] = texts[i].func_146179_b();
        }
        Settings.skinPath = skin.func_146179_b();
    }

    @Override
    protected void func_146284_a(GuiButton button) throws IOException {
        int id = button.field_146127_k;
        if (id < Settings.SLOTS) {
            waiting = id;
        } else if (id == 10) {
            Settings.slim = !Settings.slim;
        } else if (id == 11) {
            Settings.culling = !Settings.culling;
        } else if (id == 14) {
            Settings.borderless = !Settings.borderless;
        } else if (id == 15) {
            Settings.fullbright = !Settings.fullbright;
        } else if (id == 16) {
            Settings.motionBlur = !Settings.motionBlur;
        } else if (id == 17) {
            Settings.motionBlurMode = (Settings.motionBlurMode + 1) % MotionBlur.MODE_NAMES.length;
        } else if (id == 22) {
            Settings.preset = (Settings.preset + 1) % MotionBlur.PRESET_NAMES.length;
            MotionBlur.applyPreset(Settings.preset);
            syncSliders();
        } else if (id == 12) {
            field_146297_k.func_147108_a(new ThemeScreen());
            return;
        } else if (id == 13) {
            field_146297_k.func_147108_a(null);
            return;
        }
        refresh();
    }

    @Override
    protected void func_73869_a(char typed, int key) throws IOException {
        if (waiting >= 0) {
            if (key != Hotkeys.MENU_KEY) {
                Settings.KEYS[waiting] = key == 1 ? 0 : key;
                waiting = -1;
                refresh();
            }
            return;
        }
        if (key == 1) {
            field_146297_k.func_147108_a(null);
            return;
        }
        for (GuiTextField field : texts) {
            field.func_146201_a(typed, key);
        }
        skin.func_146201_a(typed, key);
        sync();
    }

    @Override
    protected void func_73864_a(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0 && strengthSlider.inside(mouseX, mouseY)) {
            drag = 0;
            strengthSlider.fromMouse(mouseX);
            applySliders();
        } else if (mouseButton == 0 && framesSlider.inside(mouseX, mouseY)) {
            drag = 1;
            framesSlider.fromMouse(mouseX);
            applySliders();
        }
        super.func_73864_a(mouseX, mouseY, mouseButton);
        for (GuiTextField field : texts) {
            field.func_146192_a(mouseX, mouseY, mouseButton);
        }
        skin.func_146192_a(mouseX, mouseY, mouseButton);
    }

    private void applySliders() {
        if (drag == 0) {
            Settings.motionBlurStrength = clamp(strengthSlider.get(), 0.05F, 0.95F);
        } else if (drag == 1) {
            Settings.motionBlurFrames = Math.min(MotionBlur.MAX_FRAMES, Math.max(1, Math.round(framesSlider.get())));
        }
    }

    @Override
    public void func_73876_c() {
        if (drag >= 0 && Mouse.isButtonDown(0)) {
            if (drag == 0) {
                strengthSlider.fromMouse(lastMX);
            } else if (drag == 1) {
                framesSlider.fromMouse(lastMX);
            }
            applySliders();
        } else if (drag >= 0) {
            drag = -1;
        }
        for (GuiTextField field : texts) {
            field.func_146178_a();
        }
        skin.func_146178_a();
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        lastMX = mouseX;
        func_146276_q_();
        func_73732_a(field_146289_q, "NOVOID SETTINGS", field_146294_l / 2, 10, 0xE0475B);
        for (GuiTextField field : texts) {
            field.func_146194_f();
        }
        func_73731_b(field_146289_q, "Skin", field_146294_l / 2 - 150, 160, 0xFFFFFF);
        skin.func_146194_f();
        strengthSlider.draw(field_146289_q, String.format("%.2f", strengthSlider.get()));
        framesSlider.draw(field_146289_q, String.valueOf(Math.round(framesSlider.get())));
        super.func_73863_a(mouseX, mouseY, partialTicks);
    }

    @Override
    public void func_146281_b() {
        Keyboard.enableRepeatEvents(false);
        sync();
        Settings.save();
        Skin.reload();
    }

    @Override
    public boolean func_73868_f() {
        return false;
    }

    private static float clamp(float value, float low, float high) {
        return value < low ? low : (value > high ? high : value);
    }
}
