package com.fiskmods.heroes.client.render.shader;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.BufferUtils;
import com.fiskmods.heroes.client.compat.GL20;
import com.fiskmods.heroes.client.compat.util.vector.Matrix4f;
import com.fiskmods.heroes.client.compat.util.vector.Vector3f;
import com.fiskmods.heroes.client.compat.util.vector.Vector4f;

public abstract class ShaderProgram {
   private static final FloatBuffer MATRIX_BUFFER = BufferUtils.createFloatBuffer(16);
   private static final List<ShaderProgram> PROGRAMS = new ArrayList<>();
   private Map<String, Integer> uniforms = new HashMap<>();
   private int programID;
   private int vertexShaderID;
   private int geometryShaderID;
   private int fragmentShaderID;
   private boolean hasGeometryShader;

   public ShaderProgram(String domain, String vertex, String fragment, String geometry) throws Exception {
      this.hasGeometryShader = geometry != null;
      this.vertexShaderID = loadShader(domain, vertex, 35633);
      this.fragmentShaderID = loadShader(domain, fragment, 35632);
      if (this.hasGeometryShader) {
         this.geometryShaderID = loadShader(domain, geometry, 36313);
      }

      this.programID = OpenGlHelper.glCreateProgram();
      OpenGlHelper.glAttachShader(this.programID, this.vertexShaderID);
      OpenGlHelper.glAttachShader(this.programID, this.fragmentShaderID);
      if (this.hasGeometryShader) {
         OpenGlHelper.glAttachShader(this.programID, this.geometryShaderID);
      }

      this.bindAttributes();
      OpenGlHelper.glLinkProgram(this.programID);
      if (OpenGlHelper.glGetProgrami(this.programID, 35714) == 0) {
         throw new RuntimeException("Error creating shader: " + getLogInfoProgram(this.programID));
      }

      GL20.glValidateProgram(this.programID);
      if (OpenGlHelper.glGetProgrami(this.programID, 35715) == 0) {
         throw new RuntimeException("Error creating shader: " + getLogInfoProgram(this.programID));
      }

      PROGRAMS.add(this);

      for (String uniform : this.getUniforms()) {
         int location = this.getUniformLocation(uniform);
         if (location == -1) {
            System.err.println("Could not find uniform location for " + uniform + " in " + this.getClass().getSimpleName() + "!");
         } else if (this.uniforms.containsValue(location)) {
            System.err.println("Duplicate uniform location for " + uniform + " in " + this.getClass().getSimpleName() + "!");
         }

         this.uniforms.put(uniform, location);
      }

      this.init();
      this.stop();
   }

   public ShaderProgram(String domain, String vertex, String fragment) throws Exception {
      this(domain, vertex, fragment, null);
   }

   protected abstract void init();

   protected abstract void bindAttributes();

   protected abstract String[] getUniforms();

   protected void bindAttribute(int index, String name) {
      GL20.glBindAttribLocation(this.programID, index, name);
   }

   protected int getUniformLocation(String name) {
      return OpenGlHelper.glGetUniformLocation(this.programID, name);
   }

   public void setUniform(String name, float value) {
      GL20.glUniform1f(this.uniforms.get(name), value);
   }

   public void setUniform(String name, int value) {
      GL20.glUniform1i(this.uniforms.get(name), value);
   }

   public void setUniform(String name, Vector3f value) {
      GL20.glUniform3f(this.uniforms.get(name), value.x, value.y, value.z);
   }

   public void setUniform(String name, boolean value) {
      GL20.glUniform1i(this.uniforms.get(name), value ? 1 : 0);
   }

   public void setUniform(String name, Matrix4f value) {
      value.store(MATRIX_BUFFER);
      ((Buffer)MATRIX_BUFFER).flip();
      GL20.glUniformMatrix4(this.uniforms.get(name), false, MATRIX_BUFFER);
   }

   public void setUniform(String name, Vector4f value) {
      GL20.glUniform4f(this.uniforms.get(name), value.x, value.y, value.z, value.w);
   }

   public void start() {
      OpenGlHelper.glUseProgram(this.programID);
   }

   public void stop() {
      OpenGlHelper.glUseProgram(0);
   }

   public void delete() {
      this.stop();
      GL20.glDetachShader(this.programID, this.vertexShaderID);
      GL20.glDetachShader(this.programID, this.fragmentShaderID);
      if (this.hasGeometryShader) {
         GL20.glDetachShader(this.programID, this.geometryShaderID);
      }

      OpenGlHelper.glDeleteShader(this.vertexShaderID);
      OpenGlHelper.glDeleteShader(this.fragmentShaderID);
      if (this.hasGeometryShader) {
         OpenGlHelper.glDeleteShader(this.geometryShaderID);
      }

      OpenGlHelper.glDeleteProgram(this.programID);
      PROGRAMS.remove(this);
   }

   public static int loadShader(String domain, String resource, int type) throws Exception {
      StringBuilder source = new StringBuilder();
      BufferedReader in = new BufferedReader(
         new InputStreamReader(ShaderProgram.class.getResourceAsStream(String.format("/assets/%s/shaders/%s", domain, resource)))
      );

      String line;
      while ((line = in.readLine()) != null) {
         source.append(line).append("\n");
      }

      int shaderID = OpenGlHelper.glCreateShader(type);
      byte[] bytes = source.toString().getBytes();
      ByteBuffer buffer = BufferUtils.createByteBuffer(bytes.length).put(bytes);
      ((Buffer)buffer).flip();
      OpenGlHelper.glShaderSource(shaderID, buffer);
      OpenGlHelper.glCompileShader(shaderID);
      if (OpenGlHelper.glGetShaderi(shaderID, 35713) == 0) {
         System.err.println("Failed to compile shader: " + resource);
         System.err.println(getLogInfoShader(shaderID));
      }

      return shaderID;
   }

   public static void deletePrograms() {
      int size = PROGRAMS.size();

      for (int i = 0; i < size; i++) {
         PROGRAMS.get(0).delete();
      }

      PROGRAMS.clear();
   }

   private static String getLogInfoShader(int shader) {
      return OpenGlHelper.glGetShaderInfoLog(shader, OpenGlHelper.glGetShaderi(shader, 35716));
   }

   private static String getLogInfoProgram(int program) {
      return OpenGlHelper.glGetProgramInfoLog(program, OpenGlHelper.glGetProgrami(program, 35716));
   }
}
