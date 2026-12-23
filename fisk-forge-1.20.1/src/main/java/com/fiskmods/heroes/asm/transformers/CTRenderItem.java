package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTRenderItem extends SHClassTransformer {
   public CTRenderItem() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.client.renderer.entity.RenderItem");
      this.patchMethod(
         "renderDroppedItem",
         "renderDroppedItem",
         "(Lxk;Lrf;IFFFFI)V",
         "(Lnet/minecraft/entity/item/EntityItem;Lnet/minecraft/util/IIcon;IFFFFI)V",
         this::renderDroppedItem
      );
   }

   public boolean renderDroppedItem(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.name.equals(map("a", "bindTexture")) && methodNode.desc.equals("(L" + varResourceLocation + ";)V")) {
               success = true;
               out.add(node);
               out.add(new VarInsnNode(25, 0));
               out.add(new VarInsnNode(25, 1));
               out.add(
                  new MethodInsnNode(
                     182, map("bny", "net/minecraft/client/renderer/entity/RenderItem"), map("b", "bindEntityTexture"), "(L" + varEntity + ";)V", false
                  )
               );
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }
}
