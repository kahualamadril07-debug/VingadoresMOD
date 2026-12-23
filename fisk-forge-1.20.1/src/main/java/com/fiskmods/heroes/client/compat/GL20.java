package com.fiskmods.heroes.client.compat;

/** Stub fiel da GL20 (shaders) — PORT-PENDENTE(fase 6). */
public class GL20 {
   public static int glCreateShader(int type) { return 0; }
   public static void glShaderSource(int shader, CharSequence string) { }
   public static void glCompileShader(int shader) { }
   public static int glGetShaderi(int shader, int pname) { return 0; }
   public static String glGetShaderInfoLog(int shader, int maxLength) { return ""; }
   public static void glDeleteShader(int shader) { }
   public static int glCreateProgram() { return 0; }
   public static void glAttachShader(int program, int shader) { }
   public static void glLinkProgram(int program) { }
   public static int glGetProgrami(int program, int pname) { return 0; }
   public static String glGetProgramInfoLog(int program, int maxLength) { return ""; }
   public static void glUseProgram(int program) { }
   public static void glDeleteProgram(int program) { }
   public static int glGetUniformLocation(int program, CharSequence name) { return 0; }
   public static void glUniform1i(int location, int v0) { }
   public static void glUniform1f(int location, float v0) { }
   public static void glUniform2f(int location, float v0, float v1) { }
   public static void glUniform3f(int location, float v0, float v1, float v2) { }
   public static void glUniform4f(int location, float v0, float v1, float v2, float v3) { }
   public static void glUniformMatrix4(int location, boolean transpose, java.nio.FloatBuffer value) { }
   public static final int GL_VERTEX_SHADER = 35633;
   public static final int GL_FRAGMENT_SHADER = 35632;
   public static final int GL_COMPILE_STATUS = 35713;
   public static final int GL_LINK_STATUS = 35714;
}
