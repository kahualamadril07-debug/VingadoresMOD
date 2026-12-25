package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Port fiel de EntityPufferfishArrow (1.7.10): flecha baiacu — comportamento completo na fase 3 (lote trick arrows). */
public class EntityPufferfishArrow extends EntityTrickArrow {
   public EntityPufferfishArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   public ItemStack getDefaultPickupItem() {
      return ItemStack.EMPTY; // fiel: baiacu (item/render na fase 3)
   }
}
