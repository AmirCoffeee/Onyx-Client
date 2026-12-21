package net.minecraftforge.fml.common.gameevent;
import net.minecraftforge.fml.common.eventhandler.Event;
public class TickEvent extends Event {
    public enum Phase { START, END }
    public final Phase phase = null;
    public static class ClientTickEvent extends TickEvent { }
}
