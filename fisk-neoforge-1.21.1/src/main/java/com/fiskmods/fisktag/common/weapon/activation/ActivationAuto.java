package com.fiskmods.fisktag.common.weapon.activation;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.weapon.ICooldownWeapon;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Port fiel de ActivationAuto (1.7.10): func_71008_a vira startUsingItem(MAIN_HAND); func_71034_by vira stopUsingItem. */
public class ActivationAuto extends ActivationSlowed {
   private int rate = 3;
   private int windup = 4;
   private int maxDuration = 200;
   private boolean spinAnimation = true;

   public ActivationAuto() {
   }

   @Override
   public void onItemRightClick(LivingEntity entity, ItemStack stack, FiskTagWeapon weapon) {
      if (Vars.RECOIL.get(entity) == 0.0F && this.canUse(entity, stack, weapon) && entity instanceof Player player) {
         player.startUsingItem(InteractionHand.MAIN_HAND);
      }
   }

   @Override
   public void onUsingTick(Player player, ItemStack stack, FiskTagWeapon weapon, int count) {
      if (count == 1) {
         player.stopUsingItem();
      }

      count = this.maxDuration - count;
      int offset = (int)Math.max(this.rate + this.windup - count / 10.0F, this.rate);
      if (count == 0 && player.level().isClientSide) {
         weapon.dispatchSoundAtEntity(player, SoundTrigger.START);
      }

      if (offset == 1 || count % offset == offset - 1) {
         if (this.canUse(player, stack, weapon)) {
            weapon.shoot(player, stack, 1.0F);
            if (!this.spinAnimation) {
               Vars.WEAPON_ANIMATION_TIMER.incr(player, 1.0F);
            }
         } else {
            player.stopUsingItem();
         }
      }

      if (this.spinAnimation) {
         float f = Vars.WEAPON_ANIMATION_TIMER.get(player);
         if (f < 1.0F) {
            f += this.windup > 0 ? 0.1F / this.windup : 1.0F;
            Vars.WEAPON_ANIMATION_TIMER.incr(player, f);
         }
      }
   }

   @Override
   public void onPlayerStoppedUsing(Player player, ItemStack stack, FiskTagWeapon weapon, int count) {
      ICooldownWeapon.setRecoil(player, stack);
      if (!player.level().isClientSide) {
         weapon.dispatchSoundAtEntity(player, SoundTrigger.STOP);
         if (weapon.usesAmmo()) {
            FTPlayerData data = FTPlayerData.getData(player);
            if (data.ammoUsed > 0) {
               IReloadableWeapon.setAmmo(stack, Math.max(IReloadableWeapon.getAmmo(stack) - data.ammoUsed, 0));
               data.ammoUsed = 0;
            }
         }
      }
   }

   @Override
   public void onUpdate(Entity entity, ItemStack stack, FiskTagWeapon weapon, boolean isHeld) {
      if (isHeld) {
         float f = Vars.WEAPON_ANIMATION_TIMER.get(entity);
         Vars.WEAPON_ANIMATION_TIMER.set(entity, this.spinAnimation ? f * 0.9F : f / 2.0F);
      }
   }

   @Override
   public int getMaxItemUseDuration(ItemStack stack, FiskTagWeapon weapon) {
      return this.maxDuration;
   }

   @Override
   public boolean hasAnimation() {
      return true;
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("rate") && in.peek() == JsonToken.NUMBER) {
         this.rate = (int)in.nextDouble();
      } else if (name.equals("windup") && in.peek() == JsonToken.NUMBER) {
         this.windup = (int)in.nextDouble();
      } else if (name.equals("maxDuration") && in.peek() == JsonToken.NUMBER) {
         this.maxDuration = (int)in.nextDouble();
      } else if (name.equals("spinAnimation") && in.peek() == JsonToken.BOOLEAN) {
         this.spinAnimation = in.nextBoolean();
      } else {
         super.read(in, name, next);
      }
   }
}
