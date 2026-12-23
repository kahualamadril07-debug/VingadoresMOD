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
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;

public class InteractionSpikeBurst extends InteractionBase {
   public InteractionSpikeBurst() {
      this.requireModifier(Modifier.SPIKE_BURST);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return player.func_70694_bm() == null
         && !player.func_70093_af()
         && (player.field_71075_bZ.field_75098_d || player.func_71024_bL().func_75116_a() >= 12)
         && !Vars.AIMING.get(player);
   }

   @Override
   public boolean clientRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.SPIKE_BURST.available(player);
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.SPIKE_BURST)) != null) {
            DamageProfile profile = e.get(PowerProperty.DAMAGE_PROFILE);
            float spread = 0.9F;
            if (!sender.field_71075_bZ.field_75098_d) {
               sender.func_71020_j(1.0F);
            }

            for (int i = 0; i <= 10; i++) {
               EntityCactusSpike entity = new EntityCactusSpike(sender.field_70170_p, sender, profile);
               if (i > 0) {
                  entity.field_70159_w = entity.field_70159_w + (Math.random() - 0.5) * spread;
                  entity.field_70181_x = entity.field_70181_x + (Math.random() - 0.5) * spread;
                  entity.field_70179_y = entity.field_70179_y + (Math.random() - 0.5) * spread;
               }

               sender.field_70170_p.func_72838_d(entity);
            }

            e.dispatchSoundAtEntity(sender, SoundTrigger.SHOOT);
         }
      } else if (sender == clientPlayer) {
         sender.func_71038_i();
         CooldownContainer.Cooldown.SPIKE_BURST.set(sender);
      }
   }

   @Override
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
