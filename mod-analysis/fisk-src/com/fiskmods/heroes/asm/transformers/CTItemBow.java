package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTItemBow extends SHClassTransformer {
   public CTItemBow() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.item.ItemBow");
      this.patchMethod("a", "onPlayerStoppedUsing", "(L" + varItemStack + ";L" + varWorld + ";L" + varPlayer + ";I)V", this::onPlayerStoppedUsing);
   }

   public boolean onPlayerStoppedUsing(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof LdcInsnNode) {
            LdcInsnNode ldcNode = (LdcInsnNode)node;
            if (ldcNode.cst instanceof Float && (Float)ldcNode.cst == 20.0F) {
               success = true;
               out.add(new VarInsnNode(25, 3));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "getDrawbackTime", "(L" + varPlayer + ";)F", false));
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }
}
