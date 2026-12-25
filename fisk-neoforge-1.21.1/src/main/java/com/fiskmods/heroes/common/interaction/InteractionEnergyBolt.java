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
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.util.Side;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Port fiel de InteractionEnergyBolt (1.7.10): laser bolt (EnergyBolt). */
public class InteractionEnergyBolt extends InteractionBase {
   public InteractionEnergyBolt() {
      this.requireModifier(Modifier.ENERGY_BOLT);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return Vars.AIMING.get(player);
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.ENERGY_BOLT.available(player);
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         HeroIteration iter = HeroTracker.iter(sender);
         ModifierEntry e;
         if (iter != null && (e = iter.hero.getEnabledModifier(sender, Modifier.ENERGY_BOLT)) != null) {
            Vec3 src = Vectors.getOffsetCoords(sender, -0.3, -0.3, 0.6);
            EntityEnergyBolt entity = new EntityEnergyBolt(sender.level(), sender, e.get(PowerProperty.DAMAGE_PROFILE), iter, false);
            entity.moveTo(src.x, src.y, src.z, entity.getYRot(), entity.getXRot());
            if (e.get(PowerProperty.IS_EXPLOSIVE)) {
               entity.setExplosive(true);
            }

            sender.level().addFreshEntity(entity);
            e.dispatchSoundAtEntity(sender, SoundTrigger.SHOOT);
         }
      } else if (sender == clientPlayer) {
         CooldownContainer.Cooldown.ENERGY_BOLT.set(sender);
         Vars.RECOIL.set(sender, 1.0F).sync();
      }
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
