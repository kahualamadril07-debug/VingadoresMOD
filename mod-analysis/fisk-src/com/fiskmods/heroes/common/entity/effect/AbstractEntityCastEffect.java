package com.fiskmods.heroes.common.entity.effect;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public abstract class AbstractEntityCastEffect extends AbstractEntityEffect {
   public EntityLivingBase casterEntity;

   public AbstractEntityCastEffect(World world) {
      super(world);
   }

   public AbstractEntityCastEffect(World world, EntityLivingBase caster, Vec3 vec3) {
      super(world);
      this.casterEntity = caster;
      this.func_70012_b(vec3.field_72450_a, vec3.field_72448_b, vec3.field_72449_c, 0.0F, 0.0F);
   }

   public boolean shouldRenderInPass(int pass) {
      return pass == 1;
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.casterEntity != null ? this.casterEntity.func_145782_y() : -1);
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.field_70170_p.func_73045_a(buf.readInt());
      if (entity instanceof EntityLivingBase) {
         this.casterEntity = (EntityLivingBase)entity;
      }
   }
}
