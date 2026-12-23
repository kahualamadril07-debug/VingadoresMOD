package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.effect.EntityEnergyDischarge;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.NetworkRegistry.TargetPoint;
import com.fiskmods.heroes.common.network.Side;
import net.minecraft.world.entity.player.Player;
import com.fiskmods.heroes.util.MovingObjectPosition;

public class InteractionEnergyDischarge extends InteractionBase {
   public InteractionEnergyDischarge() {
      this.requireModifier(Modifier.ENERGY_MANIPULATION);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return Vars.ENERGY_CHARGE.get(player) >= 1.0F && hero.getFuncBoolean(player, "canDischargeEnergy", true);
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return true;
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.ENERGY_MANIPULATION)) != null) {
            float range = e.get(PowerProperty.RANGE);
            DamageProfile profile = e.get(PowerProperty.DAMAGE_PROFILE);
            MovingObjectPosition mop = Raytrace.rayTrace(sender, range, 4, 1.0F);
            if (mop == null) {
               mop = new MovingObjectPosition(0, 0, 0, 0, Vectors.getOffsetCoords(sender, 0.0, 0.0, range), false);
            }

            if (mop != null && mop.hitVec != null) {
               if (mop.entityHit != null) {
                  mop.entityHit.hurtResistantTime = 0;
                  profile.apply(mop.entityHit, sender, ModDamageSources.PLASMA, false);
               }

               sender.worldObj.spawnEntityInWorld(new EntityEnergyDischarge(sender.worldObj, sender, sender, mop.hitVec, 3));
               Vars.ENERGY_CHARGE.set(sender, 0.0F).sync();
               e.dispatchSoundAtEntity(sender, SoundTrigger.SHOOT);
            }
         }
      } else {
         sender.swingItem();
      }
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
