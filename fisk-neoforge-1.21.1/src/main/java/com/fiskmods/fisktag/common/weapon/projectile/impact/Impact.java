package com.fiskmods.fisktag.common.weapon.projectile.impact;

import com.fiskmods.fisktag.common.projectile.behavior.ProjectileBehaviorFT;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.ProjectileEntry;
import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Port fiel de Impact (1.7.10). */
public interface Impact {
   boolean handleEntityCollision(
      SimulatedProjectile var1, FiskTagWeapon var2, ProjectileEntry var3, ProjectileBehaviorFT var4, Entity var5, Vec3 var6, Vec3 var7, int var8
   );

   boolean handleOtherCollision(
      SimulatedProjectile var1, FiskTagWeapon var2, ProjectileEntry var3, ProjectileBehaviorFT var4, Level var5, Object var6, Vec3 var7, Vec3 var8, int var9
   );

   void handleBlockCollision(
      SimulatedProjectile var1, FiskTagWeapon var2, ProjectileEntry var3, ProjectileBehaviorFT var4, Level var5, ProjectileTarget var6, Vec3 var7
   );

   void read(JsonReader var1, String var2, JsonToken var3) throws IOException;

   static Impact read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return ImpactType.NORMAL.impact.get();
      }

      Impact impact = null;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("type") && in.peek() == JsonToken.STRING) {
               try {
                  impact = ImpactType.valueOf(name = in.nextString()).impact.get();
               } catch (IllegalArgumentException e) {
                  HeroPackEngine.warnWithPath("Unknown weapon projectile impact type '{}'", name);
               }
               continue;
            }

            if (impact != null) {
               impact.read(in, name, in.peek());
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return impact != null ? impact : ImpactType.NORMAL.impact.get();
   }
}
