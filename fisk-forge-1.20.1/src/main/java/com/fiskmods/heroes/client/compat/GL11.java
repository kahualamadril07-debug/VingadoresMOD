package com.fiskmods.heroes.client.compat;

/**
 * Stub fiel da API GL11 (org.lwjgl.opengl, 1.7.10/LWJGL2). O LWJGL3 do 1.20.1
 * removeu o pipeline fixo; aqui os metodos existem com a mesma assinatura e
 * corpo no-op. PORT-PENDENTE(fase 6): implementar sobre PoseStack/BufferBuilder.
 */
public class GL11 {
   // constantes usadas pelo mod
   public static final int GL_TEXTURE_2D = 3553;
   public static final int GL_BLEND = 3042;
   public static final int GL_ALPHA_TEST = 3008;
   public static final int GL_DEPTH_TEST = 2929;
   public static final int GL_CULL_FACE = 2884;
   public static final int GL_LIGHTING = 2896;
   public static final int GL_LIGHT0 = 16384;
   public static final int GL_LIGHT1 = 16385;
   public static final int GL_COLOR_MATERIAL = 2903;
   public static final int GL_NORMALIZE = 2977;
   public static final int GL_RESCALE_NORMAL = 32826;
   public static final int GL_SCISSOR_TEST = 3089;
   public static final int GL_STENCIL_TEST = 2960;
   public static final int GL_FOG = 2912;
   public static final int GL_LINE_SMOOTH = 2848;
   public static final int GL_POINT_SMOOTH = 2832;
   public static final int GL_POLYGON_OFFSET_FILL = 32823;
   public static final int GL_COLOR_BUFFER_BIT = 16384;
   public static final int GL_DEPTH_BUFFER_BIT = 256;
   public static final int GL_STENCIL_BUFFER_BIT = 1024;
   public static final int GL_MODELVIEW = 5888;
   public static final int GL_PROJECTION = 5889;
   public static final int GL_MODELVIEW_MATRIX = 2982;
   public static final int GL_PROJECTION_MATRIX = 2983;
   public static final int GL_SRC_ALPHA = 770;
   public static final int GL_ONE_MINUS_SRC_ALPHA = 771;
   public static final int GL_ONE = 1;
   public static final int GL_ZERO = 0;
   public static final int GL_DST_COLOR = 774;
   public static final int GL_SRC_COLOR = 768;
   public static final int GL_LEQUAL = 515;
   public static final int GL_GEQUAL = 518;
   public static final int GL_LESS = 513;
   public static final int GL_ALWAYS = 519;
   public static final int GL_EQUAL = 514;
   public static final int GL_FRONT = 1028;
   public static final int GL_BACK = 1029;
   public static final int GL_FRONT_AND_BACK = 1032;
   public static final int GL_COMPILE = 4864;
   public static final int GL_COMPILE_AND_EXECUTE = 4865;
   public static final int GL_SMOOTH = 7425;
   public static final int GL_FLAT = 7424;
   public static final int GL_LINES = 1;
   public static final int GL_LINE_STRIP = 3;
   public static final int GL_TRIANGLES = 4;
   public static final int GL_TRIANGLE_STRIP = 5;
   public static final int GL_TRIANGLE_FAN = 6;
   public static final int GL_QUADS = 7;
   public static final int GL_QUAD_STRIP = 8;
   public static final int GL_POLYGON = 9;
   public static final int GL_BYTE = 5120;
   public static final int GL_UNSIGNED_BYTE = 5121;
   public static final int GL_SHORT = 5122;
   public static final int GL_UNSIGNED_SHORT = 5123;
   public static final int GL_INT = 5124;
   public static final int GL_UNSIGNED_INT = 5125;
   public static final int GL_FLOAT = 5126;
   public static final int GL_DOUBLE = 5130;
   public static final int GL_RGBA = 6408;
   public static final int GL_RGB = 6407;
   public static final int GL_ALPHA = 6406;
   public static final int GL_TEXTURE_WRAP_S = 10242;
   public static final int GL_TEXTURE_WRAP_T = 10243;
   public static final int GL_TEXTURE_MIN_FILTER = 10241;
   public static final int GL_TEXTURE_MAG_FILTER = 10240;
   public static final int GL_LINEAR = 9729;
   public static final int GL_NEAREST = 9728;
   public static final int GL_REPEAT = 10497;
   public static final int GL_CLAMP = 10496;
   public static final int GL_TEXTURE_GEN_S = 3168;
   public static final int GL_TEXTURE_GEN_T = 3169;
   public static final int GL_S = 2002;
   public static final int GL_T = 2003;
   public static final int GL_R = 2004;
   public static final int GL_Q = 2005;
   public static final int GL_EYE_LINEAR = 9216;
   public static final int GL_OBJECT_LINEAR = 9217;
   public static final int GL_OBJECT_PLANE = 9473;
   public static final int GL_EYE_PLANE = 9474;
   public static final int GL_EMISSION = 5632;
   public static final int GL_AMBIENT = 4608;
   public static final int GL_DIFFUSE = 4609;
   public static final int GL_SPECULAR = 4610;
   public static final int GL_SHININESS = 5633;
   public static final int GL_AMBIENT_AND_DIFFUSE = 5634;
   public static final int GL_POSITION = 4611;
   public static final int GL_SPOT_DIRECTION = 4612;
   public static final int GL_SPOT_EXPONENT = 4613;
   public static final int GL_SPOT_CUTOFF = 4614;
   public static final int GL_CONSTANT_ATTENUATION = 4615;
   public static final int GL_LINEAR_ATTENUATION = 4616;
   public static final int GL_QUADRATIC_ATTENUATION = 4617;
   public static final int GL_FOG_MODE = 2916;
   public static final int GL_FOG_DENSITY = 2914;
   public static final int GL_FOG_START = 2915;
   public static final int GL_FOG_END = 2916;
   public static final int GL_FOG_COLOR = 2918;
   public static final int GL_FOG_HINT = 3156;
   public static final int GL_LINEAR_MIPMAP_LINEAR = 9987;
   public static final int GL_UNPACK_ALIGNMENT = 3317;
   public static final int GL_PACK_ALIGNMENT = 3333;
   public static final int GL_TEXTURE_ENV = 8960;
   public static final int GL_TEXTURE_ENV_MODE = 8704;
   public static final int GL_MODULATE = 8448;
   public static final int GL_DECAL = 8449;
   public static final int GL_REPLACE = 7681;
   public static final int GL_ADD = 260;
   public static final int GL_SRC_ALPHA_SATURATE = 776;
   public static final int GL_DST_ALPHA = 772;
   public static final int GL_ONE_MINUS_DST_ALPHA = 773;
   public static final int GL_LIGHT_MODEL_AMBIENT = 2899;
   public static final int GL_LIGHT_MODEL_TWO_SIDE = 2898;
   public static final int GL_SHADE_MODEL = 2900;
   public static final int GL_CURRENT_COLOR = 2816;
   public static final int GL_CURRENT_NORMAL = 2812;
   public static final int GL_CURRENT_TEXTURE_COORDS = 2814;
   public static final int GL_VERTEX_ARRAY = 32884;
   public static final int GL_COLOR_ARRAY = 32886;
   public static final int GL_TEXTURE_COORD_ARRAY = 32888;
   public static final int GL_NORMAL_ARRAY = 32885;

