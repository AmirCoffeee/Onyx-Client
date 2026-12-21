package top.onyxranked.client;

import java.nio.ByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

public class MotionBlur {
    static final String[] MODE_NAMES = {"LIGHT", "MEDIUM", "STRONG", "EXTREME"};
    static final int[][] PRESETS = {
        {1, 35},
        {2, 45},
        {3, 60},
        {4, 75}
    };
    private static final int MAX = 4;

    private int[] textures;
    private int write;
    private int written;
    private int lastW = -1;
    private int lastH = -1;
    private boolean supported = true;

    @SubscribeEvent
    public void onRender(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.func_71410_x();
        if (!Settings.motionBlur || !supported || mc.field_71462_r != null || mc.field_71439_g == null) {
            return;
        }
        int w = Display.getWidth();
        int h = Display.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        if (textures == null || w != lastW || h != lastH) {
            setup(w, h);
            lastW = w;
            lastH = h;
            written = 0;
            write = 0;
        }
        if (textures == null) {
            supported = false;
            return;
        }

        int frames = Settings.motionBlurFrames;
        if (frames < 1) {
            frames = 1;
        } else if (frames > MAX) {
            frames = MAX;
        }
        float strength = Settings.motionBlurStrength;
        if (strength < 0.05F) {
            strength = 0.05F;
        } else if (strength > 0.95F) {
            strength = 0.95F;
        }

        int cur = write;
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textures[cur]);
        GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, w, h);

        int prevBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        boolean depth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);

        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glOrtho(0.0, w, 0.0, h, -1.0, 1.0);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();

        for (int k = 1; k <= frames; k++) {
            if (k > written) {
                break;
            }
            int idx = (cur - k + MAX) % MAX;
            float a = strength * (1.0F - (float) k / (frames + 1));
            if (a <= 0.0F) {
                continue;
            }
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, textures[idx]);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, a);
            GL11.glBegin(GL11.GL_QUADS);
            GL11.glTexCoord2f(0.0F, 0.0F);
            GL11.glVertex2f(0.0F, 0.0F);
            GL11.glTexCoord2f(1.0F, 0.0F);
            GL11.glVertex2f((float) w, 0.0F);
            GL11.glTexCoord2f(1.0F, 1.0F);
            GL11.glVertex2f((float) w, (float) h);
            GL11.glTexCoord2f(0.0F, 1.0F);
            GL11.glVertex2f(0.0F, (float) h);
            GL11.glEnd();
        }

        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        if (depth) {
            GL11.glEnable(GL11.GL_DEPTH_TEST);
        } else {
            GL11.glDisable(GL11.GL_DEPTH_TEST);
        }
        if (blend) {
            GL11.glEnable(GL11.GL_BLEND);
        } else {
            GL11.glDisable(GL11.GL_BLEND);
        }
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, prevBinding);

        written = written < MAX ? written + 1 : MAX;
        write = (cur + 1) % MAX;
    }

    public static void applyPreset(int mode) {
        int[] p = PRESETS[((mode % PRESETS.length) + PRESETS.length) % PRESETS.length];
        Settings.motionBlurFrames = p[0];
        Settings.motionBlurStrength = p[1] / 100.0F;
    }

    private void setup(int w, int h) {
        try {
            textures = new int[MAX];
            for (int i = 0; i < MAX; i++) {
                textures[i] = GL11.glGenTextures();
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, textures[i]);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP);
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, w, h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
            }
            if (GL11.glGetError() != GL11.GL_NO_ERROR) {
                supported = false;
                textures = null;
            }
        } catch (Throwable t) {
            supported = false;
            textures = null;
        }
    }
}
