package com.fiskmods.heroes.common.entity.effect;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public abstract class AbstractEntityBlastEffect extends AbstractEntityCastEffect {
   public Entity anchorEntity;

   public AbstractEntityBlastEffect(World world) {
      super(world);
   }

   public AbstractEntityBlastEffect(World world, EntityLivingBase caster, Entity entity, Vec3 vec3) {
      super(world, caster, vec3);
      this.anchorEntity = entity;
   }

   @Override
   public void writeSpawnData(ByteBuf buf) {
      super.writeSpawnData(buf);
      buf.writeInt(this.anchorEntity != null ? this.anchorEntity.func_145782_y() : -1);
   }

   @Override
   public void readSpawnData(ByteBuf buf) {
      super.readSpawnData(buf);
      this.anchorEntity = this.field_70170_p.func_73045_a(buf.readInt());
   }
}
