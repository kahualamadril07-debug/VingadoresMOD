package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTEntityArrow extends SHClassTransformer {
   private String varArrow;

   public CTEntityArrow() {
   }

   @Override
   public void setupMappings() {
      this.varArrow = map("zc", "net/minecraft/entity/projectile/EntityArrow");
      this.visit("net.minecraft.entity.projectile.EntityArrow");
      this.patchMethod("h", "onUpdate", "()V", this::onUpdate);
   }

   public boolean onUpdate(InsnList in, InsnList out) {
      boolean success = false;

      for (int i = 0; i < in.size(); i++) {
         AbstractInsnNode node = in.get(i);
         if (node.getOpcode() == 23 && node instanceof VarInsnNode && ((VarInsnNode)node).var == 11 && node.getPrevious() instanceof FieldInsnNode) {
            FieldInsnNode fieldNode = (FieldInsnNode)node.getPrevious();
            if (fieldNode.owner.equals(this.varArrow)
               && fieldNode.desc.equals("D")
               && fieldNode.name.equals(map("w", "motionY"))
               && node.getNext() != null
               && node.getNext().getOpcode() == 141) {
               i++;
               success = true;
               out.add(node);
               out.add(new InsnNode(141));
               out.add(new VarInsnNode(25, 0));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "getEntityGravity", "(DL" + varEntity + ";)D", false));
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }
}
