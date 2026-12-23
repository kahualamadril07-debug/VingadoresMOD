package com.fiskmods.heroes.asm.transformers;

import com.fiskmods.heroes.client.FlightMouseManager;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTEntityRenderer extends SHClassTransformer {
   public CTEntityRenderer() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.client.renderer.EntityRenderer");
      this.patchMethod("g", "setupViewBobbing", "(F)V", this::setupViewBobbing);
      this.patchMethod("a", "setupCameraTransform", "(FI)V", this::setupCameraTransform);
      this.patchMethod("b", "updateCameraAndRender", "(F)V", this::updateCameraAndRender);
      this.patchMethod("i", "updateLightmap", "(F)V", this::updateLightmap);
      this.patchMethod("a", "getNightVisionBrightness", "(L" + varPlayer + ";F)F", this::getNightVisionBrightness);
   }

   public boolean setupViewBobbing(InsnList in, InsnList out) {
      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof FieldInsnNode) {
            FieldInsnNode fieldNode = (FieldInsnNode)node;
            if ((fieldNode.name.equals(map("P", "distanceWalkedModified")) || fieldNode.name.equals(map("O", "prevDistanceWalkedModified")))
               && fieldNode.desc.equals("F")) {
               out.add(node);
               out.add(new VarInsnNode(25, 2));
               out.add(new VarInsnNode(23, 1));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getDistanceWalked", "(FL" + varEntity + ";F)F", false));
               continue;
            }
         }

         if (node instanceof LdcInsnNode) {
            LdcInsnNode ldcNode = (LdcInsnNode)node;
            if (ldcNode.cst instanceof Float && (Float)ldcNode.cst == 0.5F) {
               out.add(node);
               out.add(new VarInsnNode(25, 2));
               out.add(new VarInsnNode(23, 1));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getViewBobbing", "(FL" + varEntity + ";F)F", false));
               continue;
            }
         }

         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.name.equals("abs")
               && methodNode.desc.equals("(F)F")
               && methodNode.owner.equals("java/lang/Math")
               && node.getNext() instanceof InsnNode
               && node.getNext().getOpcode() == 118) {
               out.add(node);
               out.add(new VarInsnNode(25, 2));
               out.add(new VarInsnNode(23, 1));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getViewBobbing", "(FL" + varEntity + ";F)F", false));
               continue;
            }
         }

         out.add(node);
      }

      return true;
   }

   public boolean setupCameraTransform(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.name.equals(map("h", "orientCamera")) && methodNode.desc.equals("(F)V")) {
               String desc = map("(Lblt;F)V", "(Lnet/minecraft/client/renderer/EntityRenderer;F)V");
               success = true;
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "orientCameraPre", desc, false));
               out.add(new VarInsnNode(25, 0));
               out.add(new VarInsnNode(23, 1));
               out.add(node);
               out.add(new VarInsnNode(25, 0));
               out.add(new VarInsnNode(23, 1));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "orientCameraPost", desc, false));
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }

   public boolean updateCameraAndRender(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node.getPrevious() instanceof FieldInsnNode) {
            FieldInsnNode fieldNode = (FieldInsnNode)node.getPrevious();
            if (fieldNode.getOpcode() == 180
               && fieldNode.name.equals(map("x", "inGameHasFocus"))
               && fieldNode.desc.equals("Z")
               && fieldNode.owner.equals(map("bao", "net/minecraft/client/Minecraft"))
               && node instanceof JumpInsnNode
               && node.getOpcode() == 153) {
               success = true;
               LabelNode labelNode = ((JumpInsnNode)node).label;
               out.add(node);
               out.add(new MethodInsnNode(184, Type.getInternalName(FlightMouseManager.class), "shouldOverride", "()Z", false));
               out.add(new JumpInsnNode(154, labelNode));
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }

   public boolean getNightVisionBrightness(InsnList in, InsnList out) {
      boolean flag = false;
      boolean flag1 = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (!flag) {
            out.add(new VarInsnNode(25, 1));
            out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "hasNightVisionPotion", "(L" + varPlayer + ";)Z", false));
            LabelNode l = new LabelNode();
            out.add(new JumpInsnNode(154, l));
            out.add(new InsnNode(11));
            out.add(new VarInsnNode(25, 1));
            out.add(new VarInsnNode(23, 2));
            out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getNightVisionAmount", "(FL" + varPlayer + ";F)F", false));
            out.add(new InsnNode(174));
            out.add(l);
            flag = true;
         }

         if (node.getOpcode() == 174) {
            out.add(new VarInsnNode(25, 1));
            out.add(new VarInsnNode(23, 2));
            out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getNightVisionAmount", "(FL" + varPlayer + ";F)F", false));
            flag1 = true;
         }

         out.add(node);
      }

      return flag && flag1;
   }

   public boolean updateLightmap(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.owner.equals(map("bjk", "net/minecraft/client/entity/EntityClientPlayerMP"))
               && methodNode.name.equals(map("a", "isPotionActive"))
               && methodNode.desc.equals(map("(Lrv;)Z", "(Lnet/minecraft/potion/Potion;)Z"))) {
               success = true;
               out.add(node);
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "hasNightVisionOverride", "(Z)Z", false));
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }
}
