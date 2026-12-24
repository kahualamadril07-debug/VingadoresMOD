package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTEntityThrowable extends SHClassTransformer {
   private String varThrowable;

   public CTEntityThrowable() {
   }

   @Override
   public void setupMappings() {
      this.varThrowable = map("zk", "net/minecraft/entity/projectile/EntityThrowable");
      this.visit("net.minecraft.entity.projectile.EntityThrowable");
      this.patchMethod("h", "onUpdate", "()V", this::onUpdate);
   }

   public boolean onUpdate(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.owner.equals(this.varThrowable) && methodNode.desc.equals("()F") && methodNode.name.equals(map("i", "getGravityVelocity"))) {
               success = true;
               out.add(node);
               out.add(new InsnNode(141));
               out.add(new VarInsnNode(25, 0));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "getEntityGravity", "(DL" + varEntity + ";)D", false));
               out.add(new InsnNode(144));
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }
}
