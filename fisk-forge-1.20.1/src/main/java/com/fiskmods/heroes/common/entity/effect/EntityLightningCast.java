package com.fiskmods.heroes.common.entity.effect;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

public class EntityLightningCast extends AbstractEntityBlastEffect {
   protected int doExplosion;

   public EntityLightningCast(Level world) {
      super(world);
   }

   public EntityLightningCast(Level world, LivingEntity caster, Entity entity, Vec3 vec3, int explode) {
      super(world, caster, entity, vec3);
      this.doExplosion = explode;
   }

   public void onUpdate() {
      if (this.doExplosion > 0) {
         if (this.worldObj.isRemote) {
            if ((this.doExplosion & 1) == 1) {
               this.worldObj.spawnParticle("largeexplode", this.posX, this.posY, this.posZ, 0.0, 0.0, 0.0);
            }
         } else if ((this.doExplosion & 2) == 2) {
            this.playSound("random.explode", 6.0F, 0.6F + this.rand.nextFloat() * 0.2F);
         }

         this.doExplosion = 0;
      }

      if (this.ticksExisted > 7) {
         this.setDead();
      }
   }

   @Override
   public void writeSpawnData(ByteBuf buf) {
      super.writeSpawnData(buf);
      buf.writeByte(this.doExplosion);
   }

   @Override
   public void readSpawnData(ByteBuf buf) {
      super.readSpawnData(buf);
      this.doExplosion = buf.readByte();
   }
}
