package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.Label;
import org.objectweb.asm.tree.MethodNode;

public class CTBlockLeavesBase extends SHClassTransformer {
   public CTBlockLeavesBase() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.block.BlockLeavesBase");
      this.addMethod(this.addCollisionBoxesToList());
   }

   private MethodNode addCollisionBoxesToList() {
      String varLeaves = map("aod", "net/minecraft/block/BlockLeavesBase");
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
         "addLeafCollisionBoxesToList",
         "(L" + varLeaves + ";L" + varWorld + ";IIIL" + varAABB + ";Ljava/util/List;L" + varEntity + ";)V",
         false
      );
      Label l1 = new Label();
      mn.visitLabel(l1);
      mn.visitInsn(177);
      Label l2 = new Label();
      mn.visitLabel(l2);
      mn.visitLocalVariable("this", "L" + varLeaves + ";", null, l0, l2, 0);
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
