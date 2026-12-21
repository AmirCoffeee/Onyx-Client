package top.onyxranked.client;

import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSelectWorld;
import org.lwjgl.opengl.GL11;

public class MainMenu extends GuiScreen {

    @Override
    public void func_73866_w_() {
        int x = field_146294_l / 2 - 80;
        int y = field_146295_m / 2 - 30;
        field_146292_n.add(new GuiButton(1, x, y, 160, 20, "SINGLEPLAYER"));
        field_146292_n.add(new GuiButton(2, x, y + 26, 160, 20, "MULTIPLAYER"));
        field_146292_n.add(new GuiButton(3, x, y + 52, 160, 20, "OPTIONS"));
        field_146292_n.add(new GuiButton(4, x, y + 78, 160, 20, "QUIT"));
    }

    @Override
    protected void func_146284_a(GuiButton button) throws IOException {
        if (button.field_146127_k == 1) {
            field_146297_k.func_147108_a(new GuiSelectWorld(this));
        } else if (button.field_146127_k == 2) {
            field_146297_k.func_147108_a(new GuiMultiplayer(this));
        } else if (button.field_146127_k == 3) {
            field_146297_k.func_147108_a(new GuiOptions(this, field_146297_k.field_71474_y));
        } else if (button.field_146127_k == 4) {
            field_146297_k.func_71400_g();
        }
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        int shade = Theme.shade();
        int top = 0xFF000000 | ((shade >> 2) & 0x3F3F3F);
        func_73733_a(0, 0, field_146294_l, field_146295_m, top, 0xFF0B0D14);
        long time = System.currentTimeMillis() % 100000000L;
        for (int i = 0; Settings.particles && i < 60; i++) {
            int x = (int) ((i * 97L + time / (40 + i % 4 * 15)) % field_146294_l);
            int y = (int) ((i * 53L + time / (30 + i % 5 * 10)) % field_146295_m);
            func_73734_a(x, y, x + 1 + i % 2, y + 1 + i % 2, 0x90FFFFFF);
        }
        int center = field_146294_l / 2;
        func_73734_a(center - 100, field_146295_m / 2 - 90, center + 100, field_146295_m / 2 + 80, 0x60000000);
        GL11.glPushMatrix();
        GL11.glScalef(3.0F, 3.0F, 1.0F);
        func_73732_a(field_146289_q, "MINECRAFT", center / 3, (field_146295_m / 2 - 72) / 3, Theme.accent());
        GL11.glPopMatrix();
        super.func_73863_a(mouseX, mouseY, partialTicks);
    }
}
