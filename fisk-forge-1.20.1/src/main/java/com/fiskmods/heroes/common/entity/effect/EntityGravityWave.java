package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.common.data.world.SHMapData;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public class EntityGravityWave extends AbstractEntityCastEffect {
   public float radius;
   public float gravity;
   public int sideHit;
   public boolean includeCaster;

   public EntityGravityWave(Level world) {
      super(world);
   }

   public EntityGravityWave(Level world, LivingEntity caster, Vec3 vec3, int side, float r, float amount, boolean include) {
      super(world, caster, vec3);
      this.radius = r;
      this.gravity = amount;
      this.sideHit = side;
      this.includeCaster = include;
   }

   public void onUpdate() {
      if (this.tickCount == 1) {
         SHMapData data = SHMapData.get(this.level);
         AABB aabb = this.getBoundingBox().expand(this.radius, this.radius, this.radius);

         for (Entity entity : this.level.getEntities(this, aabb)) {
            if (this.includeCaster || entity != this.casterEntity && entity.riddenByEntity != this.casterEntity) {
               data.setGravity(entity, this.gravity);
            }
         }
      }

      if (this.tickCount > 30) {
         this.discard();
      }
   }

   @Override
   public void writeSpawnData(ByteBuf buf) {
      super.writeSpawnData(buf);
      buf.writeFloat(this.radius);
      buf.writeFloat(this.gravity);
      buf.writeByte(this.sideHit);
      buf.writeBoolean(this.includeCaster);
   }

   @Override
   public void readSpawnData(ByteBuf buf) {
      super.readSpawnData(buf);
      this.radius = buf.readFloat();
      this.gravity = buf.readFloat();
      this.sideHit = buf.readByte();
      this.includeCaster = buf.readBoolean();
   }
}
