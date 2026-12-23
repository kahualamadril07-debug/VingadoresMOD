package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTRendererLivingEntity extends SHClassTransformer {
   public CTRendererLivingEntity() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.client.renderer.entity.RendererLivingEntity");
      this.patchMethod("a", "doRender", "(L" + varLivingBase + ";DDDFF)V", this::doRender);
   }

   public boolean doRender(InsnList in, InsnList out) {
      FieldInsnNode lastField = null;
      boolean success = false;
      boolean success1 = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node.getOpcode() == 180 && node instanceof FieldInsnNode) {
            lastField = (FieldInsnNode)node;
         } else if (node instanceof VarInsnNode) {
            VarInsnNode varNode = (VarInsnNode)node;
            if (node.getOpcode() == 56 && lastField != null && lastField.owner.equals(varLivingBase)) {
               if (!success && lastField.name.equals(map("aE", "prevLimbSwingAmount"))) {
                  success = true;
                  out.add(new VarInsnNode(25, 1));
                  out.add(new MethodInsnNode(184, "com/fiskmods/heroes/client/model/ModelHelper", "getLimbSwingAmount", "(FL" + varLivingBase + ";)F", false));
                  out.add(node);
                  continue;
               }

               if (!success1 && lastField.name.equals(map("aF", "limbSwingAmount"))) {
                  success1 = true;
                  out.add(new VarInsnNode(25, 1));
                  out.add(new MethodInsnNode(184, "com/fiskmods/heroes/client/model/ModelHelper", "getLimbSwing", "(FL" + varLivingBase + ";)F", false));
                  out.add(node);
                  continue;
               }
            }

            if (node.getOpcode() >= 54 && node.getOpcode() <= 86) {
               lastField = null;
            }
         }

         out.add(node);
      }

      return success && success1;
   }
}
