package com.fiskmods.fisktag.client.render.shader;

import com.fiskmods.heroes.client.render.shader.ShaderProgram;

public class SilhouetteShader extends ShaderProgram {
   public SilhouetteShader() throws Exception {
      super("fisktag", "silhouette.vsh", "silhouette.fsh");
   }

   @Override
   protected void init() {
   }

   @Override
   protected void bindAttributes() {
   }

   @Override
   protected String[] getUniforms() {
      return new String[0];
   }
}
