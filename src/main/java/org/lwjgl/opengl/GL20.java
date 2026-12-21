package org.lwjgl.opengl;

public class GL20 {
    public static final int GL_VERTEX_SHADER = 0;
    public static final int GL_FRAGMENT_SHADER = 0;
    public static final int GL_COMPILE_STATUS = 0;
    public static final int GL_LINK_STATUS = 0;

    public static int glCreateShader(int type) { return 0; }
    public static void glShaderSource(int shader, CharSequence source) { }
    public static void glCompileShader(int shader) { }
    public static int glGetShaderi(int shader, int pname) { return 0; }
    public static String glGetShaderInfoLog(int shader) { return ""; }
    public static int glCreateProgram() { return 0; }
    public static void glAttachShader(int program, int shader) { }
    public static void glLinkProgram(int program) { }
    public static int glGetProgrami(int program, int pname) { return 0; }
    public static String glGetProgramInfoLog(int program) { return ""; }
    public static void glUseProgram(int program) { }
    public static void glDeleteShader(int shader) { }
    public static void glDeleteProgram(int program) { }
    public static int glGetUniformLocation(int program, String name) { return 0; }
    public static void glUniform1i(int location, int v) { }
    public static void glUniform1f(int location, float v) { }
    public static void glUniform2f(int location, float x, float y) { }
}
