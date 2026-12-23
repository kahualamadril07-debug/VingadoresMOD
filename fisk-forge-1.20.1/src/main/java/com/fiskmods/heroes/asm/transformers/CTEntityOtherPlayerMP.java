package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTEntityOtherPlayerMP extends SHClassTransformer {
   public CTEntityOtherPlayerMP() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.client.entity.EntityOtherPlayerMP");
      this.patchMethod("h", "onUpdate", "()V", "()V", this::onUpdate);
   }

   public boolean onUpdate(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof LdcInsnNode) {
            LdcInsnNode ldcNode = (LdcInsnNode)node;
            if (ldcNode.cst instanceof Float && (Float)ldcNode.cst == 4.0F) {
               success = true;
               out.add(new VarInsnNode(25, 0));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "getModifiedEntityScale", "(L" + varEntity + ";)F", false));
               out.add(new InsnNode(110));
            }
         }

         out.add(node);
      }

      return success;
   }
}
