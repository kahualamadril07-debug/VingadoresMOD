package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.Label;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTBlockButton extends SHClassTransformer {
   private String varButton;

   public CTBlockButton() {
   }

   @Override
   public void setupMappings() {
      this.varButton = map("ajs", "net/minecraft/block/BlockButton");
      this.visit("net.minecraft.block.BlockButton");
      this.patchMethod("a", "onEntityCollidedWithBlock", "(L" + varWorld + ";IIIL" + varEntity + ";)V", this::replaceTypeCheck);
      this.patchMethod("a", "updateTick", "(L" + varWorld + ";IIILjava/util/Random;)V", this::replaceTypeCheck);
      this.patchMethod("n", "func_150046_n", "(L" + varWorld + ";III)V", this::activateButton);
      this.addMethod(this.addCollisionBoxesToList());
   }

   public boolean replaceTypeCheck(InsnList in, InsnList out) {
      boolean success = false;

      for (int i = 0; i < in.size(); i++) {
         AbstractInsnNode node = in.get(i);
         if (node.getNext() instanceof FieldInsnNode) {
            FieldInsnNode fieldNode = (FieldInsnNode)node.getNext();
            if (fieldNode.getOpcode() == 180 && fieldNode.name.equals(map("a", "field_150047_a")) && fieldNode.desc.equals("Z")) {
               i++;
               success = true;
               out.add(new InsnNode(4));
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }

   public boolean activateButton(InsnList in, InsnList out) {
      boolean flag = false;
      boolean flag1 = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof LdcInsnNode) {
            LdcInsnNode ldcNode = (LdcInsnNode)node;
            if (ldcNode.cst instanceof Type && ldcNode.cst.equals(Type.getType(map("Lzc;", "Lnet/minecraft/entity/projectile/EntityArrow;")))) {
               flag = true;
               out.add(node);
               out.add(new VarInsnNode(25, 0));
               out.add(new FieldInsnNode(180, this.varButton, map("a", "field_150047_a"), "Z"));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "getButtonPressClass", "(Ljava/lang/Class;Z)Ljava/lang/Class;", false));
               continue;
            }
         }

         if (node.getOpcode() == 54 && node instanceof VarInsnNode && ((VarInsnNode)node).var == 9) {
            flag1 = true;
            out.add(new VarInsnNode(25, 0));
            out.add(new VarInsnNode(25, 1));
            out.add(new VarInsnNode(21, 2));
            out.add(new VarInsnNode(21, 3));
            out.add(new VarInsnNode(21, 4));
            out.add(new VarInsnNode(25, 0));
            out.add(new FieldInsnNode(180, this.varButton, map("a", "field_150047_a"), "Z"));
            out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "isButtonPressed", "(ZL" + varBlock + ";L" + varWorld + ";IIIZ)Z", false));
         }

         out.add(node);
      }

      return flag;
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
      mn.visitLocalVariable("this", "L" + this.varButton + ";", null, l0, l2, 0);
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
