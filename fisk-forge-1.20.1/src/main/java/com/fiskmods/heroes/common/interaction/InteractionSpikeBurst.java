package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityCactusSpike;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.network.NetworkRegistry.TargetPoint;
import com.fiskmods.heroes.common.network.Side;
import net.minecraft.world.entity.player.Player;

public class InteractionSpikeBurst extends InteractionBase {
   public InteractionSpikeBurst() {
      this.requireModifier(Modifier.SPIKE_BURST);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return player.getMainHandItem() == null
         && !player.isShiftKeyDown()
         && (player.getAbilities.instabuild || player.getFoodData().getFoodLevel() >= 12)
         && !Vars.AIMING.get(player);
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.SPIKE_BURST.available(player);
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.SPIKE_BURST)) != null) {
            DamageProfile profile = e.get(PowerProperty.DAMAGE_PROFILE);
            float spread = 0.9F;
            if (!sender.getAbilities.instabuild) {
               sender.addExhaustion(1.0F);
            }

            for (int i = 0; i <= 10; i++) {
               EntityCactusSpike entity = new EntityCactusSpike(sender.level, sender, profile);
               if (i > 0) {
                  entity.motionX = entity.getDeltaMovement().x + (Math.random() - 0.5) * spread;
                  entity.motionY = entity.getDeltaMovement().y + (Math.random() - 0.5) * spread;
                  entity.motionZ = entity.getDeltaMovement().z + (Math.random() - 0.5) * spread;
               }

               sender.level.addFreshEntity(entity);
            }

            e.dispatchSoundAtEntity(sender, SoundTrigger.SHOOT);
         }
      } else if (sender == clientPlayer) {
         sender.swingItem();
         CooldownContainer.Cooldown.SPIKE_BURST.set(sender);
      }
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
