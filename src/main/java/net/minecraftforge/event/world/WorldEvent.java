package net.minecraftforge.event.world;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.Event;
public class WorldEvent extends Event {
    public final World world = null;
    public static class Load extends WorldEvent { }
}
