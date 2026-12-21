package top.onyxranked.client;

import net.minecraft.world.WorldType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod(modid = "novoid", version = "1.0", clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]", acceptableRemoteVersions = "*")
public class NoVoid {

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        Settings.load();
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new Menus());
        MinecraftForge.EVENT_BUS.register(new Hotkeys());
        MinecraftForge.EVENT_BUS.register(new Skin());
        MinecraftForge.EVENT_BUS.register(new Culling());
        MinecraftForge.EVENT_BUS.register(new Borderless());
        MinecraftForge.EVENT_BUS.register(new Theme());
        MinecraftForge.EVENT_BUS.register(new Fullbright());
        MinecraftForge.EVENT_BUS.register(new MotionBlur());
        MinecraftForge.EVENT_BUS.register(new SoundFix());
        MinecraftForge.EVENT_BUS.register(new PauseMenu());
    }

    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        if (event.world.field_72995_K) {
            event.world.func_72912_H().func_76085_a(WorldType.field_77138_c);
        }
    }
}
