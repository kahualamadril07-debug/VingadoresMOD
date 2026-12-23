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
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.network.Side;
import java.util.List;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;

public class InteractionLightning extends InteractionBase {
   public InteractionLightning() {
      this.requireModifier(Modifier.LIGHTNING_CAST);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return player.getHeldItem() == null && !player.isSneaking() && !Vars.AIMING.get(player);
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
            MovingObjectPosition mop = Raytrace.rayTrace(sender, range, 0, 1.0F);
            if (mop == null) {
               mop = new MovingObjectPosition(0, 0, 0, 0, Vectors.getOffsetCoords(sender, 0.0, 0.0, range), false);
            }

            if (mop != null && mop.hitVec != null) {
               DamageProfile profile = e.get(PowerProperty.DAMAGE_PROFILE);
               Vec3 v = mop.hitVec;
               Entity prev = sender;
               float r = e.get(PowerProperty.CHAIN_RADIUS);
               AABB aabb = AABB.getBoundingBox(0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
                  .offset(v.xCoord, v.yCoord, v.zCoord)
                  .expand(r, r, r);
               List<Entity> list = sender.worldObj.getEntitiesWithinAABBExcludingEntity(sender, aabb);
               list.removeIf(t -> !(t instanceof LivingEntity));
               if (mop.entityHit != null) {
                  profile.apply(mop.entityHit, sender, ModDamageSources.LIGHTNING.apply(sender), false);
                  prev = mop.entityHit;
               }

               boolean flag = false;
               if (mop.entityHit == null && !list.isEmpty()) {
                  flag = true;
               } else {
                  sender.worldObj
                     .spawnEntityInWorld(new EntityLightningCast(sender.worldObj, sender, sender, v, mop.typeOfHit == MovingObjectType.MISS ? 2 : 3));
               }

               float dmg = profile.damage();

               for (Entity entity : list) {
                  if (entity != mop.entityHit) {
                     float mult = 1.0F;
                     if (mult > 0.0F) {
                        mult = Math.max(dmg / list.size(), 1.0F) / dmg;
                     }

                     entity.hurtResistantTime = 0;
                     entity.worldObj.spawnEntityInWorld(new EntityLightningCast(sender.worldObj, sender, prev, Vectors.centerOf(entity), 3));
                     profile.apply(entity, sender, ModDamageSources.LIGHTNING.apply(sender), mult, false);
                     prev = entity;
                     flag = false;
                  }
               }
            }

            e.dispatchSoundAtEntity(sender, SoundTrigger.SHOOT);
         }
      } else if (sender == clientPlayer) {
         sender.swingItem();
         CooldownContainer.Cooldown.LIGHTNING.set(sender);
      }
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
