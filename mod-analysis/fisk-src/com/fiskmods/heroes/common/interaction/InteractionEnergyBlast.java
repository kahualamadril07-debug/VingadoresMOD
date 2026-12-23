package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.effect.EntityEnergyBlast;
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

public class InteractionEnergyBlast extends InteractionBase {
   public InteractionEnergyBlast() {
      this.requireModifier(Modifier.ENERGY_BLAST);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return Vars.AIMING.get(player);
   }

   @Override
   public boolean clientRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.ENERGY_BLAST.available(player);
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.ENERGY_BLAST)) != null) {
            float range = e.get(PowerProperty.RANGE);
            DamageProfile profile = e.get(PowerProperty.DAMAGE_PROFILE);
            MovingObjectPosition mop = Raytrace.rayTrace(sender, range, 4, 1.0F);
            if (mop != null && mop.field_72308_g != null) {
               profile.apply(mop.field_72308_g, sender, ModDamageSources.ENERGY_BLAST, false);
            }

            if (mop == null) {
               mop = new MovingObjectPosition(0, 0, 0, 0, Vectors.getOffsetCoords(sender, 0.0, 0.0, range), false);
            }

            sender.field_70170_p.func_72838_d(new EntityEnergyBlast(sender.field_70170_p, sender, mop.field_72307_f));
            e.dispatchSoundAtEntity(sender, SoundTrigger.SHOOT);
         }
      } else if (sender == clientPlayer) {
         CooldownContainer.Cooldown.ENERGY_BLAST.set(sender);
      }
   }

   @Override
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
