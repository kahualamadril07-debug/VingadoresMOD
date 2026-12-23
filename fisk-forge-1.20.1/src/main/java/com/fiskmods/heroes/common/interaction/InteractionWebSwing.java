package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.asm.ASMHooksClient;
import com.fiskmods.heroes.client.animation.Animation;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityWebRope;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.network.NetworkRegistry.TargetPoint;
import com.fiskmods.heroes.common.network.Side;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;

public class InteractionWebSwing extends InteractionBase {
   public InteractionWebSwing() {
      super(InteractionType.RIGHT_CLICK_AIR, InteractionType.RIGHT_CLICK_BLOCK);
      this.requireModifier(Modifier.WEB_SWINGING);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return player.getHeldItem() == null && Vars.WEB_SWINGING.get(player);
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.WEB_SWING.available(player);
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.WEB_SWINGING)) != null) {
            Animation anim = Animation.SWING_DEFAULT;
            double diff = Mth.wrapAngleTo180_double(sender.renderYawOffset - sender.rotationYaw);
            if (Math.random() < 0.25 + Math.min(Math.abs(diff) / 40.0, 0.5)) {
               anim = diff > 0.0 ? Animation.SWING_LEFT : Animation.SWING_RIGHT;
            }

            EntityWebRope entity = new EntityWebRope(sender.worldObj, sender, anim);
            sender.worldObj.spawnEntityInWorld(entity);
            Vars.WEB_ROPE_ID.set(sender, entity.getEntityId()).sync();
            e.dispatchSoundAtEntity(sender, SoundTrigger.SHOOT);
         }
      } else if (sender == clientPlayer) {
         CooldownContainer.Cooldown.WEB_SWING.set(sender);
         ASMHooksClient.isSwingInProgress = true;
      }
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo info) {
      return TARGET_NONE;
   }
}
