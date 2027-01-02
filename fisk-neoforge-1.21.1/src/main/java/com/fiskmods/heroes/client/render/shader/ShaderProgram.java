package com.fiskmods.heroes.client.render.shader;

// Port de ShaderProgram (heroes 1.7.10, 184 linhas) — ANTES de escrever: o original
// compilava GLSL 120 via OpenGlHelper/GL20 com carregamento por classpath
// (/assets/<dominio>/shaders/<recurso>), bindAttributes() abstrato antes do link,
// validacao de link/validate lancando RuntimeException("Error creating shader: "+log)
// e registro de uniforms por nome. NOTA (1.21.1): esse caminho nao existe mais —
// programas core registram via RegisterShadersEvent (mod bus, cliente) e o motor
// entrega o ShaderInstance pronto no callback. Esta classe mantem a MESMA superficie
// usada pelos chamadores originais (start/stop/setUniform/deletePrograms/PROGRAMS)
// delegando ao ShaderInstance; bindAttributes/init viram apenas o gancho init().
// O deletePrograms() original desanexava/deletava os programas GL e esvaziava a lista;
// no 1.21.1 os programas pertencem ao motor — apenas o registro local e limpo.

import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public abstract class ShaderProgram {
   public static final List<ShaderProgram> PROGRAMS = new ArrayList<>();
   protected final ShaderInstance shader;
   private ShaderInstance previousShader;

   protected ShaderProgram(ShaderInstance shader) {
      this.shader = shader;
      PROGRAMS.add(this);
      this.init();
   }

   // fiel: init() abstrato no original (bindAttributes das subclasses rodava antes do link;
   // no core o vinculo atributo/uniform e declarado no JSON do shader)
   protected abstract void init();

   public static void deletePrograms() {
      PROGRAMS.clear();
   }

   public ShaderInstance getShaderInstance() {
      return this.shader;
   }

   // fiel: glUseProgram(id) — no 1.21.1 o programa corrente e o do RenderSystem,
   // consultado pelo drawWithShader; o anterior e restaurado no stop()
   public void start() {
      this.previousShader = RenderSystem.getShader();
      RenderSystem.setShader(() -> this.shader);
   }

   public void stop() {
      RenderSystem.setShader(() -> this.previousShader);
   }

   private Uniform getUniform(String name) {
      Uniform uniform = this.shader.getUniform(name);
      if (uniform == null) {
         // fiel: o original logava uniform ausente/duplicado ao registrar os nomes
         System.err.println("FiskHeroes shader '" + this.shader.getName() + "': uniform '" + name + "' nao encontrado");
      }
      return uniform;
   }

   public void setUniform(String name, float value) {
      Uniform uniform = this.getUniform(name);
      if (uniform != null) {
         uniform.set(value);
      }
   }

   public void setUniform(String name, int value) {
      Uniform uniform = this.getUniform(name);
      if (uniform != null) {
         uniform.set(value);
      }
   }

   public void setUniform(String name, boolean value) {
      this.setUniform(name, value ? 1 : 0);
   }

   public void setUniform(String name, Vector3f value) {
      Uniform uniform = this.getUniform(name);
      if (uniform != null) {
         uniform.set(value);
      }
   }

   public void setUniform(String name, Vector4f value) {
      Uniform uniform = this.getUniform(name);
      if (uniform != null) {
         uniform.set(value);
      }
   }

   public void setUniform(String name, Matrix4f value) {
      Uniform uniform = this.getUniform(name);
      if (uniform != null) {
         uniform.set(value);
      }
   }
}
