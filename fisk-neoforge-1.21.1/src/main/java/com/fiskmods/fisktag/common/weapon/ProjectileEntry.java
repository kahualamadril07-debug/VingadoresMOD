package com.fiskmods.fisktag.common.weapon;

import com.fiskmods.fisktag.common.weapon.projectile.FTProjectile;
import com.fiskmods.fisktag.common.weapon.projectile.FTProjectileType;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ProjectileEntry (1.7.10). */
public class ProjectileEntry {
   public final FTProjectile projectile;
   public final RotationOffset offset;
   public final int amount;
   public final float spread;

   public ProjectileEntry(FTProjectile projectile, RotationOffset offset, int amount, float spread) {
      this.projectile = projectile;
      this.offset = offset;
      this.amount = amount;
      this.spread = spread;
   }

   public void shoot(LivingEntity entity, FiskTagWeapon weapon, Vec3 src, float charge) {
      double d = weapon.spread.apply(entity, this.spread);
      Vec3 v = null;
      if (d == 0.0) {
         v = this.offset.get(entity);
      } else {
         d = Math.toRadians(d);
      }

      for (int i = 0; i < this.amount; i++) {
         this.projectile
            .shoot(
               entity,
               weapon,
               this,
               src,
               d == 0.0 ? v : this.offset.get(entity, (float)(d * (Math.random() * 2.0 - 1.0)), (float)(d * (Math.random() * 2.0 - 1.0))),
               charge
            );
      }
   }

   public static ProjectileEntry read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return null;
      }

      FTProjectile projectile = null;
      RotationOffset offset = RotationOffset.ZERO;
      int amount = 1;
      float spread = 0.0F;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("type") && in.peek() == JsonToken.STRING) {
               try {
                  projectile = FTProjectileType.valueOf(name = in.nextString()).projectile.get();
               } catch (IllegalArgumentException e) {
                  HeroPackEngine.warnWithPath("Unknown FiskTag Projectile '{}'", name);
               }
               continue;
            }

            if (name.equals("amount") && in.peek() == JsonToken.NUMBER) {
               amount = (int)in.nextDouble();
               continue;
            }

            if (name.equals("spread") && in.peek() == JsonToken.NUMBER) {
               spread = (float)in.nextDouble();
               continue;
            }

            if (name.equals("offset")) {
               offset = RotationOffset.read(in);
               continue;
            }

            if (projectile != null) {
               projectile.read(in, name, in.peek());
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return projectile == null ? null : new ProjectileEntry(projectile, offset, amount, spread);
   }
}
