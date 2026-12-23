package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.FieldNode;

public class CTPotion extends SHClassTransformer {
   public CTPotion() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.potion.Potion");
      this.patchField("a", "potionTypes", "[Lrv;", "[Lnet/minecraft/potion/Potion;", this::potionTypes);
   }

   public boolean potionTypes(FieldNode field) {
      field.access &= -17;
      return true;
   }
}
