package org.lwjgl.opengl;

import java.nio.ByteBuffer;

public class GL11 {
    public static final int GL_TEXTURE_2D = 0;
    public static final int GL_RGBA = 0;
    public static final int GL_UNSIGNED_BYTE = 0;
    public static final int GL_LINEAR = 0;
    public static final int GL_CLAMP = 0;
    public static final int GL_TEXTURE_MIN_FILTER = 0;
    public static final int GL_TEXTURE_MAG_FILTER = 0;
    public static final int GL_TEXTURE_WRAP_S = 0;
    public static final int GL_TEXTURE_WRAP_T = 0;
    public static final int GL_BLEND = 0;
    public static final int GL_SRC_ALPHA = 0;
    public static final int GL_ONE_MINUS_SRC_ALPHA = 0;
    public static final int GL_QUADS = 0;
    public static final int GL_MODELVIEW = 0;
    public static final int GL_PROJECTION = 0;
    public static final int GL_DEPTH_TEST = 0;
    public static final int GL_NO_ERROR = 0;
    public static final int GL_TEXTURE_BINDING_2D = 0;

    public static void glPushMatrix() { }
    public static void glPopMatrix() { }
    public static void glScalef(float x, float y, float z) { }
    public static int glGenTextures() { return 0; }
    public static void glDeleteTextures(int texture) { }
    public static void glBindTexture(int target, int texture) { }
    public static void glTexParameteri(int target, int pname, int param) { }
    public static void glTexImage2D(int target, int level, int internalformat, int width, int height, int border, int format, int type, ByteBuffer pixels) { }
    public static void glCopyTexSubImage2D(int target, int level, int xoffset, int yoffset, int x, int y, int width, int height) { }
    public static void glEnable(int cap) { }
    public static void glDisable(int cap) { }
    public static void glBlendFunc(int sfactor, int dfactor) { }
    public static void glColor4f(float r, float g, float b, float a) { }
    public static void glBegin(int mode) { }
    public static void glEnd() { }
    public static void glTexCoord2f(float s, float t) { }
    public static void glVertex2f(float x, float y) { }
    public static void glMatrixMode(int mode) { }
    public static void glLoadIdentity() { }
    public static void glOrtho(double left, double right, double bottom, double top, double zNear, double zFar) { }
    public static int glGetError() { return 0; }
    public static int glGetInteger(int pname) { return 0; }
    public static boolean glIsEnabled(int cap) { return false; }
}
