package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTInventoryPlayer extends SHClassTransformer {
   public CTInventoryPlayer() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.entity.player.InventoryPlayer");
      this.rerouteReturn("h", "getCurrentItem", "()L" + varItemStack + ";", 176, this::getMainHandItem);
   }

   public void getMainHandItem(InsnList out) {
      out.add(new VarInsnNode(25, 0));
      out.add(
         new MethodInsnNode(
            184,
            "com/fiskmods/heroes/asm/ASMHooks",
            "getCurrentItem",
            "(L" + varItemStack + ";L" + map("yx", "net/minecraft/entity/player/InventoryPlayer") + ";)L" + varItemStack + ";",
            false
         )
      );
   }
}
