package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.Label;
import org.objectweb.asm.tree.MethodNode;

public class CTBlockBed extends SHClassTransformer {
   public CTBlockBed() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.block.BlockBed");
      this.addMethod(this.getCollisionBoundingBoxFromPool());
   }

   private MethodNode getCollisionBoundingBoxFromPool() {
      String varBed = map("ajh", "net/minecraft/block/BlockBed");
      MethodNode mn = new MethodNode(1, map("a", "getCollisionBoundingBoxFromPool"), "(L" + varWorld + ";III)L" + varAABB + ";", null, null);
      mn.visitCode();
      Label l0 = new Label();
      mn.visitLabel(l0);
      mn.visitVarInsn(25, 0);
      mn.visitVarInsn(25, 1);
      mn.visitVarInsn(21, 2);
      mn.visitVarInsn(21, 3);
      mn.visitVarInsn(21, 4);
      mn.visitMethodInsn(
         184, "com/fiskmods/heroes/asm/ASMHooks", "getBedCollisionBoundingBoxFromPool", "(L" + varBed + ";L" + varWorld + ";III)L" + varAABB + ";", false
      );
      Label l1 = new Label();
      mn.visitLabel(l1);
      mn.visitInsn(176);
      Label l2 = new Label();
      mn.visitLabel(l2);
      mn.visitLocalVariable("this", "L" + varBed + ";", null, l0, l2, 0);
      mn.visitLocalVariable("world", "L" + varWorld + ";", null, l0, l2, 1);
      mn.visitLocalVariable("x", "I", null, l0, l2, 2);
      mn.visitLocalVariable("y", "I", null, l0, l2, 3);
      mn.visitLocalVariable("z", "I", null, l0, l2, 4);
      mn.visitMaxs(5, 5);
      mn.visitEnd();
      return mn;
   }
}
