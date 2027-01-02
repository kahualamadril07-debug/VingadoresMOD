package com.fiskmods.fisktag.common.weapon.activation;

import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.weapon.ICooldownWeapon;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Port fiel de ActivationNormal (1.7.10). */
public class ActivationNormal implements Activation {
   public ActivationNormal() {
   }

   @Override
   public void onItemRightClick(LivingEntity entity, ItemStack stack, FiskTagWeapon weapon) {
      if (Vars.RECOIL.get(entity) == 0.0F && this.canUse(entity, stack, weapon)) {
         weapon.shoot(entity, stack, 1.0F);
         ICooldownWeapon.setRecoil(entity, stack);
         if (!entity.level().isClientSide) {
            Vars.WEAPON_ANIMATION_TIMER.incr(entity, 1.0F).sync();
         }
      }
   }

   @Override
   public void onUpdate(Entity entity, ItemStack stack, FiskTagWeapon weapon, boolean isHeld) {
      if (isHeld) {
         float f = Vars.WEAPON_ANIMATION_TIMER.get(entity);
         Vars.WEAPON_ANIMATION_TIMER.set(entity, f / 2.0F);
      }
   }

   @Override
   public boolean hasAnimation() {
      return true;
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      in.skipValue();
   }
}
