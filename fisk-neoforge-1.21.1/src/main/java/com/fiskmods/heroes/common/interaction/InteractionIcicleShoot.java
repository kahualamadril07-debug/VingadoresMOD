package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityIcicle;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.util.Side;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

/** Port fiel de InteractionIcicleShoot (1.7.10): rajada de saraibas (icicles). */
public class InteractionIcicleShoot extends InteractionBase {
   public InteractionIcicleShoot() {
      this.requireModifier(Modifier.ICICLES);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return player.getMainHandItem().isEmpty() && !player.isCrouching() && !Vars.CRYO_CHARGING.get(player);
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.ICICLES.available(player);
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.ICICLES)) != null) {
            DamageProfile profile = e.get(PowerProperty.DAMAGE_PROFILE);
            float f = Vars.CRYO_CHARGE.get(sender);
            float spread = e.get(PowerProperty.SPREAD);
            int j = (int)(f * e.get(PowerProperty.QUANTITY).intValue());

            for (int i = 0; i <= j; i++) {
               EntityIcicle entity = new EntityIcicle(sender.level(), sender, profile);
               if (i > 0) {
                  entity.setDeltaMovement(
                     entity.getDeltaMovement().add((Math.random() - 0.5) * spread, (Math.random() - 0.5) * spread, (Math.random() - 0.5) * spread)
                  );
               }

               sender.level().addFreshEntity(entity);
            }

            Vars.CRYO_CHARGE.set(sender, 0.0F).sync();
            e.dispatchSoundAtEntity(sender, SoundTrigger.SHOOT);
         }
      } else if (sender == clientPlayer) {
         sender.swing(InteractionHand.MAIN_HAND);
         CooldownContainer.Cooldown.ICICLES.set(sender);
      }
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
