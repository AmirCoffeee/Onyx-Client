package top.onyxranked.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

public class FlatButton extends GuiButton {

    public FlatButton(int id, int x, int y, int width, int height, String text) {
        super(id, x, y, width, height, text);
    }

    @Override
    public void func_146112_a(Minecraft mc, int mouseX, int mouseY) {
        if (!field_146125_m) {
            return;
        }
        int right = field_146128_h + field_146120_f;
        int bottom = field_146129_i + field_146121_g;
        field_146123_n = mouseX >= field_146128_h && mouseY >= field_146129_i && mouseX < right && mouseY < bottom;
        boolean active = field_146124_l && field_146123_n;
        func_73734_a(field_146128_h, field_146129_i, right, bottom, active ? 0xFFE0475B : 0x50FFFFFF);
        func_73734_a(field_146128_h + 1, field_146129_i + 1, right - 1, bottom - 1, active ? 0xE0401820 : 0xC0101014);
        func_73732_a(mc.field_71466_p, field_146126_j, field_146128_h + field_146120_f / 2, field_146129_i + (field_146121_g - 8) / 2, field_146124_l ? 0xFFFFFF : 0x808080);
        func_146119_b(mc, mouseX, mouseY);
    }
}
