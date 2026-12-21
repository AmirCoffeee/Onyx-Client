package top.onyxranked.client;

import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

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
    private GuiButton mbMenus;
    private GuiButton mbStrDown;
    private GuiButton mbStrUp;
    private GuiButton mbFrDown;
    private GuiButton mbFrUp;
    private int waiting = -1;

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
        skin = new GuiTextField(Settings.SLOTS, field_146289_q, left + 36, 162, 264, 16);
        skin.func_146203_f(256);
        skin.func_146180_a(Settings.skinPath);
        slim = new GuiButton(10, left, 184, 96, 20, "");
        culling = new GuiButton(11, left + 102, 184, 96, 20, "");
        borderless = new GuiButton(14, left, 208, 198, 20, "");
        field_146292_n.add(slim);
        field_146292_n.add(culling);
        field_146292_n.add(borderless);
        fullbright = new GuiButton(15, left, 232, 198, 20, "");
        field_146292_n.add(fullbright);
        motionBlur = new GuiButton(16, left, 256, 96, 20, "");
        mbMode = new GuiButton(17, left + 102, 256, 96, 20, "");
        mbMenus = new GuiButton(23, left + 204, 256, 96, 20, "");
        mbStrDown = new GuiButton(18, left, 280, 64, 20, "-");
        mbStrUp = new GuiButton(19, left + 68, 280, 64, 20, "+");
        mbFrDown = new GuiButton(20, left + 136, 280, 64, 20, "-");
        mbFrUp = new GuiButton(21, left + 204, 280, 64, 20, "+");
        field_146292_n.add(motionBlur);
        field_146292_n.add(mbMode);
        field_146292_n.add(mbMenus);
        field_146292_n.add(mbStrDown);
        field_146292_n.add(mbStrUp);
        field_146292_n.add(mbFrDown);
        field_146292_n.add(mbFrUp);
        field_146292_n.add(new GuiButton(12, left + 204, 184, 96, 20, "THEME"));
        field_146292_n.add(new GuiButton(13, left + 204, 208, 96, 20, "DONE"));
        refresh();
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
        motionBlur.field_146126_j = "MOTION BLUR: " + (Settings.motionBlur ? "ON" : "OFF");
        mbMode.field_146126_j = "MB MODE: " + MotionBlur.MODE_NAMES[Settings.motionBlurMode % MotionBlur.MODE_NAMES.length];
        mbMenus.field_146126_j = "MB MENU: " + (Settings.motionBlurMenus ? "ON" : "OFF");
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
            MotionBlur.reset();
        } else if (id == 17) {
            Settings.motionBlurMode = (Settings.motionBlurMode + 1) % MotionBlur.MODE_NAMES.length;
            MotionBlur.applyPreset(Settings.motionBlurMode);
            MotionBlur.reset();
        } else if (id == 23) {
            Settings.motionBlurMenus = !Settings.motionBlurMenus;
        } else if (id == 18) {
            Settings.motionBlurStrength = clamp(Settings.motionBlurStrength - 0.05F, 0.05F, 2.0F);
        } else if (id == 19) {
            Settings.motionBlurStrength = clamp(Settings.motionBlurStrength + 0.05F, 0.05F, 2.0F);
        } else if (id == 20) {
            Settings.motionBlurFrames = Math.min(MotionBlur.MAX_FRAMES, Math.max(1, Settings.motionBlurFrames - 1));
        } else if (id == 21) {
            Settings.motionBlurFrames = Math.min(MotionBlur.MAX_FRAMES, Math.max(1, Settings.motionBlurFrames + 1));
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
        super.func_73864_a(mouseX, mouseY, mouseButton);
        for (GuiTextField field : texts) {
            field.func_146192_a(mouseX, mouseY, mouseButton);
        }
        skin.func_146192_a(mouseX, mouseY, mouseButton);
    }

    @Override
    public void func_73876_c() {
        for (GuiTextField field : texts) {
            field.func_146178_a();
        }
        skin.func_146178_a();
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        func_146276_q_();
        func_73732_a(field_146289_q, "NOVOID SETTINGS", field_146294_l / 2, 10, 0xE0475B);
        for (GuiTextField field : texts) {
            field.func_146194_f();
        }
        func_73731_b(field_146289_q, "Skin", field_146294_l / 2 - 150, 166, 0xFFFFFF);
        skin.func_146194_f();
        func_73731_b(field_146289_q, "Mode " + MotionBlur.MODE_NAMES[Settings.motionBlurMode % MotionBlur.MODE_NAMES.length] + "   Strength " + String.format("%.2f", Settings.motionBlurStrength) + "   Frames " + Settings.motionBlurFrames, field_146294_l / 2, 306, 0xCCCCCC);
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
