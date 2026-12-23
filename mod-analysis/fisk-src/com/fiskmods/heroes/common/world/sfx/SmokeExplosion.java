package com.fiskmods.heroes.common.world.sfx;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.hero.HeroTracker;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class SmokeExplosion {
   public SmokeExplosion() {
   }

   public static void execute(World world, double x, double y, double z) {
      float r = 2.5F;
      AxisAlignedBB aabb = AxisAlignedBB.func_72330_a(x - r, y - r / 2.0F, z - r, x + r, y + r / 2.0F, z + r);
      List<EntityLivingBase> list = world.func_72872_a(EntityLivingBase.class, aabb);
      Vec3 vec3 = Vec3.func_72443_a(x, y, z);

      for (EntityLivingBase entity : list) {
         if (HeroTracker.has(entity)) {
            double dx = entity.field_70165_t - x;
            double dz = entity.field_70161_v - z;
            double dy = (entity.field_70163_u + entity.field_70131_O / 2.0F - y) * 2.0;
            float dist = MathHelper.func_76133_a(dx * dx + dy * dy + dz * dz) / r;
            if (dist <= 1.0F) {
               StatusEffect.add(entity, StatEffect.STEALTH, MathHelper.func_76123_f(100.0F + dist * 60.0F), 0);
            }
         }
      }

      world.func_72908_a(x, y, z, SHSounds.ENTITY_SMOKEBOMB_FIZZ.toString(), 2.0F, 0.9F + world.field_73012_v.nextFloat() * 0.2F);
      SFXType.SMOKE_EXPLOSION.execute(world, x, y, z, 128.0, buf -> {
         buf.writeFloat((float)x);
         buf.writeFloat((float)y);
         buf.writeFloat((float)z);
      });
   }

   public static void executeClient(World world, ByteBuf buf) {
      float x = buf.readFloat();
      float y = buf.readFloat();
      float z = buf.readFloat();
      float spread = 0.3F;

      for (int i = 0; i < 300; i++) {
         double motX = world.field_73012_v.nextFloat() * 2.0F - 1.0F;
         double motY = world.field_73012_v.nextFloat() * 2.0F - 1.0F;
         double motZ = world.field_73012_v.nextFloat() * 2.0F - 1.0F;
         Vec3 v = Vec3.func_72443_a(motX, motY, motZ).func_72432_b();
         SHParticleType.THICK_SMOKE.spawn(x, y, z, v.field_72450_a * spread, v.field_72448_b * spread * 0.5, v.field_72449_c * spread, 128.0);
      }
   }
}
