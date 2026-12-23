package com.fiskmods.fisktag.common.weapon.projectile;

import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.ProjectileEntry;
import com.fiskmods.heroes.common.entity.projectile.EntityGrenade;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;

public class FTProjectileGrenade implements FTProjectile {
   private boolean isInstant;
   private boolean affectsUser;
   private int fuseTime = 50;
   private float radius = 5.0F;
   private float speed = 1.5F;

   public FTProjectileGrenade() {
   }

   @Override
   public void shoot(EntityLivingBase entity, FiskTagWeapon weapon, ProjectileEntry e, Vec3 src, Vec3 dir, float charge) {
      if (!entity.field_70170_p.field_72995_K) {
         EntityGrenade grenade = new EntityGrenade(
            entity.field_70170_p, entity, weapon.damageProfile, this.isInstant, this.affectsUser, this.fuseTime, this.radius
         );
         grenade.func_70186_c(dir.field_72450_a, dir.field_72448_b, dir.field_72449_c, this.speed, 0.0F);
         grenade.tempServerData = weapon;
         entity.field_70170_p.func_72838_d(grenade);
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("isInstant") && next == JsonToken.BOOLEAN) {
         this.isInstant = in.nextBoolean();
      } else if (name.equals("affectsUser") && next == JsonToken.BOOLEAN) {
         this.affectsUser = in.nextBoolean();
      } else if (name.equals("fuseTime") && next == JsonToken.NUMBER) {
         this.fuseTime = (int)in.nextDouble();
      } else if (name.equals("radius") && next == JsonToken.NUMBER) {
         this.radius = (float)in.nextDouble();
      } else if (name.equals("speed") && next == JsonToken.NUMBER) {
         this.speed = (float)in.nextDouble();
      } else {
         in.skipValue();
      }
   }
}
