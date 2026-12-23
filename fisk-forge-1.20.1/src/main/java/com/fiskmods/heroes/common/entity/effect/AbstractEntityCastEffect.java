package com.fiskmods.heroes.common.entity.effect;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

public abstract class AbstractEntityCastEffect extends AbstractEntityEffect {
   public LivingEntity casterEntity;

   public AbstractEntityCastEffect(Level world) {
      super(world);
   }

   public AbstractEntityCastEffect(Level world, LivingEntity caster, Vec3 vec3) {
      super(world);
      this.casterEntity = caster;
      this.setLocationAndAngles(vec3.xCoord, vec3.yCoord, vec3.zCoord, 0.0F, 0.0F);
   }

   public boolean shouldRenderInPass(int pass) {
      return pass == 1;
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.casterEntity != null ? this.casterEntity.getEntityId() : -1);
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.worldObj.getEntityByID(buf.readInt());
      if (entity instanceof LivingEntity) {
         this.casterEntity = (LivingEntity)entity;
      }
   }
}
