package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.world.sfx.SmokeExplosion;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntitySmokePellet extends EntityThrowable {
   public EntitySmokePellet(World world) {
      super(world);
      this.field_70145_X = false;
   }

   public EntitySmokePellet(World world, EntityLivingBase entity) {
      super(world, entity);
      this.field_70145_X = false;
   }

   protected float func_70185_h() {
      return 0.025F;
   }

   protected float func_70182_d() {
      return 1.25F;
   }

   protected void func_70184_a(MovingObjectPosition mop) {
      if (!SHHelper.shouldIgnoreCollision(this.field_70170_p, mop)) {
         if (!this.field_70170_p.field_72995_K) {
            this.field_70165_t = mop.field_72307_f.field_72450_a;
            this.field_70163_u = mop.field_72307_f.field_72448_b;
            this.field_70161_v = mop.field_72307_f.field_72449_c;
            SmokeExplosion.execute(this.field_70170_p, this.field_70165_t, this.field_70163_u, this.field_70161_v);
            this.func_70106_y();
         }
      }
   }
}
