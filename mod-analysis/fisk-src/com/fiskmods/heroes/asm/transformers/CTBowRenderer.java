package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTBowRenderer extends SHClassTransformer {
   public CTBowRenderer() {
   }

   @Override
   public void setupMappings() {
      this.visit("mods.battlegear2.client.renderer.BowRenderer");
      this.patchMethod("renderEquippedBow", "renderEquippedBow", "(L" + varItemStack + ";L" + varLivingBase + ";Z)V", this::renderEquippedBow);
   }

   public boolean renderEquippedBow(InsnList in, InsnList out) {
      int success = 0;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof IntInsnNode) {
            IntInsnNode intNode = (IntInsnNode)node;
            if (intNode.operand == 13 || intNode.operand == 18) {
               success++;
               out.add(new VarInsnNode(25, 8));
               out.add(node);
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "getBowIconTime", "(L" + varPlayer + ";I)I", false));
               continue;
            }
         }

         out.add(node);
      }

      return success >= 2;
   }
}
