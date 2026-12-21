package top.onyxranked.client;

import java.nio.ByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

public class MotionBlur {
    public static final int MAX_FRAMES = 300;
    public static final String[] MODE_NAMES = {"Shader-Free", "GLSL Shader", "Hybrid", "Velocity"};
    public static final String[] PRESET_NAMES = {"LIGHT", "MEDIUM", "STRONG", "EXTREME"};
    public static final int[][] PRESETS = {{8, 30}, {20, 50}, {80, 80}, {200, 150}};
    private static final int MAX_TAPS = 24;

    private final Minecraft mc = Minecraft.func_71410_x();
    private int currentTex;
    private int accumReadTex;
    private int accumWriteTex;
    private int fboRead;
    private int fboWrite;
    private boolean primed;
    private int lastW = -1;
    private int lastH = -1;
    private boolean supported = true;
    private boolean shaderReady;
    private int program;
    private int uTex;
    private int uVel;
    private int uStr;
    private int uSamp;
    private int uKind;
    private double px;
    private double py;
    private double pz;
    private float vx;
    private float vy;

    private static final String VSH =
        "void main(){ gl_Position = vec4(gl_Vertex.xy * 2.0 - 1.0, 0.0, 1.0); gl_TexCoord[0] = gl_MultiTexCoord0; }";
    private static final String FSH =
        "uniform sampler2D tex; uniform vec2 vel; uniform float str; uniform float samp; uniform int kind;" +
        "void main(){ vec2 uv = gl_TexCoord[0].xy; vec4 base = texture2D(tex, uv);" +
        " vec4 sum = vec4(0.0); float c = 0.0;" +
        " for(int i=0;i<" + MAX_TAPS + ";i++){ if(float(i) >= samp) break;" +
        " float t = (float(i)+1.0)/samp; vec2 o = kind==1 ? (uv-vec2(0.5))*t*str*1.2 : vel*t*str*4.0;" +
        " sum += texture2D(tex, uv + o); c += 1.0; } sum /= max(c,1.0);" +
        " gl_FragColor = vec4(mix(base.rgb, sum.rgb, clamp(str,0.0,1.0)), 1.0); }";

