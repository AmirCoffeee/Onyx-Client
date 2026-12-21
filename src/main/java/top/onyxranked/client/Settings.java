package top.onyxranked.client;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Properties;
import net.minecraft.client.Minecraft;

public class Settings {
    public static final int SLOTS = 6;
    public static final int[] KEYS = new int[SLOTS];
    public static final String[] TEXTS = new String[SLOTS];
    public static String skinPath = "CustomSkinLoader/LocalSkin/skins/AmirCoffeee.png";
    public static boolean slim;
    public static boolean culling = true;
    public static boolean borderless = true;
    public static boolean theme = true;
    public static boolean border = true;
    public static boolean background = true;
    public static boolean particles = true;
    public static boolean fullbright = true;
    public static boolean motionBlur;
    public static boolean motionBlurMenus = true;
    public static int motionBlurMode = 2;
    public static int preset;
    public static int motionBlurFrames = 3;
    public static float motionBlurStrength = 0.6F;
    public static int radius = 2;
    public static int accent;
    public static int shade;
    public static int opacity = 1;

    private static File file() {
        return new File(Minecraft.func_71410_x().field_71412_D, "config/novoid.properties");
    }

    public static void load() {
        Properties properties = new Properties();
        if (file().isFile()) {
            try (Reader reader = new InputStreamReader(Files.newInputStream(file().toPath()), StandardCharsets.UTF_8)) {
                properties.load(reader);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        for (int i = 0; i < SLOTS; i++) {
            KEYS[i] = parse(properties.getProperty("key" + i));
            TEXTS[i] = properties.getProperty("text" + i, "");
        }
        skinPath = properties.getProperty("skin", skinPath);
        slim = Boolean.parseBoolean(properties.getProperty("slim", "false"));
        culling = flag(properties, "culling");
        borderless = flag(properties, "borderless");
        theme = flag(properties, "theme");
        border = flag(properties, "border");
        background = flag(properties, "background");
        particles = flag(properties, "particles");
        fullbright = flag(properties, "fullbright");
        motionBlur = flag(properties, "motionBlur");
        motionBlurMenus = flag(properties, "motionBlurMenus");
        motionBlurMode = Math.floorMod(parse(properties.getProperty("motionBlurMode", "2")), 4);
        preset = Math.floorMod(parse(properties.getProperty("preset", "0")), 4);
        motionBlurFrames = Math.min(MotionBlur.MAX_FRAMES, Math.max(1, parse(properties.getProperty("motionBlurFrames", "3"))));
        motionBlurStrength = clamp(parseFloat(properties.getProperty("motionBlurStrength", "0.6")), 0.05F, 0.95F);
        radius = Math.floorMod(parse(properties.getProperty("radius", "2")), 4);
        accent = Math.floorMod(parse(properties.getProperty("accent")), 4);
        shade = Math.floorMod(parse(properties.getProperty("shade")), 4);
        opacity = Math.floorMod(parse(properties.getProperty("opacity", "1")), 3);
    }

    public static void save() {
        Properties properties = new Properties();
        for (int i = 0; i < SLOTS; i++) {
            properties.setProperty("key" + i, String.valueOf(KEYS[i]));
            properties.setProperty("text" + i, TEXTS[i]);
        }
        properties.setProperty("skin", skinPath);
        properties.setProperty("slim", String.valueOf(slim));
        properties.setProperty("culling", String.valueOf(culling));
        properties.setProperty("borderless", String.valueOf(borderless));
        properties.setProperty("theme", String.valueOf(theme));
        properties.setProperty("border", String.valueOf(border));
        properties.setProperty("background", String.valueOf(background));
        properties.setProperty("particles", String.valueOf(particles));
        properties.setProperty("fullbright", String.valueOf(fullbright));
        properties.setProperty("motionBlur", String.valueOf(motionBlur));
        properties.setProperty("motionBlurMenus", String.valueOf(motionBlurMenus));
        properties.setProperty("motionBlurMode", String.valueOf(motionBlurMode));
        properties.setProperty("preset", String.valueOf(preset));
        properties.setProperty("motionBlurFrames", String.valueOf(motionBlurFrames));
        properties.setProperty("motionBlurStrength", String.valueOf(motionBlurStrength));
        properties.setProperty("radius", String.valueOf(radius));
        properties.setProperty("accent", String.valueOf(accent));
        properties.setProperty("shade", String.valueOf(shade));
        properties.setProperty("opacity", String.valueOf(opacity));
        file().getParentFile().mkdirs();
        try (Writer writer = new OutputStreamWriter(Files.newOutputStream(file().toPath()), StandardCharsets.UTF_8)) {
            properties.store(writer, null);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static boolean flag(Properties properties, String name) {
        return Boolean.parseBoolean(properties.getProperty(name, "true"));
    }

    private static int parse(String value) {
        try {
            return value == null ? 0 : Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static float clamp(float value, float low, float high) {
        return value < low ? low : (value > high ? high : value);
    }

    private static float parseFloat(String value) {
        try {
            return value == null ? 0.0F : Float.parseFloat(value);
        } catch (NumberFormatException e) {
            return 0.0F;
        }
    }
}
