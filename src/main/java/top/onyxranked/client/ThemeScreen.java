package top.onyxranked.client;

import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class ThemeScreen extends GuiScreen {
    private static final String[] RADII = {"NONE", "SMALL", "MEDIUM", "LARGE"};
    private static final String[] ACCENTS = {"RED", "BLUE", "GREEN", "PURPLE"};
    private static final String[] SHADES = {"NIGHT", "RED", "GREEN", "GRAY"};
    private static final String[] OPACITIES = {"LOW", "MEDIUM", "HIGH"};

    @Override
    public void func_73866_w_() {
        field_146292_n.clear();
        int x = field_146294_l / 2 - 155;
        int y = 40;
        String[] labels = {
                "THEME: " + state(Settings.theme),
                "BORDER: " + state(Settings.border),
                "CORNERS: " + RADII[Settings.radius],
                "COLOR: " + ACCENTS[Settings.accent],
                "OPACITY: " + OPACITIES[Settings.opacity],
                "BACKGROUND: " + state(Settings.background),
                "BG COLOR: " + SHADES[Settings.shade],
                "PARTICLES: " + state(Settings.particles)
        };
        for (int i = 0; i < labels.length; i++) {
            field_146292_n.add(new GuiButton(i, x + i % 2 * 160, y + i / 2 * 24, 150, 20, labels[i]));
        }
        field_146292_n.add(new GuiButton(8, field_146294_l / 2 - 75, y + 110, 150, 20, "DONE"));
    }

    private static String state(boolean value) {
        return value ? "ON" : "OFF";
    }

    @Override
    protected void func_146284_a(GuiButton button) throws IOException {
        int id = button.field_146127_k;
        if (id == 0) {
            Settings.theme = !Settings.theme;
        } else if (id == 1) {
            Settings.border = !Settings.border;
        } else if (id == 2) {
            Settings.radius = (Settings.radius + 1) % RADII.length;
        } else if (id == 3) {
            Settings.accent = (Settings.accent + 1) % ACCENTS.length;
        } else if (id == 4) {
            Settings.opacity = (Settings.opacity + 1) % OPACITIES.length;
        } else if (id == 5) {
            Settings.background = !Settings.background;
        } else if (id == 6) {
            Settings.shade = (Settings.shade + 1) % SHADES.length;
        } else if (id == 7) {
            Settings.particles = !Settings.particles;
        } else {
            field_146297_k.func_147108_a(new SettingsScreen());
            return;
        }
        Theme.refresh();
        func_73866_w_();
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        func_146276_q_();
        func_73732_a(field_146289_q, "THEME", field_146294_l / 2, 18, 0xFFFFFF);
        super.func_73863_a(mouseX, mouseY, partialTicks);
    }

    @Override
    public void func_146281_b() {
        Settings.save();
    }

    @Override
    public boolean func_73868_f() {
        return false;
    }
}
