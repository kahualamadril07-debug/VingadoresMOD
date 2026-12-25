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
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.util.Side;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Port fiel de InteractionEnergyDischarge (1.7.10): descarga de energia acumulada. */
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
            HitResult mop = Raytrace.rayTrace(sender, range, 4, 1.0F);
            if (mop == null) {
               Vec3 missVec = Vectors.getOffsetCoords(sender, 0.0, 0.0, range);
               mop = new net.minecraft.world.phys.BlockHitResult(missVec, net.minecraft.core.Direction.UP, net.minecraft.core.BlockPos.containing(missVec), true);
            }

            if (mop != null && mop.getLocation() != null) {
               Entity entity = mop instanceof EntityHitResult ehr ? ehr.getEntity() : null;
               if (entity != null) {
                  entity.invulnerableTime = 0;
                  profile.apply(entity, sender, ModDamageSources.PLASMA, false);
               }

               sender.level().addFreshEntity(new EntityEnergyDischarge(sender.level(), sender, sender, mop.getLocation(), 3));
               Vars.ENERGY_CHARGE.set(sender, 0.0F).sync();
               e.dispatchSoundAtEntity(sender, SoundTrigger.SHOOT);
            }
         }
      } else {
         sender.swing(InteractionHand.MAIN_HAND);
      }
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
