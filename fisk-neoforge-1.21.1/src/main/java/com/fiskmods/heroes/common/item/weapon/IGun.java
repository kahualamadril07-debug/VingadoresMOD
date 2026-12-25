package com.fiskmods.heroes.common.item.weapon;

/** Port fiel de IGun (1.7.10). Comportamento completo na fase 3. */
public interface IGun {

   // fiel: setBulletType (NBT "BulletType" — lógica original; Bullet na fase 3 lote bullet)
   static net.minecraft.world.item.ItemStack setBulletType(net.minecraft.world.item.ItemStack stack, Object type) {
      if (type == null) {
         com.fiskmods.heroes.util.SaveHelper.getOrCreateTag(stack).remove("BulletType");
      } else {
         com.fiskmods.heroes.util.SaveHelper.getOrCreateTag(stack).putString("BulletType", type.toString());
      }

      return stack;
   }

}
