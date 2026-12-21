package top.onyxranked.client;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class Theme {
    private static final int[] ACCENTS = {0xE0475B, 0x3F8CFF, 0x35C26B, 0x9B5CF0};
    private static final int[] SHADES = {0x404868, 0x683038, 0x305840, 0x505050};
    private static final int[] ALPHAS = {0x80, 0xC0, 0xF0};
    private static boolean dirty = true;

    public static void refresh() {
        dirty = true;
    }

    public static int accent() {
        return ACCENTS[Settings.accent];
    }

    public static int shade() {
        return SHADES[Settings.shade];
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !dirty) {
            return;
        }
        dirty = false;
        widgets();
        backdrop();
    }

    private void widgets() {
        ResourceLocation location = new ResourceLocation("textures/gui/widgets.png");
        BufferedImage original = read(location);
        if (original == null) {
            return;
        }
        int size = Math.max(1024, original.getWidth());
        int scale = size / 256;
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.drawImage(original, 0, 0, size, size, null);
        if (Settings.theme) {
            graphics.setComposite(AlphaComposite.Clear);
            graphics.fillRect(0, 46 * scale, 200 * scale, 60 * scale);
            graphics.setComposite(AlphaComposite.SrcOver);
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int alpha = ALPHAS[Settings.opacity];
            Color accent = new Color(accent());
            paint(graphics, scale, 46, new Color(96, 98, 112, 255), new Color(180, 182, 198, alpha));
            paint(graphics, scale, 66, new Color(120, 122, 138, 255), new Color(220, 222, 238, alpha));
            paint(graphics, scale, 86, new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 255), new Color(255, 255, 255, alpha));
        }
        graphics.dispose();
        upload(location, image);
    }

    private void paint(Graphics2D graphics, int scale, int top, Color fill, Color line) {
        int arc = Settings.radius * 4 * scale;
        graphics.setColor(fill);
        graphics.fillRoundRect(0, top * scale, 200 * scale, 20 * scale, arc, arc);
        if (Settings.border) {
            graphics.setStroke(new BasicStroke(scale));
            graphics.setColor(line);
            graphics.drawRoundRect(scale / 2, top * scale + scale / 2, 199 * scale, 19 * scale, arc, arc);
        }
    }

    private void backdrop() {
        ResourceLocation location = new ResourceLocation("textures/gui/options_background.png");
        BufferedImage image = read(location);
        if (image == null) {
            return;
        }
        if (Settings.background) {
            image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();
            graphics.setColor(new Color(shade()));
            graphics.fillRect(0, 0, 16, 16);
            graphics.dispose();
        }
        upload(location, image);
    }

    private BufferedImage read(ResourceLocation location) {
        try (InputStream stream = Minecraft.func_71410_x().func_110442_L().func_110536_a(location).func_110527_b()) {
            return ImageIO.read(stream);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void upload(ResourceLocation location, BufferedImage image) {
        Minecraft mc = Minecraft.func_71410_x();
        mc.func_110434_K().func_147645_c(location);
        mc.func_110434_K().func_110579_a(location, new DynamicTexture(image));
    }
}
