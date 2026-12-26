// Port fiel do original 1.7.10 (Fase 6c) - leitura de malhas (json composto ou JS).
// NOTA (1.21.1): o ramo JSObject/JSObjectReader (malhas .js) entra no lote
// da engine JS (client/pack/js) — aqui o ramo JS devolve null com NOTA;
// o ramo .mesh.json (JsonMesh) e fiel.
package com.fiskmods.heroes.client.pack.js.mesh;

import java.io.IOException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

public class Mesh {
   public static final String MODEL_DIR = "models/mesh/";

   public Mesh() {
   }

   public static float getWidth(MeshResolution res) {
      return res.widthSegs;
   }

   public static float getLength(MeshResolution res) {
      return res.lengthSegs;
   }

   public static IMesh read(ResourceManager manager, ResourceLocation location) throws IOException {
      if (location.getPath().endsWith(".mesh.json")) {
         String s = location.toString();
         return JsonMesh.READER.read(manager, ResourceLocation.parse(s.substring(0, s.length() - 5))).get();
      } else {
         // NOTA: READER JS (JSObjectReader) — lote da engine JS (client/pack/js)
         return null;
      }
   }
}
