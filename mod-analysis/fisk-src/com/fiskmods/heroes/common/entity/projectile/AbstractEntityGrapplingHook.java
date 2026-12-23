package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.network.MessageHookEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public abstract class AbstractEntityGrapplingHook extends EntityProjectile implements MessageHookEntity.IHookingEntity {
   public Entity hookedEntity;
   public float grappleTimer;
   public float prevGrappleTimer;

   public AbstractEntityGrapplingHook(World world) {
      super(world);
      this.field_70158_ak = true;
      this.field_70155_l = 20.0;
   }

   public AbstractEntityGrapplingHook(World world, double x, double y, double z) {
      super(world, x, y, z);
      this.field_70158_ak = true;
      this.field_70155_l = 20.0;
   }

   public AbstractEntityGrapplingHook(World world, EntityLivingBase shooter) {
      super(world, shooter);
      this.field_70158_ak = true;
      this.field_70155_l = 20.0;
   }

   public void updateAll(EntityPlayer player, HeroIteration iter, ItemStack heldItem) {
   }

   @Override
   public float getVelocityFactor() {
      return 4.0F;
   }

   @Override
   protected float getGravityVelocity() {
      return 0.02F;
   }

   @Override
   protected int getLifespan() {
      return 6000;
   }

   @Override
   public void hook(Entity entity) {
      this.hookedEntity = entity;
      this.field_70254_i = false;
   }

   public Entity getAttachment() {
      return this.getShooter();
   }

   @Override
   public void func_70071_h_() {
      super.func_70071_h_();
      this.prevGrappleTimer = this.grappleTimer;
      if (this.getShooter() != null) {
         if (this.getShooter().func_70089_S()) {
            this.onUpdateInternal();
         } else {
            this.func_70106_y();
         }
      }
   }

   public abstract void onUpdateInternal();

   public float func_70013_c(float f) {
      int x = MathHelper.func_76128_c(this.field_70165_t);
      int y = MathHelper.func_76128_c(this.field_70121_D.field_72338_b);
      int z = MathHelper.func_76128_c(this.field_70161_v);
      if (this.getShooter() != null) {
         x = MathHelper.func_76128_c(this.getShooter().field_70165_t);
         y = MathHelper.func_76128_c(this.getShooter().field_70121_D.field_72338_b);
         z = MathHelper.func_76128_c(this.getShooter().field_70161_v);
      }

      return this.field_70170_p.func_72899_e(x, 0, z) ? this.field_70170_p.func_72801_o(x, y, z) : 0.0F;
   }

   @Override
   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.field_70250_c != null ? this.field_70250_c.func_145782_y() : -1);
      buf.writeInt(this.hookedEntity != null ? this.hookedEntity.func_145782_y() : -1);
   }

   @Override
   public void readSpawnData(ByteBuf buf) {
      this.field_70250_c = this.field_70170_p.func_73045_a(buf.readInt());
      this.hookedEntity = this.field_70170_p.func_73045_a(buf.readInt());
   }
}
