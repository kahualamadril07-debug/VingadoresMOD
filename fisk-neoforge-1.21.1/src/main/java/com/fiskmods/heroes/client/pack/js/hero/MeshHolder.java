// Port fiel do original 1.7.10 (Fase 6c) - holder de malha (dados JS + resolucao por entidade).
package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.js.mesh.IMesh;
import com.fiskmods.heroes.client.pack.js.mesh.Mesh;
import com.fiskmods.heroes.client.pack.js.mesh.MeshResolution;
import com.fiskmods.heroes.client.pack.js.mesh.MeshVertex;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import java.io.IOException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

@Accessor("JS Renderer Resources")
public class MeshHolder extends ResourceHolder<IMesh> {
   private Object data;

   public MeshHolder(String key) {
      super(key);
   }

   public void setData(Object obj) {
      this.data = obj;
   }

   void loadData(JSEntity entity, float width, float length, MeshResolution res) {
      this.value.loadData(entity, this.data, width, length, res);
   }

   MeshVertex apply(MeshVertex mesh, float x, float y, float width, float length) {
      this.value.evaluate(mesh, x, y, width, length);
      return mesh;
   }

   @Override
   protected void load(ResourceManager manager) throws IOException {
      this.value = Mesh.read(manager, ResourceLocation.parse(this.key));
   }
}
