package com.fiskmods.heroes.asm.transformers;

import com.fiskmods.heroes.common.data.world.IChunkCache;
import com.fiskmods.heroes.common.network.Side;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTChunkCache extends SHClassTransformer {
   public CTChunkCache() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.world.ChunkCache");
      this.addInterface(() -> IChunkCache.class);
      this.addGetter("getWorld", map("field_72815_e", "worldObj"), "L" + varWorld + ";");
      this.sideOnly(Side.CLIENT);
      this.rerouteReturn("a", "getSkyBlockTypeBrightness", "(L" + varSkyBlock + ";III)I", 172, this::getSkyBlockTypeBrightness);
   }

   public void getSkyBlockTypeBrightness(InsnList out) {
      out.add(new VarInsnNode(25, 0));
      out.add(new VarInsnNode(25, 1));
      out.add(new VarInsnNode(21, 2));
      out.add(new VarInsnNode(21, 3));
      out.add(new VarInsnNode(21, 4));
      out.add(
         new MethodInsnNode(
            184,
            "com/fiskmods/heroes/asm/ASMHooksClient",
            "getSkyBlockTypeBrightness",
            "(IL" + map("ahr", "net/minecraft/world/ChunkCache") + ";L" + varSkyBlock + ";III)I",
            false
         )
      );
   }
}
