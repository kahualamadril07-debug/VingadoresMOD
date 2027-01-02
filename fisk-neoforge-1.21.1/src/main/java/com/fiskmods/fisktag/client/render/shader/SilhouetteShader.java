package com.fiskmods.fisktag.client.render.shader;

// Port de SilhouetteShader (fisktag 1.7.10): shader de silhueta usado por
// WeaponRenderer.renderSilhouette (passes outline + modelo na HUD de mensagens).
// NOTA (1.21.1): o original ligava o atributo/ uniform "textureSampler" no init();
// no core o sampler e declarado no JSON (fm_silhouette) como "Sampler0" e a textura
// da arma e ligada na unidade 0 em runtime (ver WeaponRenderer.renderSilhouette).

import com.fiskmods.heroes.client.render.shader.ShaderProgram;
import net.minecraft.client.renderer.ShaderInstance;

public class SilhouetteShader extends ShaderProgram {
   public SilhouetteShader(ShaderInstance shader) {
      super(shader);
   }

   @Override
   protected void init() {
      // nada a ligar no core: o sampler "Sampler0" vem do JSON do shader
   }
}
