package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityGrapplingPair extends AbstractEntityGrapplingHook {
   public EntityGrapplingPair(World world) {
      super(world);
   }

   public EntityGrapplingPair(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityGrapplingPair(World world, EntityLivingBase shooter, Entity entity) {
      super(world, shooter);
      this.hookedEntity = entity;
   }

   @Override
   protected int getLifespan() {
      return 100;
   }

   @Override
   public Entity getAttachment() {
      return this.hookedEntity;
   }

   @Override
   public void updateAll(EntityPlayer player, HeroIteration iter, ItemStack heldItem) {
      this.update(player);
   }

   public void update(Entity e) {
      if (this.hookedEntity == e && this.field_70254_i) {
         Vec3 v = Vec3.func_72443_a(this.field_70165_t - e.field_70165_t, this.field_70163_u - e.field_70163_u, this.field_70161_v - e.field_70161_v)
            .func_72432_b();
         double d = 0.9;
         double d1 = 0.35;
         v = Vectors.multiply(v, Math.min(this.func_70032_d(e) / 4.0F, 1.0F) * d1);
         e.field_70159_w = e.field_70159_w * d + v.field_72450_a;
         e.field_70181_x = e.field_70181_x * d + v.field_72448_b;
         e.field_70179_y = e.field_70179_y * d + v.field_72449_c;
         if (e.field_70181_x >= 0.0 || v.field_72448_b >= 0.0) {
            e.field_70143_R = 0.0F;
         }
      }
   }

   @Override
   public void onUpdateInternal() {
      if (this.hookedEntity != null) {
         if (!this.hookedEntity.func_70089_S()) {
            this.hookedEntity = null;
         } else if (!(this.hookedEntity instanceof EntityPlayer)) {
            this.update(this.hookedEntity);
         }
      }

      if (this.field_70254_i && this.grappleTimer < 1.0F) {
         this.grappleTimer = Math.min(this.grappleTimer + 0.2F, 1.0F);
      }
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
   }
}
