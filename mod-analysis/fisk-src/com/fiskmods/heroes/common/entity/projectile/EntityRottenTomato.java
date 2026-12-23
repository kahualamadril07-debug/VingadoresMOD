package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.SHHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityBreakingFX;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

public class EntityRottenTomato extends EntityThrowable {
   public EntityRottenTomato(World world) {
      super(world);
   }

   public EntityRottenTomato(World world, EntityLivingBase entity) {
      super(world, entity);
   }

   public EntityRottenTomato(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   protected void func_70184_a(MovingObjectPosition mop) {
      if (!SHHelper.shouldIgnoreCollision(this.field_70170_p, mop)) {
         if (!this.field_70170_p.field_72995_K) {
            if (mop.field_72313_a == MovingObjectType.ENTITY) {
               this.field_70170_p.func_72960_a(this, (byte)17);
               mop.field_72308_g.func_70097_a(DamageSource.func_76356_a(this, this.func_85052_h()), 0.0F);
            }

            this.func_70106_y();
         } else if (mop.field_72313_a == MovingObjectType.BLOCK) {
            this.field_70165_t = mop.field_72307_f.field_72450_a;
            this.field_70163_u = mop.field_72307_f.field_72448_b;
            this.field_70161_v = mop.field_72307_f.field_72449_c;
            this.func_70103_a((byte)17);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public void func_70103_a(byte b) {
      if (b == 17 && this.field_70170_p.field_72995_K) {
         for (int i = 0; i < 8; i++) {
            SHParticlesClient.spawnParticleClient(
               new EntityBreakingFX(this.field_70170_p, this.field_70165_t, this.field_70163_u, this.field_70161_v, ModItems.rottenTomato), 16.0
            );
         }
      }

      super.func_70103_a(b);
   }
}
