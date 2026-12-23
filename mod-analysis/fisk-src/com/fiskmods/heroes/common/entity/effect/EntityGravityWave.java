package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.common.data.world.SHMapData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityGravityWave extends AbstractEntityCastEffect {
   public float radius;
   public float gravity;
   public int sideHit;
   public boolean includeCaster;

   public EntityGravityWave(World world) {
      super(world);
   }

   public EntityGravityWave(World world, EntityLivingBase caster, Vec3 vec3, int side, float r, float amount, boolean include) {
      super(world, caster, vec3);
      this.radius = r;
      this.gravity = amount;
      this.sideHit = side;
      this.includeCaster = include;
   }

   public void func_70071_h_() {
      if (this.field_70173_aa == 1) {
         SHMapData data = SHMapData.get(this.field_70170_p);
         AxisAlignedBB aabb = this.field_70121_D.func_72314_b(this.radius, this.radius, this.radius);

         for (Entity entity : this.field_70170_p.func_72839_b(this, aabb)) {
            if (this.includeCaster || entity != this.casterEntity && entity.field_70153_n != this.casterEntity) {
               data.setGravity(entity, this.gravity);
            }
         }
      }

      if (this.field_70173_aa > 30) {
         this.func_70106_y();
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
