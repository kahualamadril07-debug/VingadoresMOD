package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityIronMan;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class ModifierSentryMode extends Modifier {
   public ModifierSentryMode() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         byte suitOpenTimer = Vars.SUIT_OPEN_TIMER.get(entity);
         boolean isSuitOpen = Vars.SUIT_OPEN.get(entity);
         if (Vars.MASK_OPEN_TIMER.get(entity) == 0) {
            if (suitOpenTimer < 5 && isSuitOpen) {
               Vars.SUIT_OPEN_TIMER.incr(entity, (byte)1);
            } else if (suitOpenTimer > 0 && !isSuitOpen) {
               Vars.SUIT_OPEN_TIMER.incr(entity, (byte)-1);
            }
         } else if (isSuitOpen) {
            Vars.MASK_OPEN.set(entity, false);
         }

         if (suitOpenTimer == 5
            && isSuitOpen
            && enabled
            && !(entity instanceof EntityIronMan)
            && Rule.ALLOW_SENTRYMODE.get(entity, hero)
            && (
               !(entity instanceof EntityPlayer)
                  || ((EntityPlayer)entity)
                     .func_82247_a(
                        MathHelper.func_76128_c(entity.field_70165_t),
                        MathHelper.func_76128_c(entity.field_70163_u),
                        MathHelper.func_76128_c(entity.field_70161_v),
                        0,
                        entity.func_70694_bm()
                     )
            )) {
            if (entity.field_70170_p.field_72995_K) {
               for (int i = 1; i <= 4; i++) {
                  entity.func_70062_b(i, null);
               }
            } else {
               entry.dispatchSoundAtEntity(entity, SoundTrigger.EXIT);
               EntityIronMan sentry = new EntityIronMan(entity.field_70170_p);
               sentry.func_70012_b(entity.field_70165_t, entity.field_70163_u, entity.field_70161_v, entity.field_70177_z, entity.field_70125_A);
               sentry.field_70761_aq = sentry.field_70760_ar = entity.field_70761_aq;
               sentry.field_70759_as = sentry.field_70758_at = entity.field_70759_as;
               sentry.field_70177_z = sentry.field_70126_B = entity.field_70177_z;
               sentry.field_70159_w = entity.field_70159_w;
               sentry.field_70181_x = entity.field_70181_x;
               sentry.field_70179_y = entity.field_70179_y;
               sentry.field_70160_al = true;
               sentry.exitTimer = 4;

               for (int i = 1; i <= 4; i++) {
                  sentry.func_70062_b(i, entity.func_71124_b(i));
                  entity.func_70062_b(i, null);
               }

               sentry.updateWornSuit();
               sentry.setOwner(entity.func_110124_au().toString());
               Vars.FLYING.set(sentry, Vars.FLYING.get(entity) || !entity.field_70122_E);
               entity.field_70170_p.func_72838_d(sentry);
               sentry.func_110161_a(null);
            }

            Vec3 vec3 = Vectors.getFrontCoordsRenderYawOffset(entity, 0.25, false);
            entity.field_70159_w = entity.field_70165_t - vec3.field_72450_a;
            entity.field_70181_x = entity.field_70163_u - vec3.field_72448_b;
            entity.field_70179_y = entity.field_70161_v - vec3.field_72449_c;
         }
      }
   }
}
