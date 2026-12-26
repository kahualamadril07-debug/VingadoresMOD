// Port fiel do original 1.7.10 (Fase 6c) - interface de malha deformavel dos holders JS.
package com.fiskmods.heroes.client.pack.js.mesh;

import com.fiskmods.heroes.pack.accessor.entity.JSEntity;

public interface IMesh {
   default void loadData(JSEntity entity, Object data, float width, float length, MeshResolution res) {
   }

   void evaluate(MeshVertex var1, float var2, float var3, float var4, float var5);
}
