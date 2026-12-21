package top.onyxranked.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

public class Hotkeys {
    public static final int MENU_KEY = 37;

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71439_g == null || mc.field_71462_r != null || !Keyboard.getEventKeyState() || Keyboard.isRepeatEvent()) {
            return;
        }
        int key = Keyboard.getEventKey();
        if (key == MENU_KEY) {
            mc.func_147108_a(new SettingsScreen());
            return;
        }
        for (int i = 0; i < Settings.SLOTS; i++) {
            if (key != 0 && Settings.KEYS[i] == key && !Settings.TEXTS[i].trim().isEmpty()) {
                mc.field_71439_g.func_71165_d(Settings.TEXTS[i].trim());
            }
        }
    }
}
