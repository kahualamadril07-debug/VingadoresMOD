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
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;

public class InteractionEnergyDischarge extends InteractionBase {
   public InteractionEnergyDischarge() {
      this.requireModifier(Modifier.ENERGY_MANIPULATION);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return Vars.ENERGY_CHARGE.get(player) >= 1.0F && hero.getFuncBoolean(player, "canDischargeEnergy", true);
   }

   @Override
   public boolean clientRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return true;
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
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

            if (mop != null && mop.field_72307_f != null) {
               if (mop.field_72308_g != null) {
                  mop.field_72308_g.field_70172_ad = 0;
                  profile.apply(mop.field_72308_g, sender, ModDamageSources.PLASMA, false);
               }

               sender.field_70170_p.func_72838_d(new EntityEnergyDischarge(sender.field_70170_p, sender, sender, mop.field_72307_f, 3));
               Vars.ENERGY_CHARGE.set(sender, 0.0F).sync();
               e.dispatchSoundAtEntity(sender, SoundTrigger.SHOOT);
            }
         }
      } else {
         sender.func_71038_i();
      }
   }

   @Override
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
