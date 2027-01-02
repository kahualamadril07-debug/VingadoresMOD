package com.fiskmods.fisktag.common.weapon.projectile.impact;

import com.fiskmods.fisktag.common.projectile.behavior.ProjectileBehaviorFT;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.ProjectileEntry;
import com.fiskmods.heroes.common.projectile.ProjectileRay;
import com.fiskmods.heroes.common.projectile.ProjectileRenderType;
import com.fiskmods.heroes.common.projectile.ProjectileSimulator;
import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.fiskmods.heroes.util.Vectors;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ImpactLightning (1.7.10): rotações de Vec3 mutavel viram xRot/yRot/zRot encadeados (mesmos valores). */
public class ImpactLightning extends ImpactNormal {
   private float range = 2.0F;
   private float speed = 4.0F;
   private float hitRadius = 0.1F;
   private int trailLength = 4;
   private int maxBounces = 5;
   private boolean piercing;

   public ImpactLightning() {
   }

   @Override
   public boolean handleEntityCollision(
      SimulatedProjectile projectile,
      FiskTagWeapon weapon,
      ProjectileEntry e,
      ProjectileBehaviorFT behavior,
      Entity entity,
      Vec3 hitVec,
      Vec3 direction,
      int sideHit
   ) {
      super.handleEntityCollision(projectile, weapon, e, behavior, entity, hitVec, direction, sideHit);
      this.handle(projectile, entity.level(), hitVec, direction, weapon, e, behavior, null);
      return true;
   }

   @Override
   public void handleBlockCollision(
      SimulatedProjectile projectile,
      FiskTagWeapon weapon,
      ProjectileEntry e,
      ProjectileBehaviorFT behavior,
      Level world,
      ProjectileTarget target,
      Vec3 direction
   ) {
      super.handleBlockCollision(projectile, weapon, e, behavior, world, target, direction);
      this.handle(projectile, world, target.toVec3(), direction, weapon, e, behavior, target.sideHit);
   }

   private void handle(
      SimulatedProjectile projectile,
      Level world,
      Vec3 target,
      Vec3 direction,
      FiskTagWeapon weapon,
      ProjectileEntry e,
      ProjectileBehaviorFT behavior,
      Integer sideHit
   ) {
      if (behavior.data == null) {
         behavior.data = 0;
      }

      if (!world.isClientSide && (Integer)behavior.data <= this.maxBounces) {
         Vec3 src = Vectors.add(target, Vectors.multiply(direction, -0.5));
         float a = 90.0F;

         for (int i = 0; i == 0 || i == 1 && world.random.nextBoolean(); i++) {
            Vec3 dir = Vectors.multiply(direction, -1.0);
            dir = dir.xRot((world.random.nextFloat() * 2.0F - 1.0F) * a);
            dir = dir.yRot((world.random.nextFloat() * 2.0F - 1.0F) * a);
            dir = dir.zRot((world.random.nextFloat() * 2.0F - 1.0F) * a);
            dir = dir.normalize();
            Vec3 dst = Vectors.add(src, Vectors.multiply(dir, this.range));
            ProjectileRay ray = ProjectileRay.castTowards(projectile.ray.getShooter(), src, dst, this.speed, 0.0, this.hitRadius);
            ProjectileBehaviorFT newBehavior = new ProjectileBehaviorFT(weapon, e, behavior.isScoped());
            newBehavior.data = (Integer)behavior.data + 1;
            ProjectileSimulator.get(world)
               .add(ray.setTrailLength(this.trailLength).setPiercing(this.piercing), newBehavior, ProjectileRenderType.FISKTAG_LASER_UNANCHORED);
         }
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("range") && next == JsonToken.NUMBER) {
         this.range = (float)in.nextDouble();
      } else if (name.equals("speed") && next == JsonToken.NUMBER) {
         this.speed = (float)in.nextDouble();
      } else if (name.equals("hitRadius") && next == JsonToken.NUMBER) {
         this.hitRadius = (float)in.nextDouble();
      } else if (name.equals("trail") && next == JsonToken.NUMBER) {
         this.trailLength = (int)in.nextDouble();
      } else if (name.equals("maxBounces") && next == JsonToken.NUMBER) {
         this.maxBounces = (int)in.nextDouble();
      } else if (name.equals("piercing") && next == JsonToken.BOOLEAN) {
         this.piercing = in.nextBoolean();
      } else {
         super.read(in, name, next);
      }
   }
}
