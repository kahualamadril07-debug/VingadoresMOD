package com.fiskmods.fisktag.common.weapon.activation;

import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.weapon.ICooldownWeapon;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Port fiel de ActivationCharged (1.7.10): func_71008_a vira startUsingItem(MAIN_HAND); func_71034_by vira stopUsingItem; func_71039_bw vira isUsingItem. */
public class ActivationCharged extends ActivationSlowed {
   private int minTime = 4;
   private int maxTime = 20;
   private boolean releaseImmediately;

   public ActivationCharged() {
   }

   @Override
   public void onItemRightClick(LivingEntity entity, ItemStack stack, FiskTagWeapon weapon) {
      if (Vars.RECOIL.get(entity) == 0.0F && this.canUse(entity, stack, weapon) && entity instanceof Player player) {
         player.startUsingItem(InteractionHand.MAIN_HAND);
      }
   }

   @Override
   public void onUsingTick(Player player, ItemStack stack, FiskTagWeapon weapon, int count) {
      if (this.canUse(player, stack, weapon) && (!this.releaseImmediately || count != 1)) {
         count = this.getMaxItemUseDuration(stack, weapon) - count;
         Vars.WEAPON_ANIMATION_TIMER.set(player, Math.min((float)count / this.maxTime, 1.0F));
         if (player.level().isClientSide) {
            if (count == this.maxTime) {
               weapon.dispatchSoundAtEntity(player, SoundTrigger.CHARGED);
            } else if (count == 0) {
               weapon.dispatchSoundAtEntity(player, SoundTrigger.START);
            }
         }
      } else {
         player.stopUsingItem();
      }
   }

   @Override
   public void onPlayerStoppedUsing(Player player, ItemStack stack, FiskTagWeapon weapon, int count) {
      count = this.getMaxItemUseDuration(stack, weapon) - count;
      if (count >= this.minTime && this.canUse(player, stack, weapon)) {
         float f = (float)count / this.maxTime;
         f = Math.min((f * f + f * 2.0F) / 3.0F, 1.0F);
         weapon.shoot(player, stack, f);
         ICooldownWeapon.setRecoil(player, stack);
      } else if (!player.level().isClientSide) {
         weapon.dispatchSoundAtEntity(player, SoundTrigger.STOP);
      }

      Vars.WEAPON_ANIMATION_TIMER.set(player, 0.0F);
   }

   @Override
   public void onUpdate(Entity entity, ItemStack stack, FiskTagWeapon weapon, boolean isHeld) {
      if (isHeld && (!(entity instanceof Player) || !((Player)entity).isUsingItem())) {
         Vars.WEAPON_ANIMATION_TIMER.set(entity, 0.0F);
      }
   }

   @Override
   public int getMaxItemUseDuration(ItemStack stack, FiskTagWeapon weapon) {
      return this.releaseImmediately ? this.maxTime + 2 : 32000;
   }

   @Override
   public boolean hasAnimation() {
      return true;
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("minTime") && in.peek() == JsonToken.NUMBER) {
         this.minTime = (int)in.nextDouble();
      } else if (name.equals("maxTime") && in.peek() == JsonToken.NUMBER) {
         this.maxTime = (int)in.nextDouble();
      } else if (name.equals("releaseImmediately") && in.peek() == JsonToken.BOOLEAN) {
         this.releaseImmediately = in.nextBoolean();
      } else {
         super.read(in, name, next);
      }
   }
}
