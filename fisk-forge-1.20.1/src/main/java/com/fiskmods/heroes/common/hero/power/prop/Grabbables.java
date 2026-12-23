package com.fiskmods.heroes.common.hero.power.prop;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.common.entity.EntityTentacle;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.EntityHanging;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.IProjectile;
import net.minecraft.world.level.entity.item.EntityItem;
import net.minecraft.world.level.entity.projectile.EntityArrow;

public class Grabbables {
   public static final Grabbables ALL = new Grabbables(true, true, true, true);
   public final boolean mobs;
   public final boolean items;
   public final boolean projectiles;
   public final boolean inanimates;

   public Grabbables(boolean mobs, boolean items, boolean projectiles, boolean inanimates) {
      this.mobs = mobs;
      this.items = items;
      this.projectiles = projectiles;
      this.inanimates = inanimates;
   }

   public boolean canGrab(Entity entity) {
      if (!(entity instanceof EntityHanging)
         && !(entity instanceof EntityTentacle)
         && (!(entity instanceof AbstractArrow) || !SHReflection.inGroundField.get((AbstractArrow)entity))) {
         if (entity instanceof LivingEntity) {
            return this.mobs;
         } else if (entity instanceof ItemEntity) {
            return this.items;
         } else {
            return entity instanceof IProjectile ? this.projectiles : this.inanimates;
         }
      } else {
         return false;
      }
   }

   public static Grabbables read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         return null;
      }

      boolean mobs = true;
      boolean items = true;
      boolean projectiles = true;
      boolean inanimates = true;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (in.peek() == JsonToken.BOOLEAN) {
               switch (name) {
                  case "mobs":
                     mobs = in.nextBoolean();
                     continue;
                  case "items":
                     items = in.nextBoolean();
                     continue;
                  case "projectiles":
                     projectiles = in.nextBoolean();
                     continue;
                  case "inanimates":
                     inanimates = in.nextBoolean();
                     continue;
                  default:
                     in.skipValue();
                     continue;
               }
            }
         }

         in.skipValue();
      }

      in.endObject();
      return new Grabbables(mobs, items, projectiles, inanimates);
   }
}
