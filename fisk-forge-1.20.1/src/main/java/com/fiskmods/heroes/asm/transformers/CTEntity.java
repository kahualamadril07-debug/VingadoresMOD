package com.fiskmods.heroes.asm.transformers;

import com.fiskmods.heroes.common.network.Side;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTEntity extends SHClassTransformer {
   public CTEntity() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.entity.Entity");
      this.patchMethod("d", "moveEntity", "(DDD)V", this::moveEntity);
      this.patchMethod("C", "onEntityUpdate", "()V", this::onEntityUpdate);
      this.sideOnly(Side.CLIENT);
      this.rerouteReturn("Y", "getShadowSize", "()F", 174, this::getShadowSize);
      this.patchMethod("c", "getBrightnessForRender", "(F)I", this::getBrightnessForRender);
   }

   public boolean moveEntity(InsnList in, InsnList out) {
      int success = 0;
      boolean skipStart = false;
      boolean skipEnd = false;
      boolean endSection = false;

      for (int i = 0; i < in.size(); i++) {
         AbstractInsnNode node = in.get(i);
         if (node.getOpcode() == 4 && node.getNext() != null && node.getNext().getOpcode() == 96 && node.getNext().getNext() instanceof FieldInsnNode) {
            FieldInsnNode fieldNode = (FieldInsnNode)node.getNext().getNext();
            if (fieldNode.name.equals(map("d", "nextStepDistance")) && fieldNode.desc.equals("I") && fieldNode.getOpcode() == 181) {
               success++;
               out.add(new VarInsnNode(25, 0));
               out.add(node);
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "getStepDistance", "(L" + varEntity + ";I)F", false));
               out.add(new InsnNode(139));
               continue;
            }
         }

         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (!endSection
               && methodNode.owner.equals(map("qi", "net/minecraft/profiler/Profiler"))
               && methodNode.name.equals(map("b", "endSection"))
               && methodNode.desc.equals("()V")) {
               endSection = true;
               AbstractInsnNode loc = node.getPrevious().getPrevious().getPrevious();
               out.insertBefore(loc, new VarInsnNode(25, 0));
               out.insertBefore(loc, new VarInsnNode(24, 3));
               out.insertBefore(loc, new VarInsnNode(24, 15));
               out.insertBefore(loc, new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "moveEntityStepDown", "(L" + varEntity + ";DD)D", false));
               out.insertBefore(loc, new VarInsnNode(57, 3));
            }

            if (!skipStart
               && methodNode.owner.equals(varAABB)
               && methodNode.name.equals(map("d", "offset"))
               && methodNode.desc.equals("(DDD)L" + varAABB + ";")) {
               i++;
               success++;
               skipStart = true;
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "noClipCollide", "(L" + varEntity + ";DDD)V", false));
               out.add(new InsnNode(177));
               continue;
            }
         }

         if (!skipEnd && node instanceof FieldInsnNode) {
            FieldInsnNode fieldNode = (FieldInsnNode)node;
            if (fieldNode.getOpcode() == 180 && fieldNode.name.equals(map("C", "boundingBox")) && fieldNode.desc.equals("L" + varAABB + ";")) {
               success++;
               skipEnd = true;
               continue;
            }
         }

         out.add(node);
      }

      return success >= 3 && endSection;
   }

   public boolean onEntityUpdate(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.name.equals(map("ao", "isSprinting")) && methodNode.desc.equals("()Z")) {
               success = true;
               out.add(node);
               out.add(new VarInsnNode(25, 0));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "shouldProduceSprintParticles", "(ZL" + varEntity + ";)Z", false));
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }

   public void getShadowSize(InsnList out) {
      out.add(new VarInsnNode(25, 0));
      out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getShadowHeight", "(FL" + varEntity + ";)F", false));
   }

   public boolean getBrightnessForRender(InsnList in, InsnList out) {
      boolean success = false;
      int startIndex = -1;
      int endIndex = -1;

      for (int i = 0; i < in.size(); i++) {
         AbstractInsnNode node = in.get(i);
         if (i + 9 < in.size()) {
            AbstractInsnNode endNode = in.get(i + 9);
            if (endNode instanceof VarInsnNode && ((VarInsnNode)endNode).var == 6 && endNode.getOpcode() == 54) {
               startIndex = i;
               endIndex = i + 9;
               success = true;
               out.add(new VarInsnNode(25, 0));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getBrightnessY", "(L" + varEntity + ";)I", false));
            }
         }

         if (i < startIndex || i >= endIndex) {
            out.add(node);
         }
      }

      return success;
   }
}
