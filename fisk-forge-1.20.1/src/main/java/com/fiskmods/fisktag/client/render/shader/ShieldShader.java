package com.fiskmods.fisktag.client.render.shader;

import com.fiskmods.heroes.client.render.shader.ShaderProgram;

public class ShieldShader extends ShaderProgram {
   public ShieldShader() throws Exception {
      super("fisktag", "shield.vsh", "shield.fsh");
   }

   @Override
   protected void init() {
   }

   @Override
   protected void bindAttributes() {
   }

   @Override
   protected String[] getUniforms() {
      return new String[]{"time", "ar", "size"};
   }

   public void setTime(float time) {
      this.setUniform("time", (float)time);
   }

   public void setAR(float ar) {
      this.setUniform("ar", (float)ar);
   }

   public void refreshDimensions(float size) {
      this.setUniform("size", (float)size);
   }
}
