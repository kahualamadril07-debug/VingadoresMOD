package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTEntityFlying extends SHClassTransformer {
   public CTEntityFlying() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.entity.EntityFlying");
      this.rerouteReturn("e", "moveEntityWithHeading", "(FF)V", 177, this::applyEntityGravity);
      this.visit("net.minecraft.entity.passive.EntitySquid");
      this.rerouteReturn("e", "onLivingUpdate", "()V", 177, this::applyEntityGravity);
   }

   public void applyEntityGravity(InsnList out) {
      out.add(new VarInsnNode(25, 0));
      out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "applyEntityGravity", "(L" + varEntity + ";)V", false));
   }
}
