package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.Label;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTBlockPressurePlate extends SHClassTransformer {
   private String varPPlateBase;

   public CTBlockPressurePlate() {
   }

   @Override
   public void setupMappings() {
      this.varPPlateBase = map("ajd", "net/minecraft/block/BlockBasePressurePlate");
      this.visit("net.minecraft.block.BlockPressurePlate");
      this.patchMethod("e", "func_150065_e", "(L" + varWorld + ";III)I", this::func_150065_e);
      this.visit("net.minecraft.block.BlockBasePressurePlate");
      this.patchMethod("a", "updateTick", "(L" + varWorld + ";IIILjava/util/Random;)V", this::updateTick);
      this.addMethod(this.addCollisionBoxesToList());
   }

   public boolean func_150065_e(InsnList in, InsnList out) {
      int success = 0;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (success == 0
               && methodNode.owner.equals(varWorld)
               && methodNode.name.equals(map("a", "getEntitiesWithinAABB"))
               && methodNode.desc.equals("(Ljava/lang/Class;L" + varAABB + ";)Ljava/util/List;")) {
               success++;
               out.add(
                  new MethodInsnNode(
                     184,
                     "com/fiskmods/heroes/asm/ASMHooks",
                     "getAllowedPressureEntitiesWithinAABB",
                     "(L" + varWorld + ";Ljava/lang/Class;L" + varAABB + ";)Ljava/util/List;",
                     false
                  )
               );
               continue;
            }

            if (methodNode.owner.equals(varEntity) && methodNode.name.equals(map("az", "doesEntityNotTriggerPressurePlate")) && methodNode.desc.equals("()Z")) {
               String varSensitivity = map("amv", "net/minecraft/block/BlockPressurePlate$Sensitivity");
               success++;
               out.add(node);
               out.add(new VarInsnNode(25, 7));
               out.add(new VarInsnNode(25, 0));
               out.add(new FieldInsnNode(180, map("amu", "net/minecraft/block/BlockPressurePlate"), map("a", "field_150069_a"), "L" + varSensitivity + ";"));
               out.add(
                  new MethodInsnNode(
                     184, "com/fiskmods/heroes/asm/ASMHooks", "doesEntityNotTriggerPressurePlate", "(ZL" + varEntity + ";L" + varSensitivity + ";)Z", false
                  )
               );
               continue;
            }
         }

         out.add(node);
      }

      return success >= 2;
   }

   public boolean updateTick(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.owner.equals(this.varPPlateBase)
               && methodNode.name.equals(map("a", "func_150062_a"))
               && methodNode.desc.equals("(L" + varWorld + ";IIII)V")) {
               success = true;
               out.add(node);
               out.add(new VarInsnNode(25, 0));
               out.add(new VarInsnNode(25, 1));
               out.add(new VarInsnNode(21, 2));
               out.add(new VarInsnNode(21, 3));
               out.add(new VarInsnNode(21, 4));
               out.add(
                  new MethodInsnNode(
                     184, "com/fiskmods/heroes/asm/ASMHooks", "unpressPressurePlate", "(L" + this.varPPlateBase + ";L" + varWorld + ";III)V", false
                  )
               );
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }

   private MethodNode addCollisionBoxesToList() {
      MethodNode mn = new MethodNode(
         1, map("a", "addCollisionBoxesToList"), "(L" + varWorld + ";IIIL" + varAABB + ";Ljava/util/List;L" + varEntity + ";)V", null, null
      );
      mn.visitCode();
      Label l0 = new Label();
      mn.visitLabel(l0);
      mn.visitVarInsn(25, 0);
      mn.visitVarInsn(25, 1);
      mn.visitVarInsn(21, 2);
      mn.visitVarInsn(21, 3);
      mn.visitVarInsn(21, 4);
      mn.visitVarInsn(25, 5);
      mn.visitVarInsn(25, 6);
      mn.visitVarInsn(25, 7);
      mn.visitMethodInsn(
         184,
         "com/fiskmods/heroes/asm/ASMHooks",
         "addTangibleCollisionBoxesToList",
         "(L" + varBlock + ";L" + varWorld + ";IIIL" + varAABB + ";Ljava/util/List;L" + varEntity + ";)V",
         false
      );
      Label l1 = new Label();
      mn.visitLabel(l1);
      mn.visitInsn(177);
      Label l2 = new Label();
      mn.visitLabel(l2);
      mn.visitLocalVariable("this", "L" + this.varPPlateBase + ";", null, l0, l2, 0);
      mn.visitLocalVariable("world", "L" + varWorld + ";", null, l0, l2, 1);
      mn.visitLocalVariable("x", "I", null, l0, l2, 2);
      mn.visitLocalVariable("y", "I", null, l0, l2, 3);
      mn.visitLocalVariable("z", "I", null, l0, l2, 4);
      mn.visitLocalVariable("aabb", "L" + varAABB + ";", null, l0, l2, 5);
      mn.visitLocalVariable("list", "Ljava/util/List;", null, l0, l2, 6);
      mn.visitLocalVariable("entity", "L" + varEntity + ";", null, l0, l2, 7);
      mn.visitMaxs(8, 8);
      mn.visitEnd();
      return mn;
   }
}
