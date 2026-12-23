package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTBlock extends SHClassTransformer {
   public CTBlock() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.block.Block");
      this.rerouteReturn("a", "shouldSideBeRendered", "(L" + varIBlockAccess + ";IIII)Z", 172, this::shouldSideBeRendered);
   }

   public void shouldSideBeRendered(InsnList out) {
      out.add(new VarInsnNode(25, 0));
      out.add(new VarInsnNode(25, 1));
      out.add(new VarInsnNode(21, 2));
      out.add(new VarInsnNode(21, 3));
      out.add(new VarInsnNode(21, 4));
      out.add(new VarInsnNode(21, 5));
      out.add(
         new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "shouldSideBeRendered", "(ZL" + varBlock + ";L" + varIBlockAccess + ";IIII)Z", false)
      );
   }
}
