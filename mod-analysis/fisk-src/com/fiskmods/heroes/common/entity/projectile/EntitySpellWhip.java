package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityContainer;
import com.fiskmods.heroes.common.entity.effect.EntitySpellDuplicate;
import com.fiskmods.heroes.common.hero.power.prop.WhipDamage;
import com.fiskmods.heroes.common.network.MessageHookEntity;
import com.fiskmods.heroes.util.SHHelper;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntitySpellWhip extends EntityThrowable implements IEntityAdditionalSpawnData, MessageHookEntity.IHookingEntity {
   private final EntityContainer<Entity> targetContainer = new EntityContainer<>(Entity.class, this);
   public EntityLivingBase casterEntity;
   public float stretch;
   public float prevStretch;
   public float whipPull;
   public float prevWhipPull;
   private WhipDamage whipDamage = new WhipDamage();

   public EntitySpellWhip(World world) {
      super(world);
      this.field_70158_ak = true;
   }

   public EntitySpellWhip(World world, EntityLivingBase entity, WhipDamage damage) {
      super(world, entity);
      this.setCaster(entity);
      this.field_70158_ak = true;
      this.whipDamage = damage;
   }

   protected void func_70088_a() {
      this.field_70180_af.func_75682_a(2, "");
   }

   public String getCasterUUID() {
      return this.field_70180_af.func_75681_e(2);
   }

   public void setCasterUUID(String uuid) {
      this.field_70180_af.func_75692_b(2, uuid);
   }

   public void setCaster(EntityLivingBase caster) {
      this.casterEntity = caster;
      this.setCasterUUID(caster.func_110124_au().toString());
   }

   public EntityLivingBase getCaster() {
      if (this.casterEntity != null) {
         return this.casterEntity;
      }

      try {
         UUID uuid = UUID.fromString(this.getCasterUUID());
         return this.casterEntity = uuid == null ? null : this.field_70170_p.func_152378_a(uuid);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   public Entity getTarget() {
      return this.targetContainer.get();
   }

   protected float func_70185_h() {
      return 0.025F;
   }

   protected float func_70182_d() {
      return 2.5F;
   }

   public boolean func_70027_ad() {
      return false;
   }

   public boolean shouldRenderInPass(int pass) {
      return pass == 1;
   }

   @Override
   public void hook(Entity entity) {
      this.targetContainer.set(entity);
   }

   public void func_70071_h_() {
      super.func_70071_h_();
      this.prevStretch = this.stretch;
      this.prevWhipPull = this.whipPull;
      EntityLivingBase caster = this.getCaster();
      Entity hooked = this.targetContainer.get();
      if (hooked != null && this.stretch < 1.0F) {
         this.stretch += 0.5F;
      }

      if (!(this.whipPull >= 1.0F) && caster != null) {
         if (this.whipPull > 0.0F || caster.field_82175_bq && this.field_70173_aa > 10) {
            this.whipPull += 0.25F;
         }

         if (caster.field_70733_aJ > 0.0F && caster.field_70732_aI == 0.0F && hooked != null) {
            double d0 = caster.field_70165_t - this.field_70165_t;
            double d1 = caster.field_70163_u - this.field_70163_u;
            double d2 = caster.field_70161_v - this.field_70161_v;
            double d3 = MathHelper.func_76133_a(d0 * d0 + d1 * d1 + d2 * d2);
            hooked.field_70159_w += d0 / d3 * 2.0;
            hooked.field_70181_x += d1 / d3 / 2.0;
            hooked.field_70179_y += d2 / d3 * 2.0;
         }

         if (!this.field_70170_p.field_72995_K) {
            if (hooked != null) {
               if (this.field_70173_aa % this.whipDamage.getBurnFrequency() == 0) {
                  hooked.field_70172_ad = 0;
                  this.whipDamage.burnProfile.apply(hooked, SHHelper.filterDuplicate(caster), ModDamageSources.ELDRITCH_WHIP, false);
               }

               double d = 0.5;
               hooked.field_70159_w *= d;
               hooked.field_70179_y *= d;
            }

            if (caster.field_70128_L
               || !caster.func_70089_S()
               || this.func_70068_e(caster) > 1024.0
               || caster.func_70694_bm() != null
               || Vars.SHIELD_BLOCKING.get(caster)) {
               this.func_70106_y();
               return;
            }
         }

         if (hooked != null) {
            if (!hooked.field_70128_L) {
               this.field_70165_t = hooked.field_70165_t;
               this.field_70163_u = hooked.field_70121_D.field_72338_b + hooked.field_70131_O / 2.0F;
               this.field_70161_v = hooked.field_70161_v;
               return;
            }

            this.targetContainer.set(null);
         }
      } else {
         super.func_70106_y();
      }
   }

   public boolean func_70039_c(NBTTagCompound nbt) {
      return this.getCaster() instanceof EntityPlayer && super.func_70039_c(nbt);
   }

   public void func_70037_a(NBTTagCompound nbt) {
      super.func_70037_a(nbt);
      nbt.func_74782_a("Target", this.targetContainer.writeToNBT(new NBTTagCompound()));
      if (nbt.func_150297_b("WhipDamage", 10)) {
         this.whipDamage.readEntityFromNBT(nbt.func_74775_l("WhipDamage"));
      }

      if (nbt.func_150297_b("OwnerUUID", 8)) {
         String s = nbt.func_74779_i("OwnerUUID");
         if (s.length() > 0) {
            this.setCasterUUID(s);
         }
      }
   }

   public void func_70014_b(NBTTagCompound nbt) {
      super.func_70014_b(nbt);
      this.targetContainer.readFromNBT(nbt.func_74775_l("Target"));
      nbt.func_74782_a("WhipDamage", this.whipDamage.writeEntityToNBT(new NBTTagCompound()));
      if (this.getCasterUUID() != null) {
         nbt.func_74778_a("OwnerUUID", this.getCasterUUID());
      }
   }

   protected void func_70184_a(MovingObjectPosition mop) {
      if (this.targetContainer.get() == null) {
         if (SHHelper.shouldIgnoreCollision(this.field_70170_p, mop)) {
            return;
         }

         if (mop.field_72308_g != null) {
            if (!this.field_70170_p.field_72995_K && mop.field_72308_g != this.casterEntity) {
               if (mop.field_72308_g instanceof EntitySpellDuplicate) {
                  EntitySpellDuplicate entity = (EntitySpellDuplicate)mop.field_72308_g;
                  if (entity.isOwner(this.casterEntity)) {
                     return;
                  }

                  if (this.casterEntity instanceof EntitySpellDuplicate && ((EntitySpellDuplicate)this.casterEntity).isOwner(entity.getOwner())) {
                     return;
                  }
               } else if (this.casterEntity instanceof EntitySpellDuplicate && ((EntitySpellDuplicate)this.casterEntity).isOwner(mop.field_72308_g)) {
                  return;
               }

               this.hookWithNotify(mop.field_72308_g);
               this.whipDamage.damageProfile.apply(mop.field_72308_g, SHHelper.filterDuplicate(this.casterEntity), ModDamageSources.ELDRITCH_WHIP, false);
            }
         } else {
            this.field_70159_w = this.field_70181_x = this.field_70179_y = 0.0;
            if (!this.field_70170_p.field_72995_K) {
               this.func_70106_y();
            }
         }
      }
   }

   public void func_70106_y() {
      if (this.whipPull == 0.0F) {
         this.whipPull += 0.25F;
      }
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.field_70170_p.func_73045_a(buf.readInt());
      if (entity instanceof EntityLivingBase) {
         this.casterEntity = (EntityLivingBase)entity;
      }

      this.targetContainer.readSpawnData(buf);
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.casterEntity != null ? this.casterEntity.func_145782_y() : -1);
      this.targetContainer.writeSpawnData(buf);
   }
}
