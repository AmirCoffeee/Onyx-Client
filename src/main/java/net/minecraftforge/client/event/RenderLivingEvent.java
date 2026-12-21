package net.minecraftforge.client.event;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.common.eventhandler.Event;
public class RenderLivingEvent extends Event {
    public final EntityLivingBase entity = null;
    public static class Pre extends RenderLivingEvent { }
}
