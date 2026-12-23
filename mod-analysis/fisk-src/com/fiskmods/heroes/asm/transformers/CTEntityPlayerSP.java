package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTEntityPlayerSP extends SHClassTransformer {
   private String varCaps;
   private String varPlayerSP;

   public CTEntityPlayerSP() {
   }

   @Override
   public void setupMappings() {
      this.varCaps = map("yw", "net/minecraft/entity/player/PlayerCapabilities");
      this.varPlayerSP = map("blk", "net/minecraft/client/entity/EntityPlayerSP");
      this.visit("net.minecraft.client.entity.EntityPlayerSP");
      this.patchMethod("t", "getFOVMultiplier", "()F", this::getFOVMultiplier);
      this.patchMethod("e", "onLivingUpdate", "()V", this::onLivingUpdate);
      this.patchMethod("c", "setSprinting", "(Z)V", this::setSprinting);
   }

   public boolean getFOVMultiplier(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.owner.equals(this.varCaps) && methodNode.name.equals(map("b", "getWalkSpeed")) && methodNode.desc.equals("()F")) {
               success = true;
               out.add(new VarInsnNode(25, 0));
               out.add(
                  new MethodInsnNode(
                     184, "com/fiskmods/heroes/asm/ASMHooksClient", "getScaledWalkSpeedForFOV", "(L" + this.varCaps + ";L" + this.varPlayerSP + ";)F", false
                  )
               );
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }

   public boolean onLivingUpdate(InsnList in, InsnList out) {
      int success = 0;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof LdcInsnNode) {
            LdcInsnNode ldcNode = (LdcInsnNode)node;
            if (ldcNode.cst instanceof Float && (Float)ldcNode.cst == 0.2F) {
               boolean flag = false;
               if (node.getPrevious() instanceof FieldInsnNode) {
                  FieldInsnNode fieldNode = (FieldInsnNode)node.getPrevious();
                  flag = fieldNode.getOpcode() == 180
                     && fieldNode.owner.equals(this.varPlayerSP)
                     && fieldNode.name.equals(map("V", "ySize"))
                     && fieldNode.desc.equals("F");
               }

               if (node.getNext() instanceof FieldInsnNode) {
                  FieldInsnNode fieldNode = (FieldInsnNode)node.getNext();
                  flag |= fieldNode.getOpcode() == 181
                     && fieldNode.owner.equals(this.varPlayerSP)
                     && fieldNode.name.equals(map("V", "ySize"))
                     && fieldNode.desc.equals("F");
               }

               if (flag) {
                  success++;
                  out.add(new VarInsnNode(25, 0));
                  out.add(node);
                  out.add(new InsnNode(141));
                  out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getScaledSneakOffset", "(L" + varLivingBase + ";D)D", false));
                  out.add(new InsnNode(144));
                  continue;
               }
            }
         }

         out.add(node);
         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.getOpcode() == 182
               && methodNode.desc.equals("()V")
               && methodNode.name.equals(map("a", "updatePlayerMoveState"))
               && methodNode.owner.equals(map("bli", "net/minecraft/util/MovementInput"))) {
               success++;
               out.add(new VarInsnNode(25, 0));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "updatePlayerMovementInput", "(L" + this.varPlayerSP + ";)V", false));
            }
         }
      }

      return success >= 2;
   }

   public boolean setSprinting(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (!success) {
            out.add(new VarInsnNode(25, 0));
            out.add(new VarInsnNode(21, 1));
            out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "disableSprinting", "(L" + this.varPlayerSP + ";Z)Z", false));
            LabelNode l = new LabelNode();
            out.add(new JumpInsnNode(153, l));
            out.add(new InsnNode(177));
            out.add(l);
            success = true;
         }

         out.add(node);
      }

      return success;
   }
}
