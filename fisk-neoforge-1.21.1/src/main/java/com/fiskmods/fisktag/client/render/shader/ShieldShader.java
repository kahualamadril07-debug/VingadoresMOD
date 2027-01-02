package com.fiskmods.fisktag.client.render.shader;

// Port de ShieldShader (fisktag 1.7.10): shader hexagonal das barreiras do FTShieldRenderer.
// NOTA (1.21.1): o original registrava os uniforms time/ar/size por nome via GL20;
// aqui os mesmos nomes vem do JSON core (fm_shield) e setUniform delega ao ShaderInstance.

import com.fiskmods.heroes.client.render.shader.ShaderProgram;
import net.minecraft.client.renderer.ShaderInstance;

public class ShieldShader extends ShaderProgram {
   public ShieldShader(ShaderInstance shader) {
      super(shader);
   }

   @Override
   protected void init() {
      // nada a registrar no core: time/ar/size vem declarados no JSON do shader
   }

   public void setTime(float time) {
      this.setUniform("time", time);
   }

   public void setAR(float ar) {
      this.setUniform("ar", ar);
   }

   public void setSize(float size) {
      this.setUniform("size", size);
   }
}
