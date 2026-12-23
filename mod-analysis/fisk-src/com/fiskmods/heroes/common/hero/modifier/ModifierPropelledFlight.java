package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.util.SHHelper;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

public class ModifierPropelledFlight extends Modifier {
   public ModifierPropelledFlight() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         if (enabled) {
            if (entity.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(entity) && entity instanceof EntityPlayer) {
               EntityPlayer player = (EntityPlayer)entity;
               Vars.JETPACKING.set(entity, FiskHeroes.proxy.getMovementInput().jump() && !player.field_71075_bZ.field_75100_b).sync();
            }

            if (this.applyMotion(entity) || entity.field_70181_x >= 0.0) {
               entity.field_70143_R = 0.0F;
            }
         }

         SHHelper.incr(Vars.JETPACKING_TIMER, entity, 2.0F, Vars.JETPACKING.get(entity) || Vars.HOVERING.get(entity));
      }
   }

   public boolean applyMotion(EntityLivingBase entity) {
      if (Vars.HOVERING.get(entity)) {
         float scale = Vars.SCALE.get(entity);
         float f = Math.max(scale, 1.0F);
         if (entity.field_70181_x < -0.15F * f) {
            entity.field_70181_x += 0.15F * f;
         } else if (entity.field_70181_x > 0.05F * f) {
            entity.field_70181_x -= 0.05F * f;
         } else {
            if (scale < 1.0F) {
               scale = (1.0F - scale) / 2.0F;
            }

            entity.field_70181_x = MathHelper.func_76126_a(entity.field_70173_aa / 10.0F) * 0.025F * scale;
         }

         return true;
      } else if (Vars.JETPACKING.get(entity)) {
         if (entity.field_70181_x < 0.0) {
            entity.field_70181_x += 0.18F;
         } else {
            entity.field_70181_x += 0.12F;
         }

         entity.func_70060_a(entity.field_70702_br, entity.field_70701_bs, 0.15F);
         return true;
      } else {
         return false;
      }
   }
}
