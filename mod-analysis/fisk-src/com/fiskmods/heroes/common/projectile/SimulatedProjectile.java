package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehavior;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class SimulatedProjectile extends Projectile {
   public final ProjectileBehavior behavior;
   public final ProjectileRenderType renderType;
   private final Collection<EntityPlayerMP> trackingPlayers = new ArrayList<>();
   private final Set<Object> impacts = new HashSet<>();

   public SimulatedProjectile(short id, ProjectileRay ray, ProjectileBehavior behavior, ProjectileRenderType renderType) {
      super(id, ray);
      this.behavior = behavior;
      this.renderType = renderType;
   }

   @Override
   public void handleBlockCollision(World world, ProjectileTarget target, Vec3 direction) {
      this.behavior.handleBlockCollision(this, world, target, direction);
   }

   @Override
   public boolean handleEntityCollision(Entity entity, Vec3 hitVec, Vec3 direction, int sideHit) {
      boolean flag = this.impacts.add(entity.func_145782_y()) && this.behavior.handleEntityCollision(this, entity, hitVec, direction, sideHit);
      return flag && !this.ray.isPiercing();
   }

   @Override
   public boolean handleOtherCollision(World world, Object obj, Vec3 hitVec, Vec3 direction, int sideHit) {
      boolean flag = this.impacts.add(obj) && this.behavior.handleOtherCollision(this, world, obj, hitVec, direction, sideHit);
      return flag && (!this.ray.isPiercing() || obj instanceof CollisionObject && !((CollisionObject)obj).canPierce(this));
   }

   public void addTrackingPlayers(Collection<EntityPlayerMP> trackingPlayers) {
      this.trackingPlayers.addAll(trackingPlayers);
   }

   public Collection<EntityPlayerMP> getTrackingPlayers() {
      return Collections.unmodifiableCollection(this.trackingPlayers);
   }
}
