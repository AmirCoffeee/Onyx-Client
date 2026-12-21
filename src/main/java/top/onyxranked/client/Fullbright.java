package top.onyxranked.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class Fullbright {
    private static final float FULLBRIGHT = 10000.0F;
    private static final float NORMAL = 1.0F;

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        GameSettings settings = Minecraft.func_71410_x().field_71474_y;
        if (Settings.fullbright) {
            settings.field_74333_Y = FULLBRIGHT;
        } else if (settings.field_74333_Y > NORMAL) {
            settings.field_74333_Y = NORMAL;
        }
    }
}
