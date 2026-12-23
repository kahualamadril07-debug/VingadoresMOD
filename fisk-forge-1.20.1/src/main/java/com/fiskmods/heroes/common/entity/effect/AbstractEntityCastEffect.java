package com.fiskmods.heroes.common.entity.effect;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public abstract class AbstractEntityCastEffect extends AbstractEntityEffect {
   public LivingEntity casterEntity;

   public AbstractEntityCastEffect(Level world) {
      super(world);
   }

   public AbstractEntityCastEffect(Level world, LivingEntity caster, Vec3 vec3) {
      super(world);
      this.casterEntity = caster;
      this.moveTo(vec3.x, vec3.y, vec3.z, 0.0F, 0.0F);
   }

   public boolean shouldRenderInPass(int pass) {
      return pass == 1;
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.casterEntity != null ? this.casterEntity.getId() : -1);
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.level.getEntityByID(buf.readInt());
      if (entity instanceof LivingEntity) {
         this.casterEntity = (LivingEntity)entity;
      }
   }
}
