package top.onyxranked.client;

import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.ImageBufferDownload;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class Skin {
    private static ResourceLocation texture;
    private static boolean loaded;

    public static void reload() {
        loaded = false;
        texture = null;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.func_71410_x();
        if (event.phase != TickEvent.Phase.END || mc.field_71439_g == null || mc.func_147114_u() == null) {
            return;
        }
        if (!loaded) {
            loaded = true;
            load(mc);
        }
        NetworkPlayerInfo info = mc.func_147114_u().func_175102_a(mc.field_71439_g.func_110124_au());
        if (texture == null || info == null) {
            return;
        }
        try {
            set(info, "field_178864_d", true);
            set(info, "field_178865_e", texture);
            set(info, "field_178863_g", Settings.slim ? "slim" : "default");
        } catch (ReflectiveOperationException e) {
            e.printStackTrace();
            texture = null;
        }
    }

    private static void load(Minecraft mc) {
        File file = new File(Settings.skinPath);
        if (!file.isAbsolute()) {
            file = new File(mc.field_71412_D, Settings.skinPath);
        }
        if (!file.isFile()) {
            System.out.println("[novoid] skin not found: " + file.getAbsolutePath());
            return;
        }
        try {
            BufferedImage image = ImageIO.read(file);
            if (image == null) {
                return;
            }
            if (image.getWidth() == 64) {
                image = new ImageBufferDownload().func_78432_a(image);
            }
            texture = mc.func_110434_K().func_110578_a("novoid_skin", new DynamicTexture(image));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void set(NetworkPlayerInfo info, String name, Object value) throws ReflectiveOperationException {
        Field field = NetworkPlayerInfo.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(info, value);
    }
}
