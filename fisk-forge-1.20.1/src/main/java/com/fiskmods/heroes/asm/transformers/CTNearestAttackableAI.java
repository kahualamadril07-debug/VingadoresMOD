package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;

public class CTNearestAttackableAI extends SHClassTransformer {
   private String varCreature;
   private String varEntitySel;

   public CTNearestAttackableAI() {
   }

   @Override
   public void setupMappings() {
      this.varCreature = map("td", "net/minecraft/entity/EntityCreature");
      this.varEntitySel = map("sj", "net/minecraft/command/IEntitySelector");
      this.visit("net.minecraft.entity.ai.EntityAINearestAttackableTarget");
      this.patchMethod("a", "shouldExecute", "()Z", this::shouldExecute);
   }

   public boolean shouldExecute(InsnList in, InsnList out) {
      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof FieldInsnNode) {
            FieldInsnNode fieldNode = (FieldInsnNode)node;
            if (fieldNode.owner.equals(this.varCreature) && fieldNode.name.equals(map("o", "worldObj")) && fieldNode.desc.equals("L" + varWorld + ";")) {
               continue;
            }
         }

         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.owner.equals(varWorld)
               && methodNode.name.equals(map("a", "selectEntitiesWithinAABB"))
               && methodNode.desc.equals("(Ljava/lang/Class;L" + varAABB + ";L" + this.varEntitySel + ";)Ljava/util/List;")) {
               out.add(
                  new MethodInsnNode(
                     184,
                     "com/fiskmods/heroes/asm/ASMHooks",
                     "targetableEntitiesWithinAABB",
                     "(L" + this.varCreature + ";Ljava/lang/Class;L" + varAABB + ";L" + this.varEntitySel + ";)Ljava/util/List;",
                     false
                  )
               );
               continue;
            }
         }

         out.add(node);
      }

      return true;
   }
}
