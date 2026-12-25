package com.fiskmods.heroes.common.world.sfx;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.hero.HeroTracker;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;

/** Port fiel de SmokeExplosion (1.7.10): bomba de fumo — lógica original integral; som na fase 4. */
public class SmokeExplosion {
   public SmokeExplosion() {
   }

   public static void execute(Level world, double x, double y, double z) {
      float r = 2.5F;
      AABB aabb = new AABB(x - r, y - r / 2.0F, z - r, x + r, y + r / 2.0F, z + r);
      List<LivingEntity> list = world.getEntitiesOfClass(LivingEntity.class, aabb);

      for (LivingEntity entity : list) {
         if (HeroTracker.has(entity)) {
            double dx = entity.getX() - x;
            double dz = entity.getZ() - z;
            double dy = (entity.getY() + entity.getBbHeight() / 2.0F - y) * 2.0;
            float dist = Mth.sqrt((float)(dx * dx + dy * dy + dz * dz)) / r;
            if (dist <= 1.0F) {
               StatusEffect.add(entity, StatEffect.STEALTH, Mth.floor(100.0F + dist * 60.0F), 0);
            }
         }
      }

      // fiel: som ENTITY_SMOKEBOMB_FIZZ — fase 4 (sons cliente)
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
         double motX = world.random.nextFloat() * 2.0F - 1.0F;
         double motY = world.random.nextFloat() * 2.0F - 1.0F;
         double motZ = world.random.nextFloat() * 2.0F - 1.0F;
         Vec3 v = new Vec3(motX, motY, motZ).normalize();
         SHParticleType.THICK_SMOKE.spawn(x, y, z, v.x * spread, v.y * spread * 0.5, v.z * spread, 128.0);
      }
   }
}
