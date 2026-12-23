package com.fiskmods.heroes.common.world.sfx;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.hero.HeroTracker;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

public class SmokeExplosion {
   public SmokeExplosion() {
   }

   public static void execute(Level world, double x, double y, double z) {
      float r = 2.5F;
      AABB aabb = AABB.getBoundingBox(x - r, y - r / 2.0F, z - r, x + r, y + r / 2.0F, z + r);
      List<LivingEntity> list = world.getEntitiesWithinAABB(LivingEntity.class, aabb);
      Vec3 vec3 = Vec3.createVectorHelper(x, y, z);

      for (LivingEntity entity : list) {
         if (HeroTracker.has(entity)) {
            double dx = entity.posX - x;
            double dz = entity.posZ - z;
            double dy = (entity.posY + entity.height / 2.0F - y) * 2.0;
            float dist = Mth.sqrt_double(dx * dx + dy * dy + dz * dz) / r;
            if (dist <= 1.0F) {
               StatusEffect.add(entity, StatEffect.STEALTH, Mth.ceiling_float_int(100.0F + dist * 60.0F), 0);
            }
         }
      }

      world.playSoundEffect(x, y, z, SHSounds.ENTITY_SMOKEBOMB_FIZZ.toString(), 2.0F, 0.9F + world.rand.nextFloat() * 0.2F);
      SFXType.SMOKE_EXPLOSION.execute(world, x, y, z, 128.0, buf -> {
         buf.writeFloat((float)x);
         buf.writeFloat((float)y);
         buf.writeFloat((float)z);
      });
   }

   public static void executeClient(Level world, ByteBuf buf) {
      float x = buf.readFloat();
      float y = buf.readFloat();
      float z = buf.readFloat();
      float spread = 0.3F;

      for (int i = 0; i < 300; i++) {
         double motX = world.rand.nextFloat() * 2.0F - 1.0F;
         double motY = world.rand.nextFloat() * 2.0F - 1.0F;
         double motZ = world.rand.nextFloat() * 2.0F - 1.0F;
         Vec3 v = Vec3.createVectorHelper(motX, motY, motZ).normalize();
         SHParticleType.THICK_SMOKE.spawn(x, y, z, v.xCoord * spread, v.yCoord * spread * 0.5, v.zCoord * spread, 128.0);
      }
   }
}
