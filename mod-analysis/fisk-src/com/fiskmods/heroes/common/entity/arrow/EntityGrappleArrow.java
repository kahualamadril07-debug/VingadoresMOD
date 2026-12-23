package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.entity.EntityGrappleRope;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityGrappleArrow extends EntityTrickArrow {
   public float fireSpread;

   public EntityGrappleArrow(World world) {
      super(world);
   }

   public EntityGrappleArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityGrappleArrow(World world, EntityLivingBase shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityGrappleArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected void init(EntityLivingBase shooter, boolean horizontalBow) {
      super.init(shooter, horizontalBow);
      this.field_70158_ak = true;
      this.field_70155_l = 20.0;
   }

   public void update(EntityPlayer player, Hero hero, ItemStack heldItem) {
      if (!this.getIsCableCut()) {
         if (heldItem == null || heldItem.func_77973_b() != ModItems.compoundBow || player.field_70733_aJ > 0.0F) {
            this.setIsCableCut(true);
            player.field_70170_p.func_72956_a(player, SHSounds.ENTITY_ARROW_GRAPPLE_DISCONNECT.toString(), 1.0F, 0.8F);
         }

         if (this.field_70254_i && (!(this instanceof EntityVineArrow) || !((EntityVineArrow)this).getIsSnake())) {
            Entity e = player;
            Vec3 v = Vec3.func_72443_a(
                  this.field_70165_t - player.field_70165_t, this.field_70163_u - player.field_70163_u, this.field_70161_v - player.field_70161_v
               )
               .func_72432_b();
            double d = 0.9;
            double d1 = 0.35;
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
   public void func_70100_b_(EntityPlayer player) {
      if (this.getIsCableCut()) {
         super.func_70100_b_(player);
      }
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      if (mop.field_72308_g != null && mop.field_72308_g != this.getShooter()) {
         this.field_70250_c = this.getShooter();
         if (this.func_70027_ad() && this.canTargetEntity(mop.field_72308_g)) {
            SHHelper.ignite(mop.field_72308_g, 5);
         }

         if (mop.field_72308_g instanceof EntityLivingBase && !(mop.field_72308_g instanceof EntityEnderman)) {
            this.handlePostDamageEffects((EntityLivingBase)mop.field_72308_g);
            if (this.field_70250_c instanceof EntityPlayerMP && mop.field_72308_g != this.field_70250_c && mop.field_72308_g instanceof EntityPlayer) {
               ((EntityPlayerMP)this.field_70250_c).field_71135_a.func_147359_a(new S2BPacketChangeGameState(6, 0.0F));
            }
         }

         this.func_85030_a("random.bowhit", 1.0F, 1.2F / (this.field_70146_Z.nextFloat() * 0.2F + 0.9F));
         if (this.canTargetEntity(mop.field_72308_g)) {
            this.func_70106_y();
         }
      }
   }

   @Override
   public void func_70071_h_() {
      super.func_70071_h_();
      if (!this.getIsCableCut() && (this.getShooter() == null || !this.getShooter().func_70089_S())) {
         this.setIsCableCut(true);
      }

      if (this.func_70027_ad()) {
         if (this.fireSpread < 1.0F) {
            this.fireSpread += 0.025F;
            this.fireSpread = MathHelper.func_76131_a(this.fireSpread, 0.0F, 1.0F);
         } else if (!this.getIsCableCut()) {
            this.setIsCableCut(true);
         }
      }
   }

   @Override
   protected int getLifespan() {
      return 6000;
   }

   public boolean func_70027_ad() {
      return this.fireSpread > 0.0F && !this.getIsCableCut() || super.func_70027_ad();
   }

   @Override
   public void inEntityUpdate(EntityLivingBase living) {
      super.inEntityUpdate(living);
      if (this.getShooter() instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)this.getShooter();
         if (!this.getIsCableCut()) {
            if (player.func_70694_bm() == null || player.func_70694_bm().func_77973_b() != ModItems.compoundBow || player.field_70733_aJ > 0.0F) {
               this.setIsCableCut(true);
               player.field_70170_p.func_72956_a(player, SHSounds.ENTITY_ARROW_GRAPPLE_DISCONNECT.toString(), 1.0F, 0.8F);
            }

            if (this.field_70169_q == this.field_70165_t && this.field_70167_r == this.field_70163_u && this.field_70166_s == this.field_70161_v) {
               player.field_70143_R = 0.0F;
               player.field_70159_w = player.field_70159_w + (this.field_70165_t - player.field_70165_t) / 60.0;
               player.field_70181_x = player.field_70181_x + (this.field_70163_u - player.field_70163_u) / 60.0;
               player.field_70179_y = player.field_70179_y + (this.field_70161_v - player.field_70161_v) / 60.0;
               if (player.func_70032_d(living) > 10.0F) {
                  living.field_70143_R = 0.0F;
                  living.field_70159_w = living.field_70159_w + (player.field_70165_t - this.field_70165_t) / 100.0;
                  living.field_70181_x = living.field_70181_x + (player.field_70163_u - this.field_70163_u) / 100.0;
                  living.field_70179_y = living.field_70179_y + (player.field_70161_v - this.field_70161_v) / 100.0;
               }
            }

            this.field_70170_p.func_72838_d(this.makeCable(living, player));
         }
      }
   }

   public EntityGrappleRope makeCable(EntityLivingBase living, EntityPlayer player) {
      return new EntityGrappleRope(this.field_70170_p, living, player);
   }

   @Override
   protected void func_70088_a() {
      super.func_70088_a();
      this.field_70180_af.func_75682_a(19, (byte)0);
   }

   public boolean getIsCableCut() {
      return this.field_70180_af.func_75683_a(19) > 0;
   }

   public void setIsCableCut(boolean flag) {
      this.field_70180_af.func_75692_b(19, (byte)(flag ? 1 : 0));
   }

   @Override
   public void func_70037_a(NBTTagCompound nbt) {
      super.func_70037_a(nbt);
      this.setIsCableCut(nbt.func_74767_n("IsCableCut"));
      this.fireSpread = nbt.func_74760_g("FireSpread");
   }

   @Override
   public void func_70014_b(NBTTagCompound nbt) {
      super.func_70014_b(nbt);
      nbt.func_74757_a("IsCableCut", this.getIsCableCut());
      nbt.func_74776_a("FireSpread", this.fireSpread);
   }
}
