package com.fiskmods.heroes.common.event;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.entity.projectile.EntityGrenade;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;

/** Port fiel de GrenadeExplodeEvent (1.7.10): evento cancelável de explosão de granada — campos originais mutáveis. */
public class GrenadeExplodeEvent extends Event {
   public final Level world;
   public final Entity exploder;
   public final EntityGrenade grenade;
   public final DamageProfile profile;
   public final boolean affectsUser;
   public double x;
   public double y;
   public double z;
   public float radius;
   private boolean canceled;

   public GrenadeExplodeEvent(Level world, Entity exploder, EntityGrenade grenade, DamageProfile profile, boolean affectsUser, float radius, double x, double y, double z) {
      this.world = world;
      this.exploder = exploder;
      this.grenade = grenade;
      this.profile = profile;
      this.affectsUser = affectsUser;
      this.radius = radius;
      this.x = x;
      this.y = y;
      this.z = z;
   }

   // fiel: cancelamento (1.7.10 Forge bus cancelável — flag própria no NeoForge)
   public void setCanceled(boolean canceled) {
      this.canceled = canceled;
   }

   public boolean wasCanceled() {
      return this.canceled;
   }
}
