package com.fiskmods.fisktag.common.weapon.projectile;

import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.ProjectileEntry;
import com.fiskmods.heroes.common.entity.SHEntities;
import com.fiskmods.heroes.common.entity.projectile.EntityGrenade;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Port fiel de FTProjectileGrenade (1.7.10): ctor da granada vira SHEntities.GRENADE + initGrenade; func_70186_c vira setDeltaMovement(dir*vel). */
public class FTProjectileGrenade implements FTProjectile {
   private boolean isInstant;
   private boolean affectsUser;
   private int fuseTime = 50;
   private float radius = 5.0F;
   private float speed = 1.5F;

   public FTProjectileGrenade() {
   }

   @Override
   public void shoot(LivingEntity entity, FiskTagWeapon weapon, ProjectileEntry e, Vec3 src, Vec3 dir, float charge) {
      if (!entity.level().isClientSide) {
         EntityGrenade grenade = new EntityGrenade(SHEntities.GRENADE.get(), entity.level());
         grenade.initGrenade(entity, weapon.damageProfile, this.isInstant, this.affectsUser, this.fuseTime, this.radius);
         grenade.setDeltaMovement(dir.x * this.speed, dir.y * this.speed, dir.z * this.speed);
         grenade.tempServerData = weapon;
         entity.level().addFreshEntity(grenade);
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
