// Port fiel do original 1.7.10 (Fase 6c) - resolucao (segmentos) solicitada pela malha.
package com.fiskmods.heroes.client.pack.js.mesh;

import com.fiskmods.heroes.mapper.Accessor;

@Accessor("JS Renderer Resources")
public class MeshResolution {
   float widthSegs;
   float lengthSegs;

   public MeshResolution() {
   }

   @Accessor.ParamNames({"width", "length"})
   public void requestResolution(float width, float length) {
      if (this.widthSegs < width / 2.0F) {
         this.widthSegs = width / 2.0F;
      }

      if (this.lengthSegs < length) {
         this.lengthSegs = length;
      }
   }
}
