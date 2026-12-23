package com.fiskmods.heroes.common.entity.effect;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityLightningCast extends AbstractEntityBlastEffect {
   protected int doExplosion;

   public EntityLightningCast(World world) {
      super(world);
   }

   public EntityLightningCast(World world, EntityLivingBase caster, Entity entity, Vec3 vec3, int explode) {
      super(world, caster, entity, vec3);
      this.doExplosion = explode;
   }

   public void func_70071_h_() {
      if (this.doExplosion > 0) {
         if (this.field_70170_p.field_72995_K) {
            if ((this.doExplosion & 1) == 1) {
               this.field_70170_p.func_72869_a("largeexplode", this.field_70165_t, this.field_70163_u, this.field_70161_v, 0.0, 0.0, 0.0);
            }
         } else if ((this.doExplosion & 2) == 2) {
            this.func_85030_a("random.explode", 6.0F, 0.6F + this.field_70146_Z.nextFloat() * 0.2F);
         }

         this.doExplosion = 0;
      }

      if (this.field_70173_aa > 7) {
         this.func_70106_y();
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
