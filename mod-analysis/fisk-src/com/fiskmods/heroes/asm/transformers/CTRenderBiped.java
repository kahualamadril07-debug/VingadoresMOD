package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTRenderBiped extends SHClassTransformer {
   public CTRenderBiped() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.client.renderer.entity.RenderBiped");
      this.patchMethod("a", "doRender", "(Lsw;DDDFF)V", "(Lnet/minecraft/entity/EntityLiving;DDDFF)V", this::doRender);
   }

   public boolean doRender(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof LdcInsnNode) {
            LdcInsnNode ldcNode = (LdcInsnNode)node;
            if (ldcNode.cst instanceof Double && (Double)ldcNode.cst == 0.125) {
               success = true;
               out.add(new VarInsnNode(25, 1));
               out.add(node);
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getScaledSneakOffset", "(L" + varLivingBase + ";D)D", false));
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }
}
