package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityEnergyBolt;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;

public class InteractionEnergyBolt extends InteractionBase {
   public InteractionEnergyBolt() {
      this.requireModifier(Modifier.ENERGY_BOLT);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return Vars.AIMING.get(player);
   }

   @Override
   public boolean clientRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.ENERGY_BOLT.available(player);
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         HeroIteration iter = HeroTracker.iter(sender);
         ModifierEntry e;
         if (iter != null && (e = iter.hero.getEnabledModifier(sender, Modifier.ENERGY_BOLT)) != null) {
            Vec3 src = Vectors.getOffsetCoords(sender, -0.3, -0.3, 0.6);
            EntityEnergyBolt entity = new EntityEnergyBolt(sender.field_70170_p, sender, e.get(PowerProperty.DAMAGE_PROFILE), iter, false);
            entity.func_70107_b(src.field_72450_a, src.field_72448_b, src.field_72449_c);
            if (e.get(PowerProperty.IS_EXPLOSIVE)) {
               entity.setExplosive(true);
            }

            sender.field_70170_p.func_72838_d(entity);
            e.dispatchSoundAtEntity(sender, SoundTrigger.SHOOT);
         }
      } else if (sender == clientPlayer) {
         CooldownContainer.Cooldown.ENERGY_BOLT.set(sender);
         Vars.RECOIL.set(sender, 1.0F);
      }
   }

   @Override
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
