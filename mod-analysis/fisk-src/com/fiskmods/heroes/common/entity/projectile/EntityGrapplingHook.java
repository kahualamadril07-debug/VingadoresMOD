package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityGrapplingHook extends AbstractEntityGrapplingHook {
   public EntityGrapplingHook(World world) {
      super(world);
   }

   public EntityGrapplingHook(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityGrapplingHook(World world, EntityLivingBase shooter) {
      super(world, shooter);
   }

   @Override
   public void updateAll(EntityPlayer player, HeroIteration iter, ItemStack heldItem) {
      if (player == this.getShooter()) {
         if (heldItem == null
            || heldItem.func_77973_b() != ModItems.grapplingGun
            || player.field_110158_av == 1
            || iter != null && !iter.hero.hasPermission(player, "USE_GRAPPLING_GUN")
            || Vars.GLIDING.get(player)) {
            this.func_70106_y();
         }

         if (this.field_70254_i || this.hookedEntity != null) {
            Entity e = player;
            Vec3 v = Vec3.func_72443_a(
                  this.field_70165_t - player.field_70165_t, this.field_70163_u - player.field_70163_u, this.field_70161_v - player.field_70161_v
               )
               .func_72432_b();
            double d = 0.9;
            double d1 = 0.35;
            if (this.hookedEntity != null) {
               e = this.hookedEntity;
               d1 *= -0.7;
            }

            v = Vectors.multiply(v, Math.min(this.func_70032_d(player) / 4.0F, 1.0F) * d1);
            e.field_70159_w = e.field_70159_w * d + v.field_72450_a;
            e.field_70181_x = e.field_70181_x * d + v.field_72448_b;
            e.field_70179_y = e.field_70179_y * d + v.field_72449_c;
            if (e.field_70181_x >= 0.0 || v.field_72448_b >= 0.0) {
               e.field_70143_R = 0.0F;
            }
         }
      }
   }

   @Override
   public void onUpdateInternal() {
      for (Entity e : this.field_70170_p.field_72996_f) {
         if (e instanceof EntityGrapplingHook && !(e instanceof EntityGrapplingPair)) {
            EntityGrapplingHook hook = (EntityGrapplingHook)e;
            if (hook != this && hook.func_70089_S() && hook.getShooter() == this.getShooter()) {
               if (hook.field_70173_aa <= this.field_70173_aa) {
                  this.func_70106_y();
                  return;
               }

               hook.func_70106_y();
            }
         }
      }

      if ((this.field_70254_i || this.hookedEntity != null) && this.grappleTimer < 1.0F) {
         this.grappleTimer = Math.min(this.grappleTimer + 0.2F, 1.0F);
      }

      if (this.hookedEntity != null) {
         if (!this.hookedEntity.field_70128_L) {
            this.field_70165_t = this.hookedEntity.field_70165_t;
            this.field_70163_u = this.hookedEntity.field_70121_D.field_72338_b + this.hookedEntity.field_70131_O / 2.0F;
            this.field_70161_v = this.hookedEntity.field_70161_v;
            return;
         }

         this.hookedEntity = null;
      }
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      if (!this.field_70170_p.field_72995_K && this.hookedEntity == null && mop.field_72308_g != null && mop.field_72308_g != this.getShooter()) {
         this.hookWithNotify(mop.field_72308_g);
      }
   }
}
