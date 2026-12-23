package com.fiskmods.heroes.common.arrowtype;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import java.util.Random;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ArrowTypeTriple<T extends EntityTrickArrow> extends ArrowType<T> {
   private final ArrowType arrowType;
   private final double spread;

   public ArrowTypeTriple(ArrowType<T> type, double d) {
      super(type.entity);
      this.arrowType = type;
      this.spread = d;
   }

   @Override
   public T shoot(World world, EntityLivingBase shooter, IBlockSource source, ItemStack bow, ItemStack arrow, float f) {
      if (world.field_72995_K) {
         return null;
      }

      boolean horizontal = shooter != null && Vars.HORIZONTAL_BOW.get(shooter);
      Random rand = new Random();
      T entity = null;
      arrow = arrow.func_77946_l();
      arrow.func_77964_b(ArrowType.getIdFromArrow(this.arrowType));

      for (int i = 0; i < 3; i++) {
         entity = super.shoot(world, shooter, source, bow, arrow, f);
         if (entity != null && i > 0) {
            entity.field_70159_w = entity.field_70159_w + (rand.nextDouble() - 0.5) * this.spread;
            entity.field_70179_y = entity.field_70179_y + (rand.nextDouble() - 0.5) * this.spread;
            if (!horizontal) {
               entity.field_70181_x = entity.field_70181_x + (rand.nextDouble() - 0.5) * this.spread;
            }
         }
      }

      return entity;
   }

   @Override
   public void onShoot(EntityLivingBase shooter, IBlockSource source, T entity, ItemStack bow, ItemStack arrow, float f) {
      arrow = arrow.func_77946_l();
      arrow.func_77964_b(ArrowType.getIdFromArrow(this.arrowType));
      this.arrowType.onShoot(shooter, source, entity, bow, arrow, f);
   }
}
