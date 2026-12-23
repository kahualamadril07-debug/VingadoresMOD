package com.fiskmods.heroes.common.entity.effect;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

public abstract class AbstractEntityBlastEffect extends AbstractEntityCastEffect {
   public Entity anchorEntity;

   public AbstractEntityBlastEffect(Level world) {
      super(world);
   }

   public AbstractEntityBlastEffect(Level world, LivingEntity caster, Entity entity, Vec3 vec3) {
      super(world, caster, vec3);
      this.anchorEntity = entity;
   }

   @Override
   public void writeSpawnData(ByteBuf buf) {
      super.writeSpawnData(buf);
      buf.writeInt(this.anchorEntity != null ? this.anchorEntity.getEntityId() : -1);
   }

   @Override
   public void readSpawnData(ByteBuf buf) {
      super.readSpawnData(buf);
      this.anchorEntity = this.worldObj.getEntityByID(buf.readInt());
   }
}
