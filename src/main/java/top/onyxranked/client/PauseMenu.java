package top.onyxranked.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class PauseMenu {
    private static final int LAN = 7;
    private static final int SERVER_LIST = 4700;
    private static final int ROW = 24;
    private NetHandlerPlayClient previous;

    @SubscribeEvent
    public void onInit(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!(event.gui instanceof GuiIngameMenu)) {
            return;
        }
        previous = null;
        GuiButton lan = null;
        for (GuiButton button : event.buttonList) {
            if (button.field_146127_k == LAN) {
                lan = button;
            }
        }
        if (lan == null) {
            return;
        }
        int y = lan.field_146129_i;
        if (Minecraft.func_71410_x().func_71356_B()) {
            for (GuiButton button : event.buttonList) {
                if (button.field_146129_i > y) {
                    button.field_146129_i += ROW;
                }
            }
            y += ROW;
        } else {
            lan.field_146125_m = false;
        }
        event.buttonList.add(new GuiButton(SERVER_LIST, lan.field_146128_h, y, lan.field_146120_f, 20, "Server List"));
    }

    @SubscribeEvent
    public void onClick(GuiScreenEvent.ActionPerformedEvent.Pre event) {
        if (!(event.gui instanceof GuiIngameMenu) || event.button.field_146127_k != SERVER_LIST) {
            return;
        }
        event.setCanceled(true);
        Minecraft mc = Minecraft.func_71410_x();
        previous = mc.func_147114_u();
        mc.func_147108_a(new GuiMultiplayer(event.gui));
    }

    @SubscribeEvent
    public void onOpen(GuiOpenEvent event) {
        if (previous == null) {
            return;
        }
        if (event.gui instanceof GuiConnecting) {
            previous.func_147298_b().func_150718_a(new ChatComponentText("Quitting"));
            previous = null;
        } else if (event.gui == null) {
            previous = null;
        }
    }
}
