package com.fiskmods.heroes.client.pack.js.mesh;

import com.fiskmods.heroes.client.pack.js.JSObject;
import com.fiskmods.heroes.client.pack.js.JSObjectReader;
import java.io.IOException;
import javax.script.ScriptException;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.resources.ResourceLocation;

public class Mesh extends JSObject<Mesh, IMesh> {
   public static final String MODEL_DIR = "models/mesh/";
   public static final JSObjectReader<Mesh> READER = new JSObjectReader<>(Mesh::new, "mesh", "models/mesh/");

   public Mesh(String raw) throws ScriptException {
      super(IMesh.class, raw);
   }

   public static float getWidth(MeshResolution res) {
      return res.widthSegs;
   }

   public static float getLength(MeshResolution res) {
      return res.lengthSegs;
   }

   public static IMesh read(IResourceManager manager, ResourceLocation location) throws IOException {
      if (location.getResourcePath().endsWith(".mesh.json")) {
         String s = location.toString();
         return JsonMesh.READER.read(manager, new ResourceLocation(s.substring(0, s.length() - 5))).get();
      } else {
         return READER.read(manager, location).object;
      }
   }
}
