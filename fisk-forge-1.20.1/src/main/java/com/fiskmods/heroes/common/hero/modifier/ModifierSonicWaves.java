package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntitySonicWave;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;

public class ModifierSonicWaves extends Modifier {
   public static final String KEY = "SONIC_WAVES";

   public ModifierSonicWaves() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         if (Vars.SONIC_WAVES.get(entity)) {
            if (!entity.worldObj.isRemote) {
               entity.worldObj
                  .spawnEntityInWorld(
                     new EntitySonicWave(
                        entity.worldObj,
                        entity,
                        entry.get(PowerProperty.DAMAGE_PROFILE),
                        entry.get(PowerProperty.KNOCKBACK),
                        entry.get(PowerProperty.CAN_BREAK_GLASS)
                     )
                  );
            }

            if (!(entity instanceof Player) || !((Player)entity).capabilities.isFlying) {
               float f = Math.max(entity.rotationPitch - 45.0F, 0.0F) / 45.0F;
               entity.fallDistance = Math.max(entity.fallDistance - 0.4F * f, 0.0F);
               entity.motionY += 0.05 * f;
            }
         }

         if (entity.worldObj.isRemote && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
            Vars.SONIC_WAVES.set(entity, hero.isKeyPressed(entity, "SONIC_WAVES")).sync();
         }
      }
   }
}
