package com.fiskmods.heroes.common.event;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.world.GrenadeExplosion;
import net.minecraftforge.fml.common.eventhandler.Cancelable;
import net.minecraftforge.fml.common.eventhandler.Event;
import javax.annotation.Nullable;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.level.Level;

@Cancelable
public class GrenadeExplodeEvent extends Event {
   public final Level world;
   @Nullable
   public final Entity exploder;
   public final GrenadeExplosion.GrenadeInfo info;
   public final DamageProfile profile;
   public boolean affectsUser;
   public float radius;
   public double x;
   public double y;
   public double z;

   public GrenadeExplodeEvent(
      Level world, Entity exploder, GrenadeExplosion.GrenadeInfo info, DamageProfile profile, boolean affectsUser, float radius, double x, double y, double z
   ) {
      this.world = world;
      this.exploder = exploder;
      this.info = info;
      this.profile = profile;
      this.affectsUser = affectsUser;
      this.radius = radius;
      this.x = x;
      this.y = y;
      this.z = z;
   }
}
