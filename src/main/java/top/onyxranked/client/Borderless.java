package top.onyxranked.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.LWJGLException;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;

public class Borderless {
    private boolean active;

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.func_71410_x();
        if (Settings.borderless && mc.func_71372_G()) {
            mc.func_71352_k();
            active = false;
        }
        if (Settings.borderless != active) {
            active = Settings.borderless;
            apply(mc, active);
        }
    }

    private void apply(Minecraft mc, boolean borderless) {
        try {
            System.setProperty("org.lwjgl.opengl.Window.undecorated", String.valueOf(borderless));
            DisplayMode mode = borderless ? Display.getDesktopDisplayMode() : new DisplayMode(854, 480);
            Display.setDisplayMode(mode);
            Display.setResizable(!borderless);
            if (borderless) {
                Display.setLocation(0, 0);
            } else {
                Display.setLocation(-1, -1);
            }
            mc.func_71370_a(mode.getWidth(), mode.getHeight());
        } catch (LWJGLException e) {
            e.printStackTrace();
        }
    }
}
