package net.minecraftforge.client.event;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.common.eventhandler.Event;
public class GuiScreenEvent extends Event {
    public GuiScreen gui;
    public static class InitGuiEvent extends GuiScreenEvent {
        public List<GuiButton> buttonList;
        public static class Post extends InitGuiEvent { }
    }
    public static class ActionPerformedEvent extends GuiScreenEvent {
        public GuiButton button;
        public static class Pre extends ActionPerformedEvent { }
    }
}
