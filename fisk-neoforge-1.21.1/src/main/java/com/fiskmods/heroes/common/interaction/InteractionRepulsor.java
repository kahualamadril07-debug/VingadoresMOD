package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.projectile.ProjectileRay;
import com.fiskmods.heroes.common.projectile.ProjectileRenderType;
import com.fiskmods.heroes.common.projectile.ProjectileSimulator;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehavior;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehaviorDamageProfile;
import com.fiskmods.heroes.common.util.Side;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Port fiel de InteractionRepulsor (1.7.10): rajada de repulsor (ProjectileSimulator). */
public class InteractionRepulsor extends InteractionBase {
   public InteractionRepulsor() {
      this.requireModifier(Modifier.REPULSOR_BLAST);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return Vars.AIMING.get(player);
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.REPULSOR.available(player);
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         shoot(sender);
      } else if (sender == clientPlayer) {
         CooldownContainer.Cooldown.REPULSOR.set(sender);
      }
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }

   public static void shoot(LivingEntity sender) {
      Hero hero = HeroTracker.get(sender);
      ModifierEntry e;
      if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.REPULSOR_BLAST)) != null) {
         float scale = Vars.SCALE.get(sender);
         float range = e.get(PowerProperty.RANGE) * scale;
         float speed = e.get(PowerProperty.SPEED) * scale;
         float radius = e.get(PowerProperty.RADIUS) * scale;
         ProjectileRay ray = ProjectileRay.castFrom(sender, range, speed, radius, e.get(PowerProperty.SPREAD));
         ProjectileBehavior behavior = new ProjectileBehaviorDamageProfile(e.get(PowerProperty.DAMAGE_PROFILE), ModDamageSources.REPULSOR);
         ProjectileSimulator.get(sender.level()).add(ray.setTrailLength(3), behavior, ProjectileRenderType.REPULSOR_BLAST);
         e.dispatchSoundAtEntity(sender, SoundTrigger.SHOOT);
      }
   }
}
