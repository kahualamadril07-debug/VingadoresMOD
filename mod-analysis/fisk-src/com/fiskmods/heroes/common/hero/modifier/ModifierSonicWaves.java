package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntitySonicWave;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public class ModifierSonicWaves extends Modifier {
   public static final String KEY = "SONIC_WAVES";

   public ModifierSonicWaves() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         if (Vars.SONIC_WAVES.get(entity)) {
            if (!entity.field_70170_p.field_72995_K) {
               entity.field_70170_p
                  .func_72838_d(
                     new EntitySonicWave(
                        entity.field_70170_p,
                        entity,
                        entry.get(PowerProperty.DAMAGE_PROFILE),
                        entry.get(PowerProperty.KNOCKBACK),
                        entry.get(PowerProperty.CAN_BREAK_GLASS)
                     )
                  );
            }

            if (!(entity instanceof EntityPlayer) || !((EntityPlayer)entity).field_71075_bZ.field_75100_b) {
               float f = Math.max(entity.field_70125_A - 45.0F, 0.0F) / 45.0F;
               entity.field_70143_R = Math.max(entity.field_70143_R - 0.4F * f, 0.0F);
               entity.field_70181_x += 0.05 * f;
            }
         }

         if (entity.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
            Vars.SONIC_WAVES.set(entity, hero.isKeyPressed(entity, "SONIC_WAVES")).sync();
         }
      }
   }
}
