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
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;

public class InteractionIcicleShoot extends InteractionBase {
   public InteractionIcicleShoot() {
      this.requireModifier(Modifier.ICICLES);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return player.func_70694_bm() == null && !player.func_70093_af() && !Vars.CRYO_CHARGING.get(player);
   }

   @Override
   public boolean clientRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return CooldownContainer.Cooldown.ICICLES.available(player);
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.ICICLES)) != null) {
            DamageProfile profile = e.get(PowerProperty.DAMAGE_PROFILE);
            float f = Vars.CRYO_CHARGE.get(sender);
            float spread = e.get(PowerProperty.SPREAD);
            int j = (int)(f * e.get(PowerProperty.QUANTITY).intValue());

            for (int i = 0; i <= j; i++) {
               EntityIcicle entity = new EntityIcicle(sender.field_70170_p, sender, profile);
               if (i > 0) {
                  entity.field_70159_w = entity.field_70159_w + (Math.random() - 0.5) * spread;
                  entity.field_70181_x = entity.field_70181_x + (Math.random() - 0.5) * spread;
                  entity.field_70179_y = entity.field_70179_y + (Math.random() - 0.5) * spread;
               }

               sender.field_70170_p.func_72838_d(entity);
            }

            Vars.CRYO_CHARGE.set(sender, 0.0F).sync();
            e.dispatchSoundAtEntity(sender, SoundTrigger.SHOOT);
         }
      } else if (sender == clientPlayer) {
         sender.func_71038_i();
         CooldownContainer.Cooldown.ICICLES.set(sender);
      }
   }

   @Override
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
