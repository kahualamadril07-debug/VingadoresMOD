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
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

public class InteractionWebSwing extends InteractionBase {
   public InteractionWebSwing() {
      super(InteractionType.RIGHT_CLICK_AIR, InteractionType.RIGHT_CLICK_BLOCK);
      this.requireModifier(Modifier.WEB_SWINGING);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return player.func_70694_bm() == null && Vars.WEB_SWINGING.get(player);
   }

   @Override
   public boolean clientRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.WEB_SWING.available(player);
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.WEB_SWINGING)) != null) {
            Animation anim = Animation.SWING_DEFAULT;
            double diff = MathHelper.func_76138_g(sender.field_70761_aq - sender.field_70177_z);
            if (Math.random() < 0.25 + Math.min(Math.abs(diff) / 40.0, 0.5)) {
               anim = diff > 0.0 ? Animation.SWING_LEFT : Animation.SWING_RIGHT;
            }

            EntityWebRope entity = new EntityWebRope(sender.field_70170_p, sender, anim);
            sender.field_70170_p.func_72838_d(entity);
            Vars.WEB_ROPE_ID.set(sender, entity.func_145782_y()).sync();
            e.dispatchSoundAtEntity(sender, SoundTrigger.SHOOT);
         }
      } else if (sender == clientPlayer) {
         CooldownContainer.Cooldown.WEB_SWING.set(sender);
         ASMHooksClient.isSwingInProgress = true;
      }
   }

   @Override
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo info) {
      return TARGET_NONE;
   }
}