    @SubscribeEvent
    public void onRender(RenderWorldLastEvent event) {
        if (!Settings.motionBlur || !supported || mc.field_71439_g == null) {
            return;
        }
        if (mc.field_71462_r != null && !Settings.motionBlurMenus) {
            return;
        }
        int w = Display.getWidth();
        int h = Display.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        if (currentTex == 0 || w != lastW || h != lastH) {
            setup(w, h);
            lastW = w;
            lastH = h;
        }
        if (currentTex == 0) {
            supported = false;
            return;
        }
        int mode = Settings.motionBlurMode % MODE_NAMES.length;
        if (mode != 0 && !shaderReady) {
            mode = 0;
        }

        int frames = Settings.motionBlurFrames;
        if (frames < 1) {
            frames = 1;
        } else if (frames > MAX_FRAMES) {
            frames = MAX_FRAMES;
        }
        float strength = Settings.motionBlurStrength;
        if (strength < 0.05F) {
            strength = 0.05F;
        } else if (strength > 2.0F) {
            strength = 2.0F;
        }

        computeVelocity();

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, currentTex);
        GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, w, h);

        float k = 1.0F / (float) frames;
        if (mode == 0) {
            k = k / (1.0F + strength * 2.0F);
        }
        if (!primed) {
            k = 1.0F;
            primed = true;
        }

        int prevTex = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int prevFb = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
        int prevProg = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        boolean depth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean tex2d = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);

        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_TEXTURE_2D);

        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, fboWrite);
        GL11.glViewport(0, 0, w, h);
        GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
        setupOrtho();
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, accumReadTex);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        quad();
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, currentTex);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, k);
        quad();

        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, 0);
        GL11.glViewport(0, 0, w, h);
        GL11.glDisable(GL11.GL_BLEND);
        setupOrtho();

        if (mode == 0) {
            drawTex(accumWriteTex);
        } else if (mode == 1) {
            shaderPass(accumWriteTex, 0, vx, vy, strength, MAX_TAPS);
        } else if (mode == 2) {
            shaderPass(accumWriteTex, 0, vx, vy, strength, MAX_TAPS);
            shaderPass(accumWriteTex, 0, vx, vy, strength, MAX_TAPS);
        } else {
            shaderPass(accumWriteTex, 1, vx, vy, strength, MAX_TAPS);
        }

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, prevTex);
        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, prevFb);
        GL20.glUseProgram(prevProg);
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
        if (tex2d) {
            GL11.glEnable(GL11.GL_TEXTURE_2D);
        } else {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
        }

        int t = accumReadTex;
        accumReadTex = accumWriteTex;
        accumWriteTex = t;
        int f = fboRead;
        fboRead = fboWrite;
        fboWrite = f;
    }

    private void drawTex(int tex) {
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        quad();
    }

    private void shaderPass(int tex, int kind, float vX, float vY, float strength, int samples) {
        GL20.glUseProgram(program);
        GL20.glUniform1i(uTex, 0);
        GL20.glUniform2f(uVel, vX, vY);
        GL20.glUniform1f(uStr, strength);
        GL20.glUniform1f(uSamp, Math.max(2, samples));
        GL20.glUniform1i(uKind, kind);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
        quad();
        GL20.glUseProgram(0);
    }

    private void quad() {
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0F, 0.0F);
        GL11.glVertex2f(0.0F, 0.0F);
        GL11.glTexCoord2f(1.0F, 0.0F);
        GL11.glVertex2f(1.0F, 0.0F);
        GL11.glTexCoord2f(1.0F, 1.0F);
        GL11.glVertex2f(1.0F, 1.0F);
        GL11.glTexCoord2f(0.0F, 1.0F);
        GL11.glVertex2f(0.0F, 1.0F);
        GL11.glEnd();
    }

    private void setupOrtho() {
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glLoadIdentity();
        GL11.glOrtho(0.0, 1.0, 0.0, 1.0, -1.0, 1.0);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glLoadIdentity();
    }

    private void computeVelocity() {
        double x = mc.field_71439_g.field_70165_t;
        double y = mc.field_71439_g.field_70163_u;
        double z = mc.field_71439_g.field_70161_v;
        double dx = x - px;
        double dy = y - py;
        double dz = z - pz;
        px = x;
        py = y;
        pz = z;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1e-5) {
            vx *= 0.8F;
            vy *= 0.8F;
            return;
        }
        float s = (float) Math.min(0.06, len * 0.012);
        vx = (float) (dx / len) * s;
        vy = (float) (dz / len) * s;
    }

    public static void applyPreset(int preset) {
        int[] p = PRESETS[((preset % PRESETS.length) + PRESETS.length) % PRESETS.length];
        Settings.motionBlurFrames = p[0];
        Settings.motionBlurStrength = p[1] / 100.0F;
    }

    private void setup(int w, int h) {
        try {
            deleteOld();
            currentTex = GL11.glGenTextures();
            makeTex(currentTex, w, h);
            accumReadTex = GL11.glGenTextures();
            makeTex(accumReadTex, w, h);
            accumWriteTex = GL11.glGenTextures();
            makeTex(accumWriteTex, w, h);
            fboRead = GL30.glGenFramebuffers();
            attach(fboRead, accumReadTex);
            fboWrite = GL30.glGenFramebuffers();
            attach(fboWrite, accumWriteTex);
            if (GL11.glGetError() != GL11.GL_NO_ERROR
                || GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER) != GL30.GL_FRAMEBUFFER_COMPLETE) {
                supported = false;
                deleteOld();
                return;
            }
            if (program == 0) {
                buildShader();
            }
            primed = false;
        } catch (Throwable t) {
            supported = false;
            deleteOld();
        }
    }

    private void makeTex(int tex, int w, int h) {
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, w, h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
    }

    private void attach(int fbo, int tex) {
        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, fbo);
        GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, tex, 0);
    }

    private void deleteOld() {
        if (currentTex != 0) {
            GL11.glDeleteTextures(currentTex);
            currentTex = 0;
        }
        if (accumReadTex != 0) {
            GL11.glDeleteTextures(accumReadTex);
            accumReadTex = 0;
        }
        if (accumWriteTex != 0) {
            GL11.glDeleteTextures(accumWriteTex);
            accumWriteTex = 0;
        }
        if (fboRead != 0) {
            GL30.glDeleteFramebuffers(fboRead);
            fboRead = 0;
        }
        if (fboWrite != 0) {
            GL30.glDeleteFramebuffers(fboWrite);
            fboWrite = 0;
        }
    }

    private void buildShader() {
        try {
            int vs = GL20.glCreateShader(GL20.GL_VERTEX_SHADER);
            GL20.glShaderSource(vs, VSH);
            GL20.glCompileShader(vs);
            int fs = GL20.glCreateShader(GL20.GL_FRAGMENT_SHADER);
            GL20.glShaderSource(fs, FSH);
            GL20.glCompileShader(fs);
            int p = GL20.glCreateProgram();
            GL20.glAttachShader(p, vs);
            GL20.glAttachShader(p, fs);
            GL20.glLinkProgram(p);
            boolean ok = GL20.glGetShaderi(vs, GL20.GL_COMPILE_STATUS) != 0
                && GL20.glGetShaderi(fs, GL20.GL_COMPILE_STATUS) != 0
                && GL20.glGetProgrami(p, GL20.GL_LINK_STATUS) != 0;
            if (ok) {
                program = p;
                uTex = GL20.glGetUniformLocation(program, "tex");
                uVel = GL20.glGetUniformLocation(program, "vel");
                uStr = GL20.glGetUniformLocation(program, "str");
                uSamp = GL20.glGetUniformLocation(program, "samp");
                uKind = GL20.glGetUniformLocation(program, "kind");
                shaderReady = true;
            } else {
                shaderReady = false;
            }
            GL20.glDeleteShader(vs);
            GL20.glDeleteShader(fs);
        } catch (Throwable t) {
            shaderReady = false;
        }
    }
}
