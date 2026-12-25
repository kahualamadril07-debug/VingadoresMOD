package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.effect.EntityLightningCast;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.util.Side;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.Vectors;
import java.util.List;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Port fiel de InteractionLightning (1.7.10): relampago encadeado (chain lightning). */
public class InteractionLightning extends InteractionBase {
   public InteractionLightning() {
      this.requireModifier(Modifier.LIGHTNING_CAST);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return player.getMainHandItem().isEmpty() && !player.isCrouching() && !Vars.AIMING.get(player);
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.LIGHTNING.available(player);
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.LIGHTNING_CAST)) != null) {
            float range = e.get(PowerProperty.RANGE);
            HitResult mop = Raytrace.rayTrace(sender, range, 0, 1.0F);
            if (mop == null) {
               mop = net.minecraft.world.phys.BlockHitResult.createMiss(Vectors.getOffsetCoords(sender, 0.0, 0.0, range), net.minecraft.core.Direction.UP, net.minecraft.core.BlockPos.containing(Vectors.getOffsetCoords(sender, 0.0, 0.0, range)));
            }

            if (mop != null && mop.getLocation() != null) {
               DamageProfile profile = e.get(PowerProperty.DAMAGE_PROFILE);
               Vec3 v = mop.getLocation();
               Entity prev = sender;
               float r = e.get(PowerProperty.CHAIN_RADIUS);
               AABB aabb = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
                  .move(v.x, v.y, v.z)
                  .inflate(r, r, r);
               List<Entity> list = sender.level().getEntities(sender, aabb, t -> t instanceof LivingEntity);
               Entity hit = mop instanceof EntityHitResult ehr ? ehr.getEntity() : null;
               if (hit != null) {
                  profile.apply(hit, sender, ModDamageSources.LIGHTNING.apply(sender), false);
                  prev = hit;
               }

               boolean flag = false;
               if (hit == null && !list.isEmpty()) {
                  flag = true;
               } else {
                  sender.level()
                     .addFreshEntity(new EntityLightningCast(sender.level(), sender, sender, v, mop.getType() == HitResult.Type.MISS ? 2 : 3));
               }

               float dmg = profile.damage();

               for (Entity entity : list) {
                  if (entity != hit) {
                     float mult = 1.0F;
                     if (mult > 0.0F) {
                        mult = Math.max(dmg / list.size(), 1.0F) / dmg;
                     }

                     entity.invulnerableTime = 0;
                     sender.level().addFreshEntity(new EntityLightningCast(sender.level(), sender, prev, Vectors.centerOf(entity), 3));
                     profile.apply(entity, sender, ModDamageSources.LIGHTNING.apply(sender), mult, false);
                     prev = entity;
                     flag = false;
                  }
               }
            }

            e.dispatchSoundAtEntity(sender, SoundTrigger.SHOOT);
         }
      } else if (sender == clientPlayer) {
         sender.swing(InteractionHand.MAIN_HAND);
         CooldownContainer.Cooldown.LIGHTNING.set(sender);
      }
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