   // ---- metodos (no-op ate a fase 6) ----
   public static void glTranslatef(float x, float y, float z) { }
   public static void glTranslated(double x, double y, double z) { }
   public static void glRotatef(float angle, float x, float y, float z) { }
   public static void glRotated(double angle, double x, double y, double z) { }
   public static void glScalef(float x, float y, float z) { }
   public static void glScaled(double x, double y, double z) { }
   public static void glPushMatrix() { }
   public static void glPopMatrix() { }
   public static void glEnable(int cap) { }
   public static void glDisable(int cap) { }
   public static void glColor4f(float r, float g, float b, float a) { }
   public static void glColor4d(double r, double g, double b, double a) { }
   public static void glColor3f(float r, float g, float b) { }
   public static void glColor3d(double r, double g, double b) { }
   public static void glColor4ub(byte r, byte g, byte b, byte a) { }
   public static void glColor3ub(byte r, byte g, byte b) { }
   public static void glColorMask(boolean r, boolean g, boolean b, boolean a) { }
   public static void glBlendFunc(int src, int dst) { }
   public static void glDepthMask(boolean flag) { }
   public static void glDepthFunc(int func) { }
   public static void glShadeModel(int mode) { }
   public static void glAlphaFunc(int func, float ref) { }
   public static void glMatrixMode(int mode) { }
   public static void glLoadIdentity() { }
   public static void glLineWidth(float width) { }
   public static void glNormal3f(float x, float y, float z) { }
   public static void glNormal3b(byte x, byte y, byte z) { }
   public static void glVertex2f(float x, float y) { }
   public static void glVertex2i(int x, int y) { }
   public static void glVertex3f(float x, float y, float z) { }
   public static void glVertex3d(double x, double y, double z) { }
   public static void glTexCoord2f(float u, float v) { }
   public static void glBegin(int mode) { }
   public static void glEnd() { }
   public static void glCallList(int list) { }
   public static int glGenLists(int range) { return 0; }
   public static void glNewList(int list, int mode) { }
   public static void glEndList() { }
   public static void glDeleteLists(int list, int range) { }
   public static void glBindTexture(int target, int texture) { }
   public static int glGetInteger(int pname) { return 0; }
   public static boolean glGetBoolean(int pname) { return false; }
   public static float glGetFloat(int pname) { return 0.0F; }
   public static double glGetDouble(int pname) { return 0.0; }
   public static void glViewport(int x, int y, int w, int h) { }
   public static void glScissor(int x, int y, int w, int h) { }
   public static void glOrtho(double l, double r, double b, double t, double n, double f) { }
   public static void glClear(int mask) { }
   public static void glClearColor(float r, float g, float b, float a) { }
   public static void glClearDepth(double depth) { }
   public static void glClipPlane(int plane, java.nio.DoubleBuffer equation) { }
   public static void glFogi(int pname, int param) { }
   public static void glFogf(int pname, float param) { }
   public static void glFog(int pname, java.nio.FloatBuffer params) { }
   public static void glLightf(int light, int pname, float param) { }
   public static void glLight(int light, int pname, java.nio.FloatBuffer params) { }
   public static void glLightModelf(int pname, float param) { }
   public static void glLightModel(int pname, java.nio.FloatBuffer params) { }
   public static void glMaterialf(int face, int pname, float param) { }
   public static void glMaterial(int face, int pname, java.nio.FloatBuffer params) { }
   public static void glTexParameteri(int target, int pname, int param) { }
   public static void glTexParameterf(int target, int pname, float param) { }
   public static void glTexGeni(int coord, int pname, int param) { }
   public static void glHint(int target, int mode) { }
   public static void glLineStipple(int factor, short pattern) { }
   public static void glPointSize(float size) { }
   public static void glPolygonMode(int face, int mode) { }
   public static void glPolygonOffset(float factor, float units) { }
   public static void glMultMatrix(java.nio.FloatBuffer m) { }
   public static void glLoadMatrix(java.nio.FloatBuffer m) { }
   public static void glGetFloatv(int pname, java.nio.FloatBuffer params) { }
   public static void glGetInteger(int pname, java.nio.IntBuffer params) { }
   public static void glReadPixels(int x, int y, int w, int h, int format, int type, java.nio.ByteBuffer pixels) { }
   public static void glReadBuffer(int mode) { }
   public static void glPixelStorei(int pname, int param) { }
   public static void glDrawBuffer(int mode) { }
   public static void glStencilFunc(int func, int ref, int mask) { }
   public static void glStencilOp(int fail, int zfail, int zpass) { }
   public static void glColorMaterial(int face, int mode) { }
   public static void glPushAttrib(int mask) { }
   public static void glPopAttrib() { }
   public static void glPushClientAttrib(int mask) { }
   public static void glPopClientAttrib() { }
   public static boolean glIsEnabled(int cap) { return false; }
   public static void glFlush() { }
   public static void glFinish() { }
   public static void glEvalCoord1f(float u) { }
   public static void glEvalCoord2f(float u, float v) { }
   public static void glMap1f(int target, float u1, float u2, int stride, int order, java.nio.FloatBuffer points) { }
   public static void glMapGrid1f(int n, float u1, float u2) { }
}
