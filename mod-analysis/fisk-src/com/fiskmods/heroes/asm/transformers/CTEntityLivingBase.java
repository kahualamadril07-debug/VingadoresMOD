package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.Label;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTEntityLivingBase extends SHClassTransformer {
   public CTEntityLivingBase() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.entity.EntityLivingBase");
      this.patchMethod("aO", "updatePotionEffects", "()V", this::updatePotionEffects);
      this.rerouteReturn("j", "getArmSwingAnimationEnd", "()I", 172, this::getArmSwingAnimationEnd);
      this.patchMethod("e", "moveEntityWithHeading", "(FF)V", this::moveEntityWithHeading);
      this.addMethod(this.playStepSound());
   }

   public boolean updatePotionEffects(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof LdcInsnNode) {
            LdcInsnNode ldcNode = (LdcInsnNode)node;
            if (ldcNode.cst instanceof String && (ldcNode.cst.equals("mobSpell") || ldcNode.cst.equals("mobSpellAmbient"))) {
               success = true;
               out.add(new VarInsnNode(25, 0));
               out.add(node);
               out.add(
                  new MethodInsnNode(
                     184, "com/fiskmods/heroes/asm/ASMHooks", "getPotionParticleName", "(L" + varEntity + ";Ljava/lang/String;)Ljava/lang/String;", false
                  )
               );
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }

   public void getArmSwingAnimationEnd(InsnList out) {
      out.add(new VarInsnNode(25, 0));
      out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "getArmSwingAnimationEnd", "(IL" + varLivingBase + ";)I", false));
   }

   public boolean moveEntityWithHeading(InsnList in, InsnList out) {
      boolean flag = false;
      int success = 0;

      for (AbstractInsnNode node : in.toArray()) {
         if (success == 0) {
            success++;
            out.add(new VarInsnNode(25, 0));
            out.add(new VarInsnNode(23, 1));
            out.add(new VarInsnNode(23, 2));
            out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "moveEntityWithHeading", "(L" + varLivingBase + ";FF)Z", false));
            LabelNode l = new LabelNode();
            out.add(new JumpInsnNode(153, l));
            out.add(new InsnNode(177));
            out.add(l);
         }

         if (node instanceof LdcInsnNode) {
            LdcInsnNode ldcNode = (LdcInsnNode)node;
            if (ldcNode.cst instanceof Float && (Float)ldcNode.cst == 4.0F) {
               success++;
               out.add(new VarInsnNode(25, 0));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "getModifiedEntityScale", "(L" + varEntity + ";)F", false));
               out.add(new InsnNode(110));
            } else if (ldcNode.cst instanceof Double && (Double)ldcNode.cst == 0.08) {
               flag = true;
               out.add(node);
               out.add(new VarInsnNode(25, 0));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "getEntityGravity", "(DL" + varEntity + ";)D", false));
               continue;
            }
         }

         out.add(node);
      }

      return success >= 2 && flag;
   }

   private MethodNode playStepSound() {
      MethodNode mn = new MethodNode(1, map("a", "func_145780_a"), "(IIIL" + varBlock + ";)V", null, null);
      mn.visitCode();
      Label l0 = new Label();
      mn.visitLabel(l0);
      mn.visitVarInsn(25, 0);
      mn.visitVarInsn(21, 1);
      mn.visitVarInsn(21, 2);
      mn.visitVarInsn(21, 3);
      mn.visitVarInsn(25, 4);
      mn.visitMethodInsn(183, varEntity, map("a", "func_145780_a"), "(IIIL" + varBlock + ";)V", false);
      mn.visitVarInsn(25, 0);
      mn.visitVarInsn(21, 1);
      mn.visitVarInsn(21, 2);
      mn.visitVarInsn(21, 3);
      mn.visitVarInsn(25, 4);
      mn.visitMethodInsn(184, "com/fiskmods/heroes/asm/ASMHooks", "playStepSound", "(L" + varLivingBase + ";IIIL" + varBlock + ";)V", false);
      Label l1 = new Label();
      mn.visitLabel(l1);
      mn.visitInsn(177);
      Label l2 = new Label();
      mn.visitLabel(l2);
      mn.visitLocalVariable("this", "L" + varLivingBase + ";", null, l0, l2, 0);
      mn.visitLocalVariable("x", "I", null, l0, l2, 1);
      mn.visitLocalVariable("y", "I", null, l0, l2, 2);
      mn.visitLocalVariable("z", "I", null, l0, l2, 3);
      mn.visitLocalVariable("block", "L" + varBlock + ";", null, l0, l2, 4);
      mn.visitMaxs(5, 5);
      mn.visitEnd();
      return mn;
   }
}
