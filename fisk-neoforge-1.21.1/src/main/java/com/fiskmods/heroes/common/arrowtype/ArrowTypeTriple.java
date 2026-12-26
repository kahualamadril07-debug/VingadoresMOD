package com.fiskmods.heroes.common.arrowtype;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import java.util.Random;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de ArrowTypeTriple (1.7.10): flecha tripla (3 disparos com spread).
 * NOTA (1.21.1/lote entity): o damage-meta do item original não existe — o
 * tipo delegado vive em onShoot; shoot base completo no lote entity.
 */
public class ArrowTypeTriple<T extends EntityTrickArrow> extends ArrowType<T> {
   private final ArrowType arrowType;
   private final double spread;

   public ArrowTypeTriple(ArrowType<T> type, double d) {
      super(type.entity);
      this.arrowType = type;
      this.spread = d;
   }

   @Override
   public T shoot(Level world, LivingEntity shooter, BlockSource source, ItemStack bow, ItemStack arrow, float f) {
      if (world.isClientSide()) {
         return null;
      }

      boolean horizontal = shooter != null && Vars.HORIZONTAL_BOW.get(shooter);
      Random rand = new Random();
      T entity = null;
      arrow = arrow.copy();

      for (int i = 0; i < 3; i++) {
         entity = super.shoot(world, shooter, source, bow, arrow, f);
         if (entity != null && i > 0) {
            Vec3 motion = entity.getDeltaMovement();
            double mx = motion.x + (rand.nextDouble() - 0.5) * this.spread;
            double mz = motion.z + (rand.nextDouble() - 0.5) * this.spread;
            double my = horizontal ? motion.y : motion.y + (rand.nextDouble() - 0.5) * this.spread;
            entity.setDeltaMovement(mx, my, mz);
         }
      }

      return entity;
   }

   @Override
   public void onShoot(LivingEntity shooter, BlockSource source, T entity, ItemStack bow, ItemStack arrow, float f) {
      this.arrowType.onShoot(shooter, source, entity, bow, arrow, f);
   }
}
