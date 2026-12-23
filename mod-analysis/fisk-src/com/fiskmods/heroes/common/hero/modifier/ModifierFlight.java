package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.WorldHelper;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

public class ModifierFlight extends Modifier {
   public ModifierFlight() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         boolean flag = !entity.field_70122_E;
         if (entity instanceof EntityPlayer) {
            flag &= !((EntityPlayer)entity).field_71075_bZ.field_75100_b;
         }

         if (flag) {
            if (entity.field_70170_p.field_72995_K && Vars.PREV_ON_GROUND.get(entity)) {
               entry.dispatchSoundAtEntity(entity, SoundTrigger.TAKEOFF);
            }

            float g = WorldHelper.getExtraGravity(entity);
            boolean hovering = Vars.HOVERING.get(entity);
            if (!entity.func_70090_H()) {
               if (hovering) {
                  float scale = Vars.SCALE.get(entity);
                  float f = Math.max(scale, 1.0F);
                  if (entity.field_70181_x < -0.125F * f) {
                     entity.field_70181_x += 0.125F * f - g;
                  } else if (entity.field_70181_x > 0.05F * f) {
                     entity.field_70181_x -= 0.05F * f + g;
                  } else {
                     if (scale < 1.0F) {
                        scale = (1.0F - scale) / 2.0F;
                     }

                     entity.field_70181_x = MathHelper.func_76126_a(entity.field_70173_aa / 15.0F) * 0.025F * scale - g;
                  }
               } else if (entity.field_70181_x - g < 0.0) {
                  entity.field_70181_x += 0.07 - g;
               }
            }

            if (entity.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(entity)) {
               float f = entry.get(PowerProperty.SPEED) / 0.1F;
               if (hovering) {
                  f *= 0.2F;
               }

               if (Vars.SPEEDING.get(entity)) {
                  f *= Vars.SPEED.get(entity).byteValue() * 1.1F;
               }

               if (entity.func_70051_ag()) {
                  f *= 1.2F;
               }

               entity.func_70060_a(entity.field_70702_br, entity.field_70701_bs, 0.075F * f);
               f = 1.0F + (f - 1.0F) / 3.0F;
               if (FiskHeroes.proxy.getMovementInput().jump()) {
                  entity.field_70181_x += (hovering ? 0.2F : 0.125F) * f - g;
               }

               if (FiskHeroes.proxy.getMovementInput().sneak()) {
                  entity.field_70181_x -= (hovering ? 0.125F : 0.075F) * f;
               }
            }
         } else if (entity.field_70170_p.field_72995_K && entity.field_70122_E && !Vars.PREV_ON_GROUND.get(entity)) {
            entry.dispatchSoundAtEntity(entity, SoundTrigger.LAND);
         }

         entity.field_70143_R = 0.0F;
      }
   }
}
