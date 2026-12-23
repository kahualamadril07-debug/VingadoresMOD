package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.network.MessageHookEntity;
import com.fiskmods.heroes.util.Vectors;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityStickyWeb extends AbstractEntityWeb implements MessageHookEntity.IHookingEntity {
   public EntityLivingBase hitEntity;
   public int maxLifespan;
   public Vec3 hitOffset;
   public float yawOffset;

   public EntityStickyWeb(World world) {
      super(world);
   }

   public EntityStickyWeb(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityStickyWeb(World world, EntityLivingBase shooter, int dissolve, int side) {
      super(world, shooter, null, side);
      this.maxLifespan = dissolve;
   }

   @Override
   public void hook(Entity entity) {
      this.hitEntity = (EntityLivingBase)entity;
   }

   @Override
   protected boolean isInGround() {
      return this.field_70254_i || this.hitEntity != null;
   }

   @Override
   public int getLifespan() {
      return this.maxLifespan;
   }

   @Override
   public void func_70071_h_() {
      super.func_70071_h_();
      if (this.hitEntity != null) {
         this.field_70158_ak = true;
         if (!this.hitEntity.field_70128_L) {
            this.field_70165_t = this.hitEntity.field_70165_t;
            this.field_70163_u = this.hitEntity.field_70121_D.field_72338_b + this.hitEntity.field_70131_O / 2.0F;
            this.field_70161_v = this.hitEntity.field_70161_v;
            if (this.hitOffset != null && this.hitOffset.field_72448_b < 0.5) {
               SHEntityData.getData(this.hitEntity).webSlowness++;
            }
         } else {
            this.func_70106_y();
         }
      }
   }

   @Override
   protected void updatePosition() {
      if (this.hitEntity == null) {
         super.updatePosition();
      } else {
         this.field_70159_w = this.field_70181_x = this.field_70179_y = 0.0;
         this.func_70107_b(this.field_70165_t, this.field_70163_u, this.field_70161_v);
      }
   }

   @Override
   public boolean canImpactEntity(Entity entity) {
      return true;
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      if (this.hitEntity == null && mop.field_72308_g != this.getShooter() && mop.field_72308_g instanceof EntityLivingBase) {
         this.yawOffset = mop.field_72308_g instanceof EntityLivingBase
            ? ((EntityLivingBase)mop.field_72308_g).field_70761_aq
            : mop.field_72308_g.field_70177_z;
         this.hitOffset = Vectors.rotateAroundY(
            Vec3.func_72443_a(mop.field_72308_g.field_70165_t, mop.field_72308_g.field_70121_D.field_72338_b, mop.field_72308_g.field_70161_v)
               .func_72444_a(mop.field_72307_f),
            Math.toRadians(this.yawOffset)
         );
         double d = this.hitOffset.field_72448_b;
         this.hitOffset.field_72448_b = 0.0;
         this.hitOffset = this.hitOffset.func_72432_b();
         this.hitOffset.field_72448_b = Math.max(Math.min(d, mop.field_72308_g.field_70131_O - 0.4F), 0.0);
         this.hookWithNotify(mop.field_72308_g);
      }
   }

   @Override
   public void func_70037_a(NBTTagCompound nbt) {
      super.func_70037_a(nbt);
      this.maxLifespan = nbt.func_74762_e("Lifespan");
   }

   @Override
   public void func_70014_b(NBTTagCompound nbt) {
      super.func_70014_b(nbt);
      nbt.func_74768_a("Lifespan", this.maxLifespan);
   }

   @Override
   public void writeSpawnData(ByteBuf buf) {
      super.writeSpawnData(buf);
      buf.writeInt(this.hitEntity != null ? this.hitEntity.func_145782_y() : -1);
      buf.writeInt(this.maxLifespan);
   }

   @Override
   public void readSpawnData(ByteBuf buf) {
      super.readSpawnData(buf);
      Entity entity = this.field_70170_p.func_73045_a(buf.readInt());
      if (entity instanceof EntityLivingBase) {
         this.hitEntity = (EntityLivingBase)entity;
      }

      this.maxLifespan = buf.readInt();
   }
}
