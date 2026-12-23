package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.entity.EntityGrappleRope;
import com.fiskmods.heroes.common.network.MessageGrappleArrowCut;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class EntityVineArrow extends EntityGrappleArrow {
   public EntityVineArrow(World world) {
      super(world);
   }

   public EntityVineArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityVineArrow(World world, EntityLivingBase shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityVineArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   public void func_70071_h_() {
      super.func_70071_h_();
      this.update();
      if (this.getIsSnake()) {
         for (Entity entity : this.field_70170_p.func_72839_b(this, this.field_70121_D)) {
            if (entity instanceof EntityLivingBase) {
               AxisAlignedBB aabb = entity.field_70121_D.func_72329_c();
               aabb.field_72337_e = aabb.field_72338_b + this.field_70131_O;
               if (aabb.func_72326_a(this.field_70121_D)) {
                  entity.func_70097_a(ModDamageSources.SNAKE, Rule.DMG_SNAKE.get());
               }
            }
         }
      }
   }

   @Override
   public void inEntityUpdate(EntityLivingBase living) {
      if (!this.getIsSnake()) {
         super.inEntityUpdate(living);
         boolean prev = this.getIsCableCut();
         this.update();
         if (this.getIsCableCut() && !prev) {
            SHNetworkManager.wrapper.sendToDimension(new MessageGrappleArrowCut(living, this), living.field_71093_bK);
         }
      } else {
         this.field_70173_aa++;
         if (++this.field_70252_j == 1200) {
            this.func_70106_y();
         }
      }
   }

   protected void update() {
      if (!this.field_70170_p.field_72995_K
         && this.field_70252_j > 0
         && !this.getIsSnake()
         && !this.getIsCableCut()
         && this.field_70146_Z.nextInt(Math.max(100 - this.field_70252_j, 10)) == 0) {
         this.setIsCableCut(true);
         this.field_70170_p.func_72956_a(this.getShooter(), SHSounds.ENTITY_ARROW_VINE_SNAP.toString(), 1.0F, 0.8F);
      }
   }

   @Override
   public EntityGrappleRope makeCable(EntityLivingBase living, EntityPlayer player) {
      return super.makeCable(living, player).setColor(3558691, 2702363);
   }

   @Override
   public void func_70037_a(NBTTagCompound nbt) {
      super.func_70037_a(nbt);
      this.setIsSnake(nbt.func_74767_n("Snake"));
   }

   @Override
   public void func_70014_b(NBTTagCompound nbt) {
      super.func_70014_b(nbt);
      nbt.func_74757_a("Snake", this.getIsSnake());
   }

   @Override
   protected void func_70088_a() {
      super.func_70088_a();
      this.field_70180_af.func_75682_a(20, (byte)0);
   }

   public boolean getIsSnake() {
      return this.field_70180_af.func_75683_a(20) > 0;
   }

   public void setIsSnake(boolean flag) {
      this.field_70180_af.func_75692_b(20, (byte)(flag ? 1 : 0));
   }
}
